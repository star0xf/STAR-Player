package com.star.player.feature.player

import com.star.player.core.settings.OrientationMode

enum class RequestedOrientation { PORTRAIT, LANDSCAPE, UNSPECIFIED }

/**
 * قرار اتجاه الشاشة من أبعاد الفيديو الحقيقية وإعداد المستخدم.
 *
 * في الوضع التلقائي: العرض أكبر من الطول يعني Landscape،
 * والطول أكبر من أو يساوي العرض يعني Portrait.
 * لو الأبعاد لسه مش معروفة، ما نفرضش اتجاه لحد ما بيانات الفيديو توصل.
 */
fun decideOrientation(
    mode: OrientationMode,
    videoWidth: Int,
    videoHeight: Int
): RequestedOrientation = when (mode) {
    OrientationMode.PORTRAIT -> RequestedOrientation.PORTRAIT
    OrientationMode.LANDSCAPE -> RequestedOrientation.LANDSCAPE
    OrientationMode.AUTO -> when {
        videoWidth <= 0 || videoHeight <= 0 -> RequestedOrientation.UNSPECIFIED
        videoWidth > videoHeight -> RequestedOrientation.LANDSCAPE
        else -> RequestedOrientation.PORTRAIT
    }
}
