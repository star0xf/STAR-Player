package com.star.player.feature.player

import android.content.Context
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import kotlin.math.roundToInt

/**
 * نقطة تحكم واحدة في صوت النظام (STREAM_MUSIC).
 *
 * السحب داخل المشغل وأزرار الصوت الفيزيائية بيعدّلوا نفس القيمة،
 * والمراقب بيبلغ الواجهة لما الصوت يتغير من بره التطبيق.
 */
class VolumeController(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var observer: ContentObserver? = null
    private var lastKnownPercent: Int = currentPercent()

    fun currentPercent(): Int {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (max <= 0) return 0
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (current * 100f / max).roundToInt().coerceIn(0, 100)
    }

    /** يضبط صوت النظام ويرجع النسبة الفعلية بعد تقريب أندرويد لخطوات الصوت. */
    fun setPercent(percent: Float): Int {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (max <= 0) return 0
        val target = (percent.coerceIn(0f, 100f) / 100f * max).roundToInt()
            .coerceIn(0, max)
        try {
            if (target != audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            }
        } catch (e: Exception) {
            // بعض الأجهزة تمنع تغيير الصوت في أوضاع معينة؛ نرجع القيمة الحالية بدل ما نقع.
        }
        lastKnownPercent = currentPercent()
        return lastKnownPercent
    }

    fun register(onExternalChange: (Int) -> Unit) {
        unregister()
        lastKnownPercent = currentPercent()
        val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                val percent = currentPercent()
                // تغييراتنا من السحب بتحدّث lastKnownPercent قبل وصول الإشعار،
                // فاللي يفضل هنا هو تغيير الأزرار الفيزيائية أو النظام.
                if (percent != lastKnownPercent) {
                    lastKnownPercent = percent
                    onExternalChange(percent)
                }
            }
        }
        observer = contentObserver
        try {
            appContext.contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI,
                true,
                contentObserver
            )
        } catch (e: Exception) {
            observer = null
        }
    }

    fun unregister() {
        try {
            observer?.let { appContext.contentResolver.unregisterContentObserver(it) }
        } catch (e: Exception) {
            // تجاهل: المراقب ممكن يكون اتشال أصلاً.
        }
        observer = null
    }
}
