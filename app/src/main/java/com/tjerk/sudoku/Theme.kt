package com.tjerk.sudoku

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** wrkt's Swiss look: one deep blue, one pale text colour, a deeper blue on top of the pale. */
object Swiss {
    val Background = Color(0xFF4338D8)
    val Text = Color(0xFFF4F1FF)
    val OnFill = Color(0xFF1B1464)
    val Muted = Text.copy(alpha = 0.7f)

    /** The play screen: warm paper with ink on it, easier on the eyes while you puzzle. */
    val Paper = Color(0xFFF7F3EA)
    val Ink = OnFill
}

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val InterTight = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { w ->
        Font(R.font.inter_tight, w, variationSettings = FontVariation.Settings(FontVariation.weight(w.weight)))
    }
)

fun swissStyle(size: Int, weight: FontWeight = FontWeight.SemiBold) = TextStyle(
    fontFamily = InterTight,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * 1.05f).sp,
    letterSpacing = (-0.03f * size).sp,
)

@Composable
fun SudokuTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = Swiss.Text,
        onPrimary = Swiss.Background,
        background = Swiss.Background,
        onBackground = Swiss.Text,
        surface = Swiss.Background,
        onSurface = Swiss.Text,
    )
    val type = Typography(
        displayLarge = swissStyle(96, FontWeight.Bold),
        displayMedium = swissStyle(54),
        headlineMedium = swissStyle(32),
        titleLarge = swissStyle(22),
        bodyLarge = swissStyle(18, FontWeight.Normal),
    )
    MaterialTheme(colorScheme = colors, typography = type, content = content)
}
