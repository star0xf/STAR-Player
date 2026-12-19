package com.star.player.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.star.player.core.localization.AppStrings
import com.star.player.core.settings.AppDefaults
import com.star.player.core.settings.AppLanguage
import com.star.player.core.settings.AppSettings
import com.star.player.core.settings.FontChoice
import com.star.player.core.settings.FontWeightChoice
import com.star.player.core.settings.ImageAdjustments
import com.star.player.core.settings.OrientationMode
import com.star.player.core.settings.ThemeMode
import com.star.player.core.theme.LocalStarPalette
import com.star.player.core.theme.starFontFamily
import com.star.player.shared.ImageAdjustmentControls
import com.star.player.shared.formatSecondsLabel
import com.star.player.shared.formatSpeedMultiplier
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    strings: AppStrings,
    onSettingsChanged: (AppSettings) -> Unit,
    currentVersionName: String,
    checkingForUpdates: Boolean,
    onCheckForUpdates: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingsCard(title = strings.appearance, hint = strings.appearanceHint) {
                ChoiceRow(
                    options = listOf(
                        ThemeMode.SYSTEM to strings.themeSystem,
                        ThemeMode.LIGHT to strings.themeLight,
                        ThemeMode.DARK to strings.themeDark
                    ),
                    selected = settings.themeMode,
                    onSelect = { onSettingsChanged(settings.copy(themeMode = it)) }
                )

                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.language)
                ChoiceRow(
                    options = listOf(
                        AppLanguage.AR_EG to strings.arabicEgyptian,
                        AppLanguage.EN to strings.english
                    ),
                    selected = settings.language,
                    onSelect = { onSettingsChanged(settings.copy(language = it)) }
                )

                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.font)
                FontChoiceRow(
                    settings = settings,
                    strings = strings,
                    onSelect = { onSettingsChanged(settings.copy(fontChoice = it)) }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    strings.fontPreview,
                    fontFamily = starFontFamily(settings),
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.fontWeight)
                ChoiceRow(
                    options = listOf(
                        FontWeightChoice.AUTO to strings.fontWeightAuto,
                        FontWeightChoice.LIGHT to strings.fontWeightLight,
                        FontWeightChoice.REGULAR to strings.fontWeightRegular,
                        FontWeightChoice.MEDIUM to strings.fontWeightMedium,
                        FontWeightChoice.SEMIBOLD to strings.fontWeightSemiBold,
                        FontWeightChoice.BOLD to strings.fontWeightBold,
                        FontWeightChoice.EXTRABOLD to strings.fontWeightExtraBold
                    ),
                    selected = settings.fontWeightChoice,
                    onSelect = { onSettingsChanged(settings.copy(fontWeightChoice = it)) }
                )

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionLabel(strings.fontSize, modifier = Modifier.weight(1f))
                    Text("${(settings.fontScale * 100).roundToInt()}%")
                }
                Slider(
                    value = settings.fontScale,
                    onValueChange = {
                        onSettingsChanged(settings.copy(fontScale = it).normalized())
                    },
                    valueRange = AppDefaults.MIN_FONT_SCALE..AppDefaults.MAX_FONT_SCALE,
                    steps = 13
                )
            }
        }

        item {
            SettingsCard(title = strings.playerSettings) {
                SectionLabel(strings.seekSeconds)
                ChoiceRow(
                    options = AppDefaults.SEEK_SECOND_OPTIONS.map {
                        it to formatSecondsLabel(it, settings.language == AppLanguage.AR_EG)
                    },
                    selected = settings.seekSeconds,
                    onSelect = { onSettingsChanged(settings.copy(seekSeconds = it)) }
                )

                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.holdSpeed)
                ChoiceRow(
                    options = AppDefaults.HOLD_SPEED_MULTIPLIERS.map {
                        it to formatSpeedMultiplier(it)
                    },
                    selected = settings.holdSpeedMultiplier,
                    onSelect = {
                        onSettingsChanged(settings.copy(holdSpeedMultiplier = it))
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    strings.holdSpeedHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.orientation)
                ChoiceRow(
                    options = listOf(
                        OrientationMode.AUTO to strings.orientationAuto,
                        OrientationMode.PORTRAIT to strings.orientationPortrait,
                        OrientationMode.LANDSCAPE to strings.orientationLandscape
                    ),
                    selected = settings.orientationMode,
                    onSelect = { onSettingsChanged(settings.copy(orientationMode = it)) }
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            strings.backgroundPlayback,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            strings.backgroundPlaybackHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.backgroundPlayback,
                        onCheckedChange = {
                            onSettingsChanged(settings.copy(backgroundPlayback = it))
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    strings.orientationHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SettingsCard(title = strings.updates) {
                Text(
                    strings.currentVersion.format(currentVersionName),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            strings.autoCheckUpdates,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            strings.autoCheckUpdatesHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Switch(
                        checked = settings.autoCheckUpdates,
                        onCheckedChange = {
                            onSettingsChanged(settings.copy(autoCheckUpdates = it))
                        }
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onCheckForUpdates,
                    enabled = !checkingForUpdates,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (checkingForUpdates) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(strings.checkingForUpdates)
                    } else {
                        Text(strings.checkForUpdates)
                    }
                }
            }
        }

        item {
            SettingsCard(title = strings.imageSettings, hint = strings.imageHint) {
                ImageAdjustmentControls(
                    adjustments = settings.imageAdjustments,
                    strings = strings,
                    onChange = {
                        onSettingsChanged(settings.copy(imageAdjustments = it).normalized())
                    }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onSettingsChanged(settings.copy(imageAdjustments = ImageAdjustments()))
                    },
                    enabled = !settings.imageAdjustments.isDefault,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.resetImage)
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    hint: String? = null,
    content: @Composable () -> Unit
) {
    val palette = LocalStarPalette.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = palette.text
            )
            if (!hint.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted
                )
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> ChoiceRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            FilterChip(
                selected = value == selected,
                onClick = { onSelect(value) },
                label = { Text(label) }
            )
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FontChoiceRow(
    settings: AppSettings,
    strings: AppStrings,
    onSelect: (FontChoice) -> Unit
) {
    val options = listOf(
        FontChoice.DEFAULT to strings.fontDefault,
        FontChoice.NOTO_SANS to strings.fontNotoSans,
        FontChoice.KUFI to strings.fontKufi,
        FontChoice.NASKH to strings.fontNaskh,
        FontChoice.NASTALIQ to strings.fontNastaliq,
        FontChoice.MONOSPACE to strings.fontMono
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (choice, label) ->
            FilterChip(
                selected = choice == settings.fontChoice,
                onClick = { onSelect(choice) },
                label = {
                    Text(
                        label,
                        fontFamily = starFontFamily(
                            settings.copy(
                                fontChoice = choice,
                                fontWeightChoice = FontWeightChoice.AUTO
                            )
                        ),
                        fontSize = 15.sp
                    )
                }
            )
        }
    }
}
