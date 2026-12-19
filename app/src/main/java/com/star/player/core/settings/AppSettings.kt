package com.star.player.core.settings

import android.content.Context

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class AppLanguage { AR_EG, EN }

enum class FontChoice { DEFAULT, NOTO_SANS, KUFI, NASKH, NASTALIQ, MONOSPACE }

enum class FontWeightChoice { AUTO, LIGHT, REGULAR, MEDIUM, SEMIBOLD, BOLD, EXTRABOLD }

enum class OrientationMode { AUTO, PORTRAIT, LANDSCAPE }

/**
 * قيم تعديل الصورة. القيم الافتراضية تعني عدم تغيير الصورة الأصلية.
 * brightness/warmth/tint في حدود -1..1، وcontrast/saturation حول 1.
 */
data class ImageAdjustments(
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val warmth: Float = 0f,
    val tint: Float = 0f
) {
    val isDefault: Boolean
        get() = brightness == 0f && contrast == 1f && saturation == 1f &&
            warmth == 0f && tint == 0f

    fun normalized(): ImageAdjustments = copy(
        brightness = brightness.coerceIn(-1f, 1f),
        contrast = contrast.coerceIn(0.5f, 1.5f),
        saturation = saturation.coerceIn(0f, 2f),
        warmth = warmth.coerceIn(-1f, 1f),
        tint = tint.coerceIn(-1f, 1f)
    )
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.AR_EG,
    val fontChoice: FontChoice = FontChoice.NOTO_SANS,
    val fontWeightChoice: FontWeightChoice = FontWeightChoice.AUTO,
    val fontScale: Float = 1f,
    val seekSeconds: Int = AppDefaults.DEFAULT_SEEK_SECONDS,
    val orientationMode: OrientationMode = OrientationMode.AUTO,
    val imageAdjustments: ImageAdjustments = ImageAdjustments(),
    val playbackSpeed: Float = 1f,
    val aspectMode: Int = 0,
    val autoCheckUpdates: Boolean = true
) {
    fun normalized(): AppSettings = copy(
        fontScale = fontScale.coerceIn(AppDefaults.MIN_FONT_SCALE, AppDefaults.MAX_FONT_SCALE),
        seekSeconds = seekSeconds.coerceIn(AppDefaults.MIN_SEEK_SECONDS, AppDefaults.MAX_SEEK_SECONDS),
        imageAdjustments = imageAdjustments.normalized(),
        playbackSpeed = playbackSpeed.coerceIn(0.25f, 3f),
        aspectMode = aspectMode.coerceIn(0, 2)
    )
}

/** الثوابت القابلة للتعديل في مكان واحد بدل تكرارها داخل الشاشات. */
object AppDefaults {
    const val DEFAULT_SEEK_SECONDS = 10
    const val MIN_SEEK_SECONDS = 5
    const val MAX_SEEK_SECONDS = 60
    val SEEK_SECOND_OPTIONS = listOf(5, 10, 15, 30, 60)

    const val MIN_FONT_SCALE = 0.8f
    const val MAX_FONT_SCALE = 1.5f

    val PLAYBACK_SPEEDS = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 2.5f, 3f)
    val SLEEP_TIMER_MINUTES = listOf(0, 15, 30, 45, 60)
}

