package com.jad.learning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jad.learning.data.Curriculum
import com.jad.learning.data.Language
import com.jad.learning.data.Lesson
import com.jad.learning.ui.theme.JadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JadTheme { JadApp() } }
    }
}

@Composable
fun JadApp() {
    var selectedLanguage by remember { mutableStateOf(Curriculum.languages.first()) }
    var selectedTab by remember { mutableStateOf("الرئيسية") }
    var activeLesson by remember { mutableStateOf<Lesson?>(null) }

    MaterialTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    listOf("الرئيسية", "المسارات", "المعلم الذكي", "حسابي").forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab; activeLesson = null },
                            icon = {
                                Icon(
                                    when (tab) {
                                        "الرئيسية" -> Icons.Default.Home
                                        "المسارات" -> Icons.Default.School
                                        "المعلم الذكي" -> Icons.Default.Chat
                                        else -> Icons.Default.Person
                                    }, contentDescription = tab
                                )
                            },
                            label = { Text(tab) }
                        )
                    }
                }
            }
        ) { padding ->
            when {
                activeLesson != null -> LessonScreen(activeLesson!!, Modifier.padding(padding)) { activeLesson = null }
                selectedTab == "المعلم الذكي" -> TutorScreen(Modifier.padding(padding))
                selectedTab == "المسارات" -> PathsScreen(selectedLanguage, Modifier.padding(padding)) { activeLesson = it }
                selectedTab == "حسابي" -> ProfileScreen(Modifier.padding(padding))
                else -> HomeScreen(
                    selectedLanguage, onLanguage = { selectedLanguage = it },
                    modifier = Modifier.padding(padding),
                    onStart = { selectedTab = "المسارات" }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(language: Language, onLanguage: (Language) -> Unit, modifier: Modifier = Modifier, onStart: () -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("مرحباً بك في", fontSize = 18.sp)
            Text("JAD · جاد", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text("تعلّم لغة جديدة، وافتح عالماً جديداً")
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(18.dp)) {
                    Text("معلمك إيهاب ومعلمتك وئام", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("اختر من يساعدك في رحلتك التعليمية.")
                    Text("👨🏻‍🏫 إيهاب  ·  👩🏻‍🏫 وئام", modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        item { Text("اختر اللغة التي تريد تعلمها", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
        items(Curriculum.languages) { item ->
            ElevatedButton(
                onClick = { onLanguage(item) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = if (item == language) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) { Text("${item.flag}  ${item.arabicName}  ·  ${item.englishName}") }
        }
        item {
            Card {
                Column(Modifier.padding(18.dp)) {
                    Text("مسارك الحالي", fontWeight = FontWeight.Bold)
                    Text("${language.arabicName} · المستوى A1")
                    LinearProgressIndicator(progress = { 0.12f }, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp))
                    Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) { Text("ابدأ التعلّم") }
                }
            }
        }
    }
}

@Composable
fun PathsScreen(language: Language, modifier: Modifier = Modifier, onLesson: (Lesson) -> Unit) {
    val lessons = Curriculum.lessons(language.code)
    LazyColumn(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("مسار ${language.arabicName}", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("المستويات التعليمية: A1 · A2 · B1 · B2 · C1 · C2")
        }
        items(lessons) { lesson ->
            ElevatedCard(onClick = { onLesson(lesson) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MenuBook, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(lesson.titleAr, fontWeight = FontWeight.Bold)
                        Text("${lesson.level} · ${lesson.category}")
                    }
                    Icon(Icons.Default.ChevronLeft, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun LessonScreen(lesson: Lesson, modifier: Modifier = Modifier, onBack: () -> Unit) {
    var answer by remember { mutableStateOf<Int?>(null) }
    var checked by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack) { Text("رجوع") }
        Text(lesson.titleAr, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("${lesson.level} · ${lesson.category}", color = MaterialTheme.colorScheme.primary)
        Text(lesson.explanationAr, fontSize = 18.sp)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("اختر الإجابة الصحيحة", fontWeight = FontWeight.Bold)
                Text(lesson.question)
                lesson.options.forEachIndexed { index, option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = answer == index, onClick = { answer = index; checked = false })
                        Text(option)
                    }
                }
                Button(onClick = { checked = true }, enabled = answer != null, modifier = Modifier.fillMaxWidth()) {
                    Text("تحقق من الإجابة")
                }
                if (checked) Text(if (answer == lesson.correctIndex) "أحسنت! إجابة صحيحة 🎉" else "حاول مرة أخرى، الإجابة الصحيحة: ${lesson.options[lesson.correctIndex]}")
            }
        }
    }
}

@Composable
fun TutorScreen(modifier: Modifier = Modifier) {
    var prompt by remember { mutableStateOf("") }
    var response by remember { mutableStateOf("أهلاً! أنا إيهاب. يمكنني مساعدتك في القواعد والمفردات. قريباً سيتم ربط المحادثة بخدمة الذكاء الاصطناعي.") }
    Column(modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("المعلم الذكي", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("اختر إيهاب للشرح أو وئام للتدريب على المحادثة والنطق.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = { response = "مرحباً! أنا إيهاب، اكتب سؤالك وسأساعدك في فهم اللغة." }, label = { Text("إيهاب") })
            AssistChip(onClick = { response = "أهلاً! أنا وئام. لنتمرّن على جمل ومحادثات جديدة." }, label = { Text("وئام") })
        }
        Card { Text(response, Modifier.padding(16.dp)) }
        OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("اكتب سؤالك") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            response = if (prompt.isBlank()) "اكتب سؤالاً أولاً." else
                "تم استلام سؤالك: \"$prompt\". هذه نسخة واجهة أولية؛ فعّل خدمة الخادم والذكاء الاصطناعي قبل الإصدار."
        }, modifier = Modifier.fillMaxWidth()) { Text("إرسال") }
    }
}

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("ملفي الشخصي", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("المستوى الحالي: مبتدئ A1")
        Text("النقاط: 120 ⭐")
        Text("سلسلة التعلم: يومان 🔥")
        Text("الدروس المكتملة: 4")
        Text("إعدادات الحساب واللغة والإشعارات ستُضاف مع ربط خدمات الحساب.")
    }
}
