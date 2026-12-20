package com.star.player.core.settings

import android.content.Context

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** ثيمات ألوان التطبيق، وكل ثيم له نسخة غامقة وفاتحة. */
enum class AppThemePalette { STAR, OCEAN, FOREST, ROSE, VIOLET, MONO }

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
    val holdSpeedMultiplier: Float = AppDefaults.DEFAULT_HOLD_SPEED_MULTIPLIER,
    val aspectMode: Int = 0,
    val autoCheckUpdates: Boolean = true,
    // مزامنة الترجمة وشكلها: التأخير بالملي ثانية (الموجب يأخر، والسالب يقدّم).
    val subtitleDelayMs: Int = 0,
    val subtitleTextScale: Float = 1f,
    // 0 أبيض، 1 أصفر، 2 سماوي، 3 أخضر.
    val subtitleColor: Int = 0,
    // 0 من غير خلفية، 1 شفافة، 2 سودا.
    val subtitleBackground: Int = 1,
    // 0 مقفول، 1 تكرار الكل، 2 تكرار الفيديو الحالي.
    val repeatMode: Int = 0,
    val shuffle: Boolean = false,
    val libraryGridView: Boolean = false,
    // التشغيل في الخلفية وPiP: لو اتقفل، الفيديو يقف أول ما تخرج من التطبيق.
    val backgroundPlayback: Boolean = true,
    // تخصيص الشكل والإيماءات من صفحة الإعدادات.
    val appTheme: AppThemePalette = AppThemePalette.STAR,
    // 0 يعني لون الثيم نفسه، وباقي الأرقام ألوان مميزة جاهزة.
    val accentColor: Int = 0,
    val cornerRadiusDp: Int = 18,
    // 0 يعني عناصر التحكم ما تختفيش لوحدها.
    val controlsHideMs: Int = 3500,
    // سحبة بعرض الشاشة كله تساوي كام دقيقة تقديم أو تأخير.
    val swipeSeekMinutes: Int = 3,
    val gestureHorizontalSeek: Boolean = true,
    val gestureVertical: Boolean = true,
    val doubleTapCenterPlayPause: Boolean = true,
    val showSystemBarsWithControls: Boolean = true,
    val animationsEnabled: Boolean = true
) {
    fun normalized(): AppSettings = copy(
        fontScale = fontScale.coerceIn(AppDefaults.MIN_FONT_SCALE, AppDefaults.MAX_FONT_SCALE),
        seekSeconds = seekSeconds.coerceIn(AppDefaults.MIN_SEEK_SECONDS, AppDefaults.MAX_SEEK_SECONDS),
        imageAdjustments = imageAdjustments.normalized(),
        playbackSpeed = playbackSpeed.coerceIn(0.25f, 3f),
        holdSpeedMultiplier = holdSpeedMultiplier.coerceIn(
            AppDefaults.MIN_HOLD_SPEED_MULTIPLIER,
            AppDefaults.MAX_HOLD_SPEED_MULTIPLIER
        ),
        aspectMode = aspectMode.coerceIn(0, 2),
        subtitleDelayMs = subtitleDelayMs.coerceIn(-10_000, 10_000),
        subtitleTextScale = subtitleTextScale.coerceIn(0.7f, 1.6f),
        subtitleColor = subtitleColor.coerceIn(0, 3),
        subtitleBackground = subtitleBackground.coerceIn(0, 2),
        repeatMode = repeatMode.coerceIn(0, 2),
        accentColor = accentColor.coerceIn(0, 7),
        cornerRadiusDp = cornerRadiusDp.coerceIn(0, 32),
        controlsHideMs = controlsHideMs.coerceIn(0, 15_000),
        swipeSeekMinutes = swipeSeekMinutes.coerceIn(1, 15)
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

    const val DEFAULT_HOLD_SPEED_MULTIPLIER = 2f
    const val MIN_HOLD_SPEED_MULTIPLIER = 1.25f
    const val MAX_HOLD_SPEED_MULTIPLIER = 4f
    val HOLD_SPEED_MULTIPLIERS = listOf(1.25f, 1.5f, 1.75f, 2f, 2.5f, 3f, 4f)
    val SLEEP_TIMER_MINUTES = listOf(0, 15, 30, 45, 60)
    val CONTROLS_HIDE_OPTIONS_MS = listOf(2000, 3500, 5000, 8000, 0)
    val SWIPE_SEEK_MINUTE_OPTIONS = listOf(1, 3, 5, 10)
    val CORNER_RADIUS_OPTIONS_DP = listOf(0, 10, 18, 28)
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
        holdSpeedMultiplier = prefs.getFloat(
            KEY_HOLD_SPEED_MULTIPLIER,
            AppDefaults.DEFAULT_HOLD_SPEED_MULTIPLIER
        ),
        aspectMode = prefs.getInt(KEY_ASPECT, 0),
        autoCheckUpdates = prefs.getBoolean(KEY_AUTO_CHECK_UPDATES, true),
        subtitleDelayMs = prefs.getInt(KEY_SUBTITLE_DELAY_MS, 0),
        subtitleTextScale = prefs.getFloat(KEY_SUBTITLE_TEXT_SCALE, 1f),
        subtitleColor = prefs.getInt(KEY_SUBTITLE_COLOR, 0),
        subtitleBackground = prefs.getInt(KEY_SUBTITLE_BACKGROUND, 1),
        repeatMode = prefs.getInt(KEY_REPEAT_MODE, 0),
        shuffle = prefs.getBoolean(KEY_SHUFFLE, false),
        libraryGridView = prefs.getBoolean(KEY_LIBRARY_GRID_VIEW, false),
        backgroundPlayback = prefs.getBoolean(KEY_BACKGROUND_PLAYBACK, true),
        appTheme = enumValue(KEY_APP_THEME, AppThemePalette.STAR),
        accentColor = prefs.getInt(KEY_ACCENT_COLOR, 0),
        cornerRadiusDp = prefs.getInt(KEY_CORNER_RADIUS, 18),
        controlsHideMs = prefs.getInt(KEY_CONTROLS_HIDE_MS, 3500),
        swipeSeekMinutes = prefs.getInt(KEY_SWIPE_SEEK_MINUTES, 3),
        gestureHorizontalSeek = prefs.getBoolean(KEY_GESTURE_HORIZONTAL, true),
        gestureVertical = prefs.getBoolean(KEY_GESTURE_VERTICAL, true),
        doubleTapCenterPlayPause = prefs.getBoolean(KEY_DOUBLE_TAP_CENTER, true),
        showSystemBarsWithControls = prefs.getBoolean(KEY_SYSTEM_BARS, true),
        animationsEnabled = prefs.getBoolean(KEY_ANIMATIONS, true)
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
            .putFloat(KEY_HOLD_SPEED_MULTIPLIER, value.holdSpeedMultiplier)
            .putInt(KEY_ASPECT, value.aspectMode)
            .putBoolean(KEY_AUTO_CHECK_UPDATES, value.autoCheckUpdates)
            .putInt(KEY_SUBTITLE_DELAY_MS, value.subtitleDelayMs)
            .putFloat(KEY_SUBTITLE_TEXT_SCALE, value.subtitleTextScale)
            .putInt(KEY_SUBTITLE_COLOR, value.subtitleColor)
            .putInt(KEY_SUBTITLE_BACKGROUND, value.subtitleBackground)
            .putInt(KEY_REPEAT_MODE, value.repeatMode)
            .putBoolean(KEY_SHUFFLE, value.shuffle)
            .putBoolean(KEY_LIBRARY_GRID_VIEW, value.libraryGridView)
            .putBoolean(KEY_BACKGROUND_PLAYBACK, value.backgroundPlayback)
            .putString(KEY_APP_THEME, value.appTheme.name)
            .putInt(KEY_ACCENT_COLOR, value.accentColor)
            .putInt(KEY_CORNER_RADIUS, value.cornerRadiusDp)
            .putInt(KEY_CONTROLS_HIDE_MS, value.controlsHideMs)
            .putInt(KEY_SWIPE_SEEK_MINUTES, value.swipeSeekMinutes)
            .putBoolean(KEY_GESTURE_HORIZONTAL, value.gestureHorizontalSeek)
            .putBoolean(KEY_GESTURE_VERTICAL, value.gestureVertical)
            .putBoolean(KEY_DOUBLE_TAP_CENTER, value.doubleTapCenterPlayPause)
            .putBoolean(KEY_SYSTEM_BARS, value.showSystemBarsWithControls)
            .putBoolean(KEY_ANIMATIONS, value.animationsEnabled)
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
        const val KEY_HOLD_SPEED_MULTIPLIER = "settings_hold_speed_multiplier"
        const val KEY_ASPECT = "aspect"
        const val KEY_AUTO_CHECK_UPDATES = "settings_auto_check_updates"
        const val KEY_SUBTITLE_DELAY_MS = "subtitleDelayMs"
        const val KEY_SUBTITLE_TEXT_SCALE = "subtitleTextScale"
        const val KEY_SUBTITLE_COLOR = "subtitleColor"
        const val KEY_SUBTITLE_BACKGROUND = "subtitleBackground"
        const val KEY_REPEAT_MODE = "repeatMode"
        const val KEY_SHUFFLE = "shuffle"
        const val KEY_LIBRARY_GRID_VIEW = "libraryGridView"
        const val KEY_BACKGROUND_PLAYBACK = "backgroundPlayback"
        const val KEY_APP_THEME = "appThemePalette"
        const val KEY_ACCENT_COLOR = "accentColor"
        const val KEY_CORNER_RADIUS = "cornerRadiusDp"
        const val KEY_CONTROLS_HIDE_MS = "controlsHideMs"
        const val KEY_SWIPE_SEEK_MINUTES = "swipeSeekMinutes"
        const val KEY_GESTURE_HORIZONTAL = "gestureHorizontalSeek"
        const val KEY_GESTURE_VERTICAL = "gestureVertical"
        const val KEY_DOUBLE_TAP_CENTER = "doubleTapCenterPlayPause"
        const val KEY_SYSTEM_BARS = "showSystemBarsWithControls"
        const val KEY_ANIMATIONS = "animationsEnabled"
    }
}
