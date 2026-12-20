package com.star.player.feature.player

import kotlin.math.abs

/** اتجاه السحبة بعد ما صباع المستخدم يتحرك مسافة كفاية لتحديد قصده. */
enum class DragAxis {
    UNDECIDED,
    HORIZONTAL,
    VERTICAL
}

/**
 * قفل اتجاه السحبة: الحركة الأفقية للتقديم والتأخير بس، والرأسية
 * للصوت أو الإضاءة بس. كده السحبة يمين وشمال ما تغيّرش الصوت أو
 * الإضاءة بالغلط بسبب أي ميل بسيط في حركة الصباع.
 */
fun decideDragAxis(totalX: Float, totalY: Float, thresholdPx: Float): DragAxis {
    val absX = abs(totalX)
    val absY = abs(totalY)
    if (maxOf(absX, absY) < thresholdPx.coerceAtLeast(1f)) {
        return DragAxis.UNDECIDED
    }
    return if (absX > absY) DragAxis.HORIZONTAL else DragAxis.VERTICAL
}

/** منطقة النص اللي الدوس مرتين فيها يشغّل أو يوقف، بدل التقديم والتأخير. */
fun isCenterDoubleTap(x: Float, widthPx: Int): Boolean {
    if (widthPx <= 0) return false
    val fraction = x / widthPx.toFloat()
    return fraction in 0.35f..0.65f
}

/**
 * مكان الوصول عند السحب الأفقي على الفيديو.
 * سحبة بعرض الشاشة كله تساوي 3 دقائق في الفيديوهات الطويلة، ومدة
 * الفيديو كلها في القصيرة، عشان الحركة تبقى محسوسة من غير ما تطير
 * بالمستخدم لآخر الفيديو من سحبة واحدة صغيرة.
 */
fun horizontalSeekTargetMs(
    startPositionMs: Long,
    dragFractionOfWidth: Float,
    durationMs: Long,
    fullSwipeWindowLimitMs: Long = 180_000L
): Long {
    if (durationMs <= 0L) return startPositionMs.coerceAtLeast(0L)
    val fullSwipeWindowMs = minOf(
        durationMs,
        fullSwipeWindowLimitMs.coerceAtLeast(1_000L)
    )
    val deltaMs = (dragFractionOfWidth * fullSwipeWindowMs).toLong()
    return (startPositionMs + deltaMs).coerceIn(0L, durationMs)
}

/**
 * قيمة جديدة للصوت أو الإضاءة من سحبة رأسية: لفوق تزود، ولتحت تقلل.
 * startValue وrange بنفس الوحدة، مثلاً صوت 0..100 أو إضاءة 0.01..1.
 */
fun verticalDragValue(
    startValue: Float,
    totalDragYPx: Float,
    heightPx: Int,
    range: Float,
    minValue: Float,
    maxValue: Float
): Float {
    if (heightPx <= 0) return startValue.coerceIn(minValue, maxValue)
    val change = -(totalDragYPx / heightPx.toFloat()) * range
    return (startValue + change).coerceIn(minValue, maxValue)
}
