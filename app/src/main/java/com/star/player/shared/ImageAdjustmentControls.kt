package com.star.player.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.star.player.core.localization.AppStrings
import com.star.player.core.settings.ImageAdjustments
import kotlin.math.roundToInt

/** سلايدرات تعديل الصورة، مشتركة بين صفحة الإعدادات وحوار المشغل. */
@Composable
fun ImageAdjustmentControls(
    adjustments: ImageAdjustments,
    strings: AppStrings,
    onChange: (ImageAdjustments) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AdjustmentSlider(
            label = strings.brightness,
            value = adjustments.brightness,
            valueRange = -0.5f..0.5f,
            displayValue = signedPercent(adjustments.brightness * 2f),
            onValueChange = { onChange(adjustments.copy(brightness = it).normalized()) }
        )
        AdjustmentSlider(
            label = strings.contrast,
            value = adjustments.contrast,
            valueRange = 0.5f..1.5f,
            displayValue = percent(adjustments.contrast),
            onValueChange = { onChange(adjustments.copy(contrast = it).normalized()) }
        )
        AdjustmentSlider(
            label = strings.saturation,
            value = adjustments.saturation,
            valueRange = 0f..2f,
            displayValue = percent(adjustments.saturation),
            onValueChange = { onChange(adjustments.copy(saturation = it).normalized()) }
        )
        AdjustmentSlider(
            label = strings.warmth,
            value = adjustments.warmth,
            valueRange = -1f..1f,
            displayValue = signedPercent(adjustments.warmth),
            onValueChange = { onChange(adjustments.copy(warmth = it).normalized()) }
        )
        AdjustmentSlider(
            label = strings.tint,
            value = adjustments.tint,
            valueRange = -1f..1f,
            displayValue = signedPercent(adjustments.tint),
            onValueChange = { onChange(adjustments.copy(tint = it).normalized()) }
        )
    }
}

@Composable
private fun AdjustmentSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    displayValue: String,
    onValueChange: (Float) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                displayValue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange
        )
        Spacer(Modifier.height(2.dp))
    }
}

private fun percent(value: Float): String = "${(value * 100f).roundToInt()}%"

private fun signedPercent(value: Float): String {
    val rounded = (value * 100f).roundToInt()
    return if (rounded > 0) "+$rounded%" else "$rounded%"
}