/** حفظ إعدادات التطبيق فقط؛ بيانات المكتبة والمشاهدة مسؤولية Store. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppSettings = AppSettings(
        themeMode = enumValue(KEY_THEME, ThemeMode.DARK),
        language = enumValue(KEY_LANGUAGE, AppLanguage.AR_EG),
        fontChoice = fontChoiceValue(),
        fontWeightChoice = enumValue(KEY_FONT_WEIGHT, FontWeightChoice.AUTO),
        fontScale = prefs.getFloat(KEY_FONT_SCALE, 1f),
        seekSeconds = prefs.getInt(KEY_SEEK_SECONDS, AppDefaults.DEFAULT_SEEK_SECONDS),
        orientationMode = enumValue(KEY_ORIENTATION, OrientationMode.AUTO),
        imageAdjustments = ImageAdjustments(
            brightness = prefs.getFloat(KEY_IMAGE_BRIGHTNESS, 0f),
            contrast = prefs.getFloat(KEY_IMAGE_CONTRAST, 1f),
            saturation = prefs.getFloat(KEY_IMAGE_SATURATION, 1f),
            warmth = prefs.getFloat(KEY_IMAGE_WARMTH, 0f),
            tint = prefs.getFloat(KEY_IMAGE_TINT, 0f)
        ),
        // نفس مفاتيح النسخة الأولى عشان سرعة التشغيل وأبعاد العرض ما يضيعوش عند التحديث.
        playbackSpeed = prefs.getFloat(KEY_SPEED, 1f),
        aspectMode = prefs.getInt(KEY_ASPECT, 0),
        autoCheckUpdates = prefs.getBoolean(KEY_AUTO_CHECK_UPDATES, true)
    ).normalized()

    fun save(settings: AppSettings) {
        val value = settings.normalized()
        prefs.edit()
            .putString(KEY_THEME, value.themeMode.name)
            .putString(KEY_LANGUAGE, value.language.name)
            .putString(KEY_FONT, value.fontChoice.name)
            .putString(KEY_FONT_WEIGHT, value.fontWeightChoice.name)
            .putFloat(KEY_FONT_SCALE, value.fontScale)
            .putInt(KEY_SEEK_SECONDS, value.seekSeconds)
            .putString(KEY_ORIENTATION, value.orientationMode.name)
            .putFloat(KEY_IMAGE_BRIGHTNESS, value.imageAdjustments.brightness)
            .putFloat(KEY_IMAGE_CONTRAST, value.imageAdjustments.contrast)
            .putFloat(KEY_IMAGE_SATURATION, value.imageAdjustments.saturation)
            .putFloat(KEY_IMAGE_WARMTH, value.imageAdjustments.warmth)
            .putFloat(KEY_IMAGE_TINT, value.imageAdjustments.tint)
            .putFloat(KEY_SPEED, value.playbackSpeed)
            .putInt(KEY_ASPECT, value.aspectMode)
            .putBoolean(KEY_AUTO_CHECK_UPDATES, value.autoCheckUpdates)
            .apply()
    }

    private fun fontChoiceValue(): FontChoice =
        when (prefs.getString(KEY_FONT, null)) {
            // أسماء النسخة القديمة كانت خطوط نظام عامة وشكلها شبه بعضه في العربي.
            "SANS_SERIF" -> FontChoice.NOTO_SANS
            "SERIF" -> FontChoice.NASKH
            "CURSIVE" -> FontChoice.NASTALIQ
            else -> enumValue(KEY_FONT, FontChoice.NOTO_SANS)
        }

    private inline fun <reified T : Enum<T>> enumValue(key: String, fallback: T): T {
        val raw = prefs.getString(key, null) ?: return fallback
        return try {
            enumValueOf<T>(raw)
        } catch (e: IllegalArgumentException) {
            fallback
        }
    }

    private companion object {
        const val PREFS_NAME = "star_player"
        const val KEY_THEME = "settings_theme"
        const val KEY_LANGUAGE = "settings_language"
        const val KEY_FONT = "settings_font"
        const val KEY_FONT_SCALE = "settings_font_scale"
        const val KEY_FONT_WEIGHT = "settings_font_weight"
        const val KEY_SEEK_SECONDS = "settings_seek_seconds"
        const val KEY_ORIENTATION = "settings_orientation"
        const val KEY_IMAGE_BRIGHTNESS = "settings_image_brightness"
        const val KEY_IMAGE_CONTRAST = "settings_image_contrast"
        const val KEY_IMAGE_SATURATION = "settings_image_saturation"
        const val KEY_IMAGE_WARMTH = "settings_image_warmth"
        const val KEY_IMAGE_TINT = "settings_image_tint"
        const val KEY_SPEED = "speed"
        const val KEY_ASPECT = "aspect"
        const val KEY_AUTO_CHECK_UPDATES = "settings_auto_check_updates"
    }
}
