package com.star.player.feature.player

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.TextureView
import android.view.View
import com.star.player.core.settings.ImageAdjustments

/**
 * يبني مصفوفة ألوان 4x5 من إعدادات الصورة.
 * الدالة نقية من غير اعتماد على أندرويد عشان تبقى قابلة للاختبار.
 */
fun imageColorMatrixValues(adjustments: ImageAdjustments): FloatArray {
    val value = adjustments.normalized()

    // الإضاءة والتباين.
    val contrast = value.contrast
    val brightnessOffset = value.brightness * 255f
    val contrastOffset = (1f - contrast) * 127.5f + brightnessOffset
    var matrix = floatArrayOf(
        contrast, 0f, 0f, 0f, contrastOffset,
        0f, contrast, 0f, 0f, contrastOffset,
        0f, 0f, contrast, 0f, contrastOffset,
        0f, 0f, 0f, 1f, 0f
    )

    // تشبع الألوان.
    matrix = multiplyMatrices(saturationMatrix(value.saturation), matrix)

    // حرارة اللون: موجب أدفأ (أحمر أكتر وأزرق أقل)، وسالب أبرد.
    val warmth = value.warmth
    val warmthMatrix = floatArrayOf(
        1f + 0.18f * warmth, 0f, 0f, 0f, warmth * 12f,
        0f, 1f + 0.05f * warmth, 0f, 0f, warmth * 3f,
        0f, 0f, 1f - 0.18f * warmth, 0f, -warmth * 12f,
        0f, 0f, 0f, 1f, 0f
    )
    matrix = multiplyMatrices(warmthMatrix, matrix)

    // درجة اللون: موجب يميل للماجنتا، وسالب يميل للأخضر.
    val tint = value.tint
    val tintMatrix = floatArrayOf(
        1f + 0.08f * tint, 0f, 0f, 0f, tint * 5f,
        0f, 1f - 0.12f * tint, 0f, 0f, -tint * 5f,
        0f, 0f, 1f + 0.08f * tint, 0f, tint * 5f,
        0f, 0f, 0f, 1f, 0f
    )
    return multiplyMatrices(tintMatrix, matrix)
}

private fun saturationMatrix(saturation: Float): FloatArray {
    // نفس معاملات إضاءة الألوان المستخدمة في مصفوفات أندرويد القياسية.
    val invSat = 1f - saturation
    val r = 0.213f * invSat
    val g = 0.715f * invSat
    val b = 0.072f * invSat
    return floatArrayOf(
        r + saturation, g, b, 0f, 0f,
        r, g + saturation, b, 0f, 0f,
        r, g, b + saturation, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )
}

private fun multiplyMatrices(left: FloatArray, right: FloatArray): FloatArray {
    val result = FloatArray(20)
    for (row in 0 until 4) {
        for (col in 0 until 5) {
            var sum = if (col == 4) left[row * 5 + 4] else 0f
            for (k in 0 until 4) {
                sum += left[row * 5 + k] * right[k * 5 + col]
            }
            result[row * 5 + col] = sum
        }
    }
    return result
}

/** يطبق تعديلات الصورة على سطح الفيديو نفسه، من غير ما يأثر على أزرار التحكم. */
fun applyImageAdjustments(textureView: TextureView?, adjustments: ImageAdjustments) {
    textureView ?: return
    if (adjustments.isDefault) {
        textureView.setLayerType(View.LAYER_TYPE_NONE, null)
    } else {
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(imageColorMatrixValues(adjustments)))
        }
        textureView.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
    }
    textureView.invalidate()
}

