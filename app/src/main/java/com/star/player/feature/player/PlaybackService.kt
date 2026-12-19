package com.star.player.feature.player

import android.app.PendingIntent
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.star.player.MainActivity
import com.star.player.core.settings.SettingsStore

/**
 * خدمة التشغيل: المشغل عايش هنا عشان يكمل في الخلفية
 * ويظهر إشعار تحكم، والواجهة بتتحكم فيه عن طريق MediaController.
 */
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        // مفككات الموبايل نفسه الأول (أسرع وأخف على البطارية)، وإضافة FFmpeg
        // بتشتغل بس مع الكودكات اللي الموبايل ما يعرفش يفكها، زي صوت
        // AC3 وDTS اللي بييجي في ملفات MKV كتير.
        val renderersFactory = DefaultRenderersFactory(this)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
        val player = ExoPlayer.Builder(this, renderersFactory)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

        // مستوى صوت النظام هو المرجع الوحيد؛ صوت المشغل الداخلي ثابت عند الحد الأقصى
        // عشان أزرار الصوت والسحب داخل التطبيق ما يتعارضوش مع بعض.
        player.volume = 1f

        // إعداد الخلفية يتحمّل هنا كمان، عشان لو الخدمة اشتغلت قبل شاشة المشغل
        // (مثلاً من الإشعار) تبقى عارفة اختيار المستخدم.
        PlayerHolder.backgroundPlayback = SettingsStore(this).load().backgroundPlayback
        // لو التشغيل في الخلفية مقفول والتطبيق مش قدام المستخدم، أي محاولة
        // تشغيل من الإشعار أو السماعة تقف فوراً.
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                PlayerHolder.isPlaying = isPlaying
                PlayerHolder.playWhenReady = player.playWhenReady
                if (isPlaying &&
                    !PlayerHolder.backgroundPlayback &&
                    !PlayerHolder.appInForeground
                ) {
                    player.pause()
                }
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                PlayerHolder.playWhenReady = playWhenReady
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                PlayerHolder.playWhenReady = player.playWhenReady
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                PlayerHolder.hasPlaybackError = true
                PlayerHolder.isPlaying = false
            }
        })

        val sessionIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionIntent)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        val shouldKeepPlaying = player != null &&
            PlayerHolder.backgroundPlayback &&
            player.playWhenReady &&
            player.mediaItemCount > 0 &&
            player.playbackState != Player.STATE_ENDED &&
            player.playbackState != Player.STATE_IDLE
        if (!shouldKeepPlaying) {
            // إزالة التطبيق من الشاشات الأخيرة وإحنا مش بنشغّل في الخلفية
            // لازم تنضّف الجلسة، وإلا إشعار الميديا يفضل يتيم.
            player?.pause()
            player?.stop()
            player?.clearMediaItems()
            PlayerHolder.isPlaying = false
            PlayerHolder.playWhenReady = false
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}

/** حالة مشتركة بين النشاط (PiP وفتح ملف من بره) وشاشة المشغل. */
object PlayerHolder {
    @Volatile var playerOpen: Boolean = false
    // من الإعدادات: لو false مفيش تشغيل في الخلفية ولا PiP.
    @Volatile var backgroundPlayback: Boolean = true
    @Volatile var appInForeground: Boolean = true
    @Volatile var isPlaying: Boolean = false
    @Volatile var playWhenReady: Boolean = false
    @Volatile var hasPlaybackError: Boolean = false
    @Volatile var videoWidth: Int = 16
    @Volatile var videoHeight: Int = 9
    var onPipModeChanged: ((Boolean) -> Unit)? = null

    // Snapshot state عشان وصول فيديو جديد والتطبيق مفتوح يحرّك الواجهة فوراً.
    var pendingUri: String? by mutableStateOf(null)
}
