package com.star.player.shared

import java.util.Locale

fun formatDuration(ms: Long): String {
    if (ms <= 0) return "--:--"
    val totalSec = ms / 1000
    val hours = totalSec / 3600
    val minutes = (totalSec % 3600) / 60
    val seconds = totalSec % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

fun formatSize(bytes: Long): String {
    if (bytes <= 0) return ""

    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    val tb = gb * 1024.0

    return when {
        bytes < kb -> "$bytes B"
        bytes < mb -> formatSizeValue(bytes / kb, "KB")
        bytes < gb -> formatSizeValue(bytes / mb, "MB")
        bytes < tb -> formatSizeValue(bytes / gb, "GB")
        else -> formatSizeValue(bytes / tb, "TB")
    }
}

private fun formatSizeValue(value: Double, unit: String): String =
    if (value < 10.0) {
        String.format(Locale.US, "%.1f %s", value, unit)
    } else {
        String.format(Locale.US, "%.0f %s", value, unit)
    }

fun formatSpeedMultiplier(speed: Float): String {
    val text = String.format(Locale.US, "%.2f", speed)
        .trimEnd('0')
        .trimEnd('.')
    return "${text}x"
}

/** صيغة الثواني حسب الرقم: ثانية واحدة، ثانيتين، 5 ثواني، 15 ثانية. */
fun formatSecondsLabel(count: Int, arabic: Boolean): String =
    if (arabic) {
        when (count) {
            1 -> "ثانية واحدة"
            2 -> "ثانيتين"
            in 3..10 -> "$count ثواني"
            else -> "$count ثانية"
        }
    } else {
        if (count == 1) "1 second" else "$count seconds"
    }
