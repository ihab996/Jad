package com.jad.learning.data

data class Language(val code: String, val arabicName: String, val englishName: String, val flag: String)
data class Lesson(
    val id: String, val titleAr: String, val level: String, val category: String,
    val explanationAr: String, val question: String, val options: List<String>, val correctIndex: Int
)

object Curriculum {
    val languages = listOf(
        Language("en", "الإنجليزية", "English", "🇬🇧"),
        Language("nl", "الهولندية", "Nederlands", "🇳🇱"),
        Language("fr", "الفرنسية", "Français", "🇫🇷"),
        Language("el", "اليونانية", "Ελληνικά", "🇬🇷")
    )

    // محتوى تأسيسي توضيحي. يجب استكمال ومراجعة المنهاج لكل مستوى قبل النشر التجاري.
    fun lessons(code: String): List<Lesson> {
        val sample = when (code) {
            "nl" -> Triple("Hallo", "مرحباً", "كيف تقول مرحباً بالهولندية؟")
            "fr" -> Triple("Bonjour", "صباح الخير / مرحباً", "كيف تقول مرحباً بالفرنسية؟")
            "el" -> Triple("Γεια σου", "مرحباً", "كيف تقول مرحباً باليونانية؟")
            else -> Triple("Hello", "مرحباً", "كيف تقول مرحباً بالإنجليزية؟")
        }
        return listOf(
            Lesson("a1-greetings-$code", "التحيات والتعارف", "A1", "المفردات",
                "تعلّم أول كلمة للتحية. ${sample.first} تعني: ${sample.second}.",
                sample.third, listOf(sample.first, "شكراً", "إلى اللقاء"), 0),
            Lesson("a1-intro-$code", "التعريف بالنفس", "A1", "المحادثة",
                "تدرّب على قول اسمك والتعريف بنفسك بجملة قصيرة.",
                "ما العبارة المناسبة للتعريف بالاسم؟",
                listOf("My name is…", "Good night", "Thank you"), 0),
            Lesson("a1-numbers-$code", "الأرقام الأساسية", "A1", "المفردات",
                "ابدأ بحفظ الأرقام من 1 إلى 10 ثم استخدمها في جمل بسيطة.",
                "أي مهارة تساعدك على تذكر الأرقام؟",
                listOf("التكرار والاستماع", "تجاهل الكلمات", "عدم المراجعة"), 0)
        )
    }
}
