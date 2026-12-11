package bd.spyfall.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography

val Ink = Color(0xFF0E1220)
val Panel = Color(0xFF171D30)
val PanelHigh = Color(0xFF232A42)
val Gold = Color(0xFFF5B841)
val Paper = Color(0xFFE8EDF7)
val Muted = Color(0xFF9AA7C2)
val SpyRed = Color(0xFFE0574C)
val GroupBlue = Color(0xFF7C9CFF)

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF1A1408),
    secondary = GroupBlue,
    onSecondary = Color(0xFF0B1030),
    background = Ink,
    onBackground = Paper,
    surface = Panel,
    onSurface = Paper,
    surfaceVariant = PanelHigh,
    onSurfaceVariant = Muted,
    outline = Color(0xFF3A4363),
    error = SpyRed,
    onError = Color.White,
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFB07A12),
    onPrimary = Color.White,
    secondary = Color(0xFF3F5BD0),
    background = Color(0xFFF5F6FA),
    onBackground = Color(0xFF151A26),
    surface = Color.White,
    onSurface = Color(0xFF151A26),
    surfaceVariant = Color(0xFFE7EAF3),
    onSurfaceVariant = Color(0xFF4C5368),
    error = Color(0xFFB3261E),
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
)

@Composable
fun SpyfallTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
