package com.star.player

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val StarGold = Color(0xFFFFC53D)
val StarBg = Color(0xFF0B0E14)
val StarSurface = Color(0xFF151B29)
val StarSurface2 = Color(0xFF1D2536)
val StarText = Color(0xFFF2F4F8)
val StarMuted = Color(0xFF9AA6BC)

private val StarColors = darkColorScheme(
    primary = StarGold,
    onPrimary = Color(0xFF1A1400),
    secondary = StarGold,
    background = StarBg,
    onBackground = StarText,
    surface = StarSurface,
    onSurface = StarText,
    surfaceVariant = StarSurface2,
    onSurfaceVariant = StarMuted,
    outline = Color(0xFF2A3448)
)

private val StarTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = 14.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 14.sp
    )
)

@Composable
fun StarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = StarColors, typography = StarTypography, content = content)
}
