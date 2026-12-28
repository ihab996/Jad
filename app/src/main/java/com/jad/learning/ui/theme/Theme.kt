package com.jad.learning.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JadGreen = Color(0xFF176B52)
private val JadCream = Color(0xFFFFF8E9)
private val LightColors = lightColorScheme(
    primary = JadGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F1E5),
    secondary = Color(0xFFE5A83B),
    background = JadCream,
    surface = Color.White
)

@Composable
fun JadTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = Typography(), content = content)
}
