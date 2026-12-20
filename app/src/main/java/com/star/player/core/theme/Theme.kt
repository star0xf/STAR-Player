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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.star.player.core.settings.AppSettings
import com.star.player.core.settings.AppThemePalette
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

private fun palette(
    background: Long, surface: Long, surfaceVariant: Long, text: Long,
    muted: Long, accent: Long, onAccent: Long, outline: Long, isDark: Boolean
) = StarPalette(
    Color(background), Color(surface), Color(surfaceVariant), Color(text),
    Color(muted), Color(accent), Color(onAccent), Color(outline), isDark
)

/** ألوان كل ثيم في الوضع الغامق والفاتح، وبتتستخدم كمان في معاينة الإعدادات. */
fun starPalette(theme: AppThemePalette, dark: Boolean): StarPalette = when (theme) {
    AppThemePalette.STAR -> if (dark) DarkPalette else LightPalette
    AppThemePalette.OCEAN -> if (dark) {
        palette(0xFF07131F, 0xFF0E2233, 0xFF16334A, 0xFFEAF6FF, 0xFF93B4CC,
            0xFF38BDF8, 0xFF04222F, 0xFF1E4258, true)
    } else {
        palette(0xFFF0F9FF, 0xFFFFFFFF, 0xFFDCEFFB, 0xFF102A3D, 0xFF5B7A8F,
            0xFF0284C7, 0xFFFFFFFF, 0xFFB9D9EC, false)
    }
    AppThemePalette.FOREST -> if (dark) {
        palette(0xFF0A1710, 0xFF12261A, 0xFF1B3626, 0xFFEAF7EE, 0xFF97B8A4,
            0xFF4ADE80, 0xFF052E16, 0xFF274A34, true)
    } else {
        palette(0xFFF2FBF4, 0xFFFFFFFF, 0xFFDFF2E4, 0xFF16301F, 0xFF5F7D69,
            0xFF16A34A, 0xFFFFFFFF, 0xFFBFE3CC, false)
    }
    AppThemePalette.ROSE -> if (dark) {
        palette(0xFF1B0D14, 0xFF2B1620, 0xFF3D2030, 0xFFFFEEF4, 0xFFC49AAB,
            0xFFFB7185, 0xFF3B0A14, 0xFF523040, true)
    } else {
        palette(0xFFFFF5F7, 0xFFFFFFFF, 0xFFFFE1E9, 0xFF3D1622, 0xFF8A6472,
            0xFFE11D48, 0xFFFFFFFF, 0xFFF3C3D1, false)
    }
    AppThemePalette.VIOLET -> if (dark) {
        palette(0xFF130D24, 0xFF1F1738, 0xFF2C2150, 0xFFF1EBFF, 0xFFABA0CC,
            0xFFA78BFA, 0xFF21094A, 0xFF3D3170, true)
    } else {
        palette(0xFFF7F3FF, 0xFFFFFFFF, 0xFFE9E1FF, 0xFF291A4D, 0xFF71648F,
            0xFF7C3AED, 0xFFFFFFFF, 0xFFD5C8F5, false)
    }
    AppThemePalette.MONO -> if (dark) {
        palette(0xFF0A0A0A, 0xFF171717, 0xFF262626, 0xFFF5F5F5, 0xFFA3A3A3,
            0xFFFFFFFF, 0xFF000000, 0xFF333333, true)
    } else {
        palette(0xFFFAFAFA, 0xFFFFFFFF, 0xFFEBEBEB, 0xFF171717, 0xFF666666,
            0xFF171717, 0xFFFFFFFF, 0xFFD4D4D4, false)
    }
}

/** ألوان مميزة جاهزة، والأول معناه لون الثيم نفسه. */
val AccentColorChoices: List<Color?> = listOf(
    null,
    Color(0xFFFFC53D),
    Color(0xFF38BDF8),
    Color(0xFF4ADE80),
    Color(0xFFFB7185),
    Color(0xFFA78BFA),
    Color(0xFFFB923C),
    Color(0xFFF87171)
)

val LocalStarCornerRadius = staticCompositionLocalOf { 18.dp }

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
    val basePalette = starPalette(settings.appTheme, dark)
    val accentOverride = AccentColorChoices.getOrNull(settings.accentColor)
    val palette = if (accentOverride == null) {
        basePalette
    } else {
        basePalette.copy(
            accent = accentOverride,
            onAccent = if (dark) Color(0xFF111111) else Color.White
        )
    }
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
        LocalStarCornerRadius provides settings.cornerRadiusDp.dp,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography(settings),
            content = content
        )
    }
}
