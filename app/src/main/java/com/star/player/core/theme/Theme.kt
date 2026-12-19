package com.star.player.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.star.player.core.settings.AppSettings
import com.star.player.core.settings.FontChoice
import com.star.player.core.settings.FontWeightChoice
import com.star.player.core.settings.ThemeMode
import com.star.player.R

val StarGold = Color(0xFFFFC53D)

/** ألوان الواجهة حسب الثيم الحالي، بدل ألوان ثابتة متناثرة في الشاشات. */
data class StarPalette(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val outline: Color,
    val isDark: Boolean
)

private val DarkPalette = StarPalette(
    background = Color(0xFF0B0E14),
    surface = Color(0xFF151B29),
    surfaceVariant = Color(0xFF1D2536),
    text = Color(0xFFF2F4F8),
    muted = Color(0xFF9AA6BC),
    accent = StarGold,
    onAccent = Color(0xFF1A1400),
    outline = Color(0xFF2A3448),
    isDark = true
)

private val LightPalette = StarPalette(
    background = Color(0xFFFFFBF2),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF3EAD3),
    text = Color(0xFF1D2433),
    muted = Color(0xFF687386),
    accent = Color(0xFFB77900),
    onAccent = Color(0xFFFFFFFF),
    outline = Color(0xFFD8DEE9),
    isDark = false
)

val LocalStarPalette = staticCompositionLocalOf { DarkPalette }

private data class BundledFontWeights(
    val regular: Int,
    val medium: Int,
    val bold: Int,
    val extraBold: Int
)

private fun bundledFontWeights(choice: FontChoice): BundledFontWeights? = when (choice) {
    FontChoice.NOTO_SANS -> BundledFontWeights(
        R.font.noto_sans_arabic_regular,
        R.font.noto_sans_arabic_medium,
        R.font.noto_sans_arabic_bold,
        R.font.noto_sans_arabic_extrabold
    )
    FontChoice.KUFI -> BundledFontWeights(
        R.font.noto_kufi_arabic_regular,
        R.font.noto_kufi_arabic_medium,
        R.font.noto_kufi_arabic_bold,
        R.font.noto_kufi_arabic_extrabold
    )
    FontChoice.NASKH -> BundledFontWeights(
        R.font.noto_naskh_arabic_regular,
        R.font.noto_naskh_arabic_medium,
        R.font.noto_naskh_arabic_bold,
        R.font.noto_naskh_arabic_bold
    )
    FontChoice.NASTALIQ -> BundledFontWeights(
        R.font.noto_nastaliq_regular,
        R.font.noto_nastaliq_regular,
        R.font.noto_nastaliq_bold,
        R.font.noto_nastaliq_bold
    )
    FontChoice.DEFAULT, FontChoice.MONOSPACE -> null
}

private fun fixedWeightResource(
    weights: BundledFontWeights,
    choice: FontWeightChoice
): Int = when (choice) {
    FontWeightChoice.AUTO, FontWeightChoice.LIGHT, FontWeightChoice.REGULAR -> weights.regular
    FontWeightChoice.MEDIUM -> weights.medium
    FontWeightChoice.SEMIBOLD, FontWeightChoice.BOLD -> weights.bold
    FontWeightChoice.EXTRABOLD -> weights.extraBold
}

/**
 * خطوط عربية حقيقية مدمجة في التطبيق، مش أسماء خطوط نظام عامة.
 * لو المستخدم اختار سمكاً ثابتاً، كل أوزان النص تستخدم نفس ملف الخط.
 */
fun starFontFamily(settings: AppSettings): FontFamily {
    val weights = bundledFontWeights(settings.fontChoice)
        ?: return if (settings.fontChoice == FontChoice.MONOSPACE) {
            FontFamily.Monospace
        } else {
            FontFamily.Default
        }

    if (settings.fontWeightChoice != FontWeightChoice.AUTO) {
        val resource = fixedWeightResource(weights, settings.fontWeightChoice)
        return FontFamily(
            Font(resource, FontWeight.Light),
            Font(resource, FontWeight.Normal),
            Font(resource, FontWeight.Medium),
            Font(resource, FontWeight.SemiBold),
            Font(resource, FontWeight.Bold),
            Font(resource, FontWeight.ExtraBold),
            Font(resource, FontWeight.Black)
        )
    }

    return FontFamily(
        Font(weights.regular, FontWeight.Light),
        Font(weights.regular, FontWeight.Normal),
        Font(weights.medium, FontWeight.Medium),
        Font(weights.bold, FontWeight.SemiBold),
        Font(weights.bold, FontWeight.Bold),
        Font(weights.extraBold, FontWeight.ExtraBold),
        Font(weights.extraBold, FontWeight.Black)
    )
}

private fun typography(settings: AppSettings): Typography {
    val family = starFontFamily(settings)
    val fixedWeight = when (settings.fontWeightChoice) {
        FontWeightChoice.AUTO -> null
        FontWeightChoice.LIGHT -> FontWeight.Light
        FontWeightChoice.REGULAR -> FontWeight.Normal
        FontWeightChoice.MEDIUM -> FontWeight.Medium
        FontWeightChoice.SEMIBOLD -> FontWeight.SemiBold
        FontWeightChoice.BOLD -> FontWeight.Bold
        FontWeightChoice.EXTRABOLD -> FontWeight.ExtraBold
    }
    fun weight(default: FontWeight): FontWeight = fixedWeight ?: default

    return Typography(
        headlineMedium = TextStyle(
            fontFamily = family,
            fontWeight = weight(FontWeight.ExtraBold),
            fontSize = 24.sp,
            lineHeight = 32.sp
        ),
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = weight(FontWeight.Bold),
            fontSize = 20.sp,
            lineHeight = 28.sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = weight(FontWeight.Bold),
            fontSize = 16.sp,
            lineHeight = 24.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = 16.sp,
            lineHeight = 24.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = weight(FontWeight.Normal),
            fontSize = 14.sp,
            lineHeight = 21.sp
        ),
        bodySmall = TextStyle(
            fontFamily = family,
            fontWeight = weight(FontWeight.Normal),
            fontSize = 12.sp,
            lineHeight = 18.sp
        ),
        labelLarge = TextStyle(
            fontFamily = family,
            fontWeight = weight(FontWeight.Bold),
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = weight(FontWeight.SemiBold),
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    )
}

@Composable
fun StarTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val palette = if (dark) DarkPalette else LightPalette
    val colors = if (dark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accent,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.muted,
            outline = palette.outline
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            secondary = palette.accent,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.surfaceVariant,
            onSurfaceVariant = palette.muted,
            outline = palette.outline
        )
    }

    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * settings.fontScale
    )

    CompositionLocalProvider(
        LocalStarPalette provides palette,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography(settings),
            content = content
        )
    }
}
