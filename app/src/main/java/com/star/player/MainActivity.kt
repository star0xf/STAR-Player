package com.star.player

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.star.player.core.localization.LocalAppStrings
import com.star.player.core.localization.stringsFor
import com.star.player.core.settings.AppLanguage
import com.star.player.core.settings.SettingsStore
import com.star.player.core.theme.StarTheme
import com.star.player.feature.library.StarApp
import com.star.player.feature.player.PlayerHolder

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // أزرار الصوت الفيزيائية تتحكم في صوت الموسيقى/الفيديو حتى قبل بدء التشغيل.
        // الطريقة الحديثة: edge-to-edge مرة واحدة هنا قبل setContent،
        // والـ Scaffold بيظبط الـ insets. ما بنبدلش decorFits في
        // المشغل، لأن التبديل رايح جاي هو اللي كان بيزيح الواجهة
        // بعد الخروج من فيديو أفقي.
        enableEdgeToEdge()
        volumeControlStream = AudioManager.STREAM_MUSIC
        handleViewIntent(intent)

        setContent {
            val settingsStore = remember { SettingsStore(this) }
            var settings by remember { mutableStateOf(settingsStore.load()) }
            PlayerHolder.backgroundPlayback = settings.backgroundPlayback

            StarTheme(settings) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (settings.language == AppLanguage.AR_EG) {
                        LayoutDirection.Rtl
                    } else {
                        LayoutDirection.Ltr
                    },
                    LocalAppStrings provides stringsFor(settings.language)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        StarApp(
                            activity = this,
                            settings = settings,
                            onSettingsChanged = { updated ->
                                val normalized = updated.normalized()
                                settings = normalized
                                // الخدمة لازم تعرف الإعداد الجديد فوراً حتى لو
                                // شاشة المشغل مش مفتوحة دلوقتي.
                                PlayerHolder.backgroundPlayback =
                                    normalized.backgroundPlayback
                                settingsStore.save(normalized)
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        PlayerHolder.appInForeground = true
    }

    override fun onStop() {
        PlayerHolder.appInForeground = false
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleViewIntent(intent)
    }

    private fun handleViewIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            intent.data?.let { uri ->
                PlayerHolder.pendingUri = uri.toString()
            }
        }
    }

    /** عند الخروج من التطبيق أثناء التشغيل: ادخل PiP بدل ما تقفل. */
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (PlayerHolder.backgroundPlayback && PlayerHolder.playerOpen &&
            PlayerHolder.playWhenReady && !PlayerHolder.hasPlaybackError
        ) {
            enterPip()
        }
    }

    fun enterPip() {
        if (!PlayerHolder.backgroundPlayback) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val width = PlayerHolder.videoWidth.coerceAtLeast(1)
        val height = PlayerHolder.videoHeight.coerceAtLeast(1)
        // أندرويد بيقبل نسب بين 1:2.39 و 2.39:1 بس.
        val rawRatio = width.toFloat() / height.toFloat()
        val ratio = if (rawRatio.isFinite() && rawRatio > 0f) {
            rawRatio.coerceIn(0.42f, 2.39f)
        } else {
            16f / 9f
        }
        val params = PictureInPictureParams.Builder()
            .setAspectRatio(Rational((ratio * 100).toInt(), 100))
            .build()
        try {
            // false تعني PiP مقفول أو مرفوض من الجهاز؛ نكمل عادي من غير ما نقع.
            enterPictureInPictureMode(params)
        } catch (e: Exception) {
            // الجهاز ممكن يرفض PiP، مش مشكلة قاتلة.
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        PlayerHolder.onPipModeChanged?.invoke(isInPictureInPictureMode)
    }
}
