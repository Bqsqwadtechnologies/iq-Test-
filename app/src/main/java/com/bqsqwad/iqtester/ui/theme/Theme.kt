package com.bqsqwad.iqtester.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bqsqwad.iqtester.R

object C {
    val Bg = Color(0xFF0B0A1F)
    val Bg2 = Color(0xFF14123A)
    val Surface = Color(0x14FFFFFF)
    val Stroke = Color(0x22FFFFFF)
    val Violet = Color(0xFF7C4DFF)
    val Cyan = Color(0xFF00D1FF)
    val Pink = Color(0xFFFF4D8D)
    val Gold = Color(0xFFFFC94D)
    val Mint = Color(0xFF00E5A0)
    val Text = Color(0xFFF5F3FF)
    val Muted = Color(0xFFA9A6C9)
    val Faint = Color(0xFF6E6A99)
    val Primary = Brush.linearGradient(listOf(Violet, Cyan))
    val GoldBrush = Brush.linearGradient(listOf(Color(0xFFFFE08A), Color(0xFFFFA63D)))
}

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_extrabold, FontWeight.ExtraBold),
)

private fun t(size: Int, w: FontWeight, lh: Int = (size * 1.4).toInt(), ls: Double = 0.0) =
    TextStyle(fontFamily = Poppins, fontSize = size.sp, fontWeight = w, lineHeight = lh.sp, letterSpacing = ls.sp)

val AppTypography = Typography(
    displayLarge = t(56, FontWeight.ExtraBold, 60, -1.5),
    displayMedium = t(40, FontWeight.ExtraBold, 46, -1.0),
    headlineLarge = t(30, FontWeight.Bold, 38, -0.5),
    headlineMedium = t(24, FontWeight.Bold, 32, -0.3),
    titleLarge = t(20, FontWeight.SemiBold, 28),
    titleMedium = t(16, FontWeight.SemiBold, 22),
    titleSmall = t(14, FontWeight.SemiBold, 20),
    bodyLarge = t(16, FontWeight.Normal, 24),
    bodyMedium = t(14, FontWeight.Normal, 21),
    bodySmall = t(12, FontWeight.Normal, 17),
    labelLarge = t(15, FontWeight.SemiBold, 20, 0.2),
    labelMedium = t(12, FontWeight.SemiBold, 16, 0.6),
    labelSmall = t(10, FontWeight.Bold, 14, 1.2),
)

@Composable
fun BqiqTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = C.Violet, secondary = C.Cyan, tertiary = C.Pink,
            background = C.Bg, surface = C.Bg2, onPrimary = Color.White,
            onBackground = C.Text, onSurface = C.Text, onSurfaceVariant = C.Muted,
            surfaceVariant = C.Surface, outline = C.Stroke,
        ),
        typography = AppTypography,
        content = content,
    )
}
