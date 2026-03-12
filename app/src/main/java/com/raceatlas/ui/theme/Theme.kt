package com.raceatlas.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

val RaceBackground = Color(0xFF000000)
val RaceCard = Color(0xFF000000) // Medium Gray for boxes
val RaceRed = Color(0xFFE10600)

val DarkColorScheme = darkColorScheme(
    primary = RaceRed,
    background = RaceBackground,
    surface = RaceCard,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun RaceAtlasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}

fun parseBoldMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        val parts = text.split(Regex("(\\*\\*.*?\\*\\*)"))
        parts.forEach { part ->
            if (part.startsWith("**") && part.endsWith("**")) {
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) {
                    append(part.removePrefix("**").removeSuffix("**"))
                }
            } else {
                withStyle(style = SpanStyle(color = Color(0xFFCBD5E1))) {
                    append(part)
                }
            }
        }
    }
}
