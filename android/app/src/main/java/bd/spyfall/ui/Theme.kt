package bd.spyfall.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Soothing slate and mint palette. No yellow, no loud reds.
val Ink = Color(0xFF0E151C)
val InkDeep = Color(0xFF090E13)
val InkSoft = Color(0xFF131E27)
val Panel = Color(0xFF17222C)
val PanelHigh = Color(0xFF20303C)
val Mint = Color(0xFF8FD3C7)
val Paper = Color(0xFFE6EDF3)
val Muted = Color(0xFF8C9AA8)
val Rose = Color(0xFFC27C86)
val RoseDeep = Color(0xFF4A2A31)
val Lavender = Color(0xFFAAB6E4)
val Outline = Color(0xFF2A3A48)

private val DarkColors = darkColorScheme(
    primary = Mint,
    onPrimary = Color(0xFF06211C),
    secondary = Lavender,
    onSecondary = Color(0xFF0A1030),
    background = Ink,
    onBackground = Paper,
    surface = Panel,
    onSurface = Paper,
    surfaceVariant = PanelHigh,
    onSurfaceVariant = Muted,
    outline = Outline,
    error = Rose,
    onError = Color(0xFF1A0B0D),
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 33.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp),
    displaySmall = TextStyle(fontSize = 40.sp, lineHeight = 46.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp),
)

/** Always dark: this is a game played in a circle, often at night. */
@Composable
fun SpyfallTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, typography = AppTypography, content = content)
}
