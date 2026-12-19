package com.star.player.feature.player

import android.app.PendingIntent
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.star.player.MainActivity

/**
 * خدمة التشغيل: المشغل عايش هنا عشان يكمل في الخلفية
 * ويظهر إشعار تحكم، والواجهة بتتحكم فيه عن طريق MediaController.
 */
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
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
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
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
    @Volatile var isPlaying: Boolean = false
    @Volatile var videoWidth: Int = 16
    @Volatile var videoHeight: Int = 9
    var onPipModeChanged: ((Boolean) -> Unit)? = null

    // Snapshot state عشان وصول فيديو جديد والتطبيق مفتوح يحرّك الواجهة فوراً.
    var pendingUri: String? by mutableStateOf(null)
}
