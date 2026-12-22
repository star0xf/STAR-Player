package com.star.player.feature.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.star.player.core.localization.AppStrings
import com.star.player.core.settings.AppDefaults
import com.star.player.core.settings.AppThemePalette
import com.star.player.core.settings.AppLanguage
import com.star.player.core.settings.AppSettings
import com.star.player.core.settings.FontChoice
import com.star.player.core.settings.FontWeightChoice
import com.star.player.core.settings.ImageAdjustments
import com.star.player.core.settings.OrientationMode
import com.star.player.core.settings.ThemeMode
import com.star.player.core.theme.AccentColorChoices
import com.star.player.core.theme.LocalStarCornerRadius
import com.star.player.core.theme.LocalStarPalette
import com.star.player.core.theme.starPalette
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
            SettingsCard(title = strings.appearance, hint = strings.appThemeHint, defaultExpanded = true) {
                SectionLabel(strings.appTheme)
                ThemePaletteRow(settings = settings, strings = strings) {
                    onSettingsChanged(settings.copy(appTheme = it))
                }
                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.accentColor)
                AccentColorRow(settings = settings, strings = strings) {
                    onSettingsChanged(settings.copy(accentColor = it))
                }
                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.cornerRadius)
                ChoiceRow(
                    options = AppDefaults.CORNER_RADIUS_OPTIONS_DP.map { radius ->
                        radius to when (radius) {
                            0 -> strings.cornerSharp
                            10 -> strings.cornerSoft
                            28 -> strings.cornerExtraRound
                            else -> strings.cornerRound
                        }
                    },
                    selected = settings.cornerRadiusDp,
                    onSelect = {
                        onSettingsChanged(settings.copy(cornerRadiusDp = it))
                    }
                )
                SettingsDivider()
                SectionLabel(strings.themeModeLabel)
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
            SettingsCard(title = strings.playbackSection) {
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
                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.defaultPlaybackSpeed)
                ChoiceRow(
                    options = AppDefaults.PLAYBACK_SPEEDS.map {
                        it to formatSpeedMultiplier(it)
                    },
                    selected = settings.playbackSpeed,
                    onSelect = {
                        onSettingsChanged(settings.copy(playbackSpeed = it))
                    }
                )

            }
        }

        item {
            SettingsCard(title = strings.gesturesSection) {
                SectionLabel(strings.controlsHideAfter)
                ChoiceRow(
                    options = AppDefaults.CONTROLS_HIDE_OPTIONS_MS.map { ms ->
                        ms to if (ms == 0) {
                            strings.neverHide
                        } else {
                            strings.secondsShort.format(ms / 1000)
                        }
                    },
                    selected = settings.controlsHideMs,
                    onSelect = {
                        onSettingsChanged(settings.copy(controlsHideMs = it))
                    }
                )

                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.swipeSeekAmount)
                ChoiceRow(
                    options = AppDefaults.SWIPE_SEEK_MINUTE_OPTIONS.map {
                        it to strings.minutesShort.format(it)
                    },
                    selected = settings.swipeSeekMinutes,
                    onSelect = {
                        onSettingsChanged(settings.copy(swipeSeekMinutes = it))
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    strings.swipeSeekHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.aspectDefault)
                ChoiceRow(
                    options = listOf(
                        0 to strings.aspectFit,
                        1 to strings.aspectFill,
                        2 to strings.aspectZoom
                    ),
                    selected = settings.aspectMode,
                    onSelect = {
                        onSettingsChanged(settings.copy(aspectMode = it))
                    }
                )

                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.repeatDefault)
                ChoiceRow(
                    options = listOf(
                        0 to strings.repeatOff,
                        1 to strings.repeatAll,
                        2 to strings.repeatOne
                    ),
                    selected = settings.repeatMode,
                    onSelect = {
                        onSettingsChanged(settings.copy(repeatMode = it))
                    }
                )

                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    title = strings.shuffleDefault,
                    checked = settings.shuffle,
                    onCheckedChange = {
                        onSettingsChanged(settings.copy(shuffle = it))
                    }
                )
                ToggleRow(
                    title = strings.gestureHorizontalSeek,
                    checked = settings.gestureHorizontalSeek,
                    onCheckedChange = {
                        onSettingsChanged(settings.copy(gestureHorizontalSeek = it))
                    }
                )
                ToggleRow(
                    title = strings.gestureVertical,
                    checked = settings.gestureVertical,
                    onCheckedChange = {
                        onSettingsChanged(settings.copy(gestureVertical = it))
                    }
                )
                ToggleRow(
                    title = strings.doubleTapCenter,
                    checked = settings.doubleTapCenterPlayPause,
                    onCheckedChange = {
                        onSettingsChanged(
                            settings.copy(doubleTapCenterPlayPause = it)
                        )
                    }
                )
                ToggleRow(
                    title = strings.systemBarsWithControls,
                    hint = strings.systemBarsHint,
                    checked = settings.showSystemBarsWithControls,
                    onCheckedChange = {
                        onSettingsChanged(
                            settings.copy(showSystemBarsWithControls = it)
                        )
                    }
                )
                ToggleRow(
                    title = strings.animations,
                    hint = strings.animationsHint,
                    checked = settings.animationsEnabled,
                    onCheckedChange = {
                        onSettingsChanged(settings.copy(animationsEnabled = it))
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    strings.orientationHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SettingsCard(title = strings.subtitleSettings) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionLabel(strings.subtitleSize, modifier = Modifier.weight(1f))
                    Text("${(settings.subtitleTextScale * 100).roundToInt()}%")
                }
                Slider(
                    value = settings.subtitleTextScale,
                    onValueChange = {
                        onSettingsChanged(
                            settings.copy(subtitleTextScale = it).normalized()
                        )
                    },
                    valueRange = 0.7f..1.6f,
                    steps = 8
                )
                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.subtitleColor)
                ChoiceRow(
                    options = listOf(
                        0 to strings.colorWhite,
                        1 to strings.colorYellow,
                        2 to strings.colorCyan,
                        3 to strings.colorGreen
                    ),
                    selected = settings.subtitleColor,
                    onSelect = {
                        onSettingsChanged(settings.copy(subtitleColor = it))
                    }
                )
                Spacer(Modifier.height(16.dp))
                SectionLabel(strings.subtitleBackground)
                ChoiceRow(
                    options = listOf(
                        0 to strings.backgroundNone,
                        1 to strings.backgroundTranslucent,
                        2 to strings.backgroundBlack
                    ),
                    selected = settings.subtitleBackground,
                    onSelect = {
                        onSettingsChanged(settings.copy(subtitleBackground = it))
                    }
                )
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

    }
}

@Composable
private fun SettingsCard(
    title: String,
    hint: String? = null,
    defaultExpanded: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = LocalStarPalette.current
    var expanded by rememberSaveable(title) { mutableStateOf(defaultExpanded) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(LocalStarCornerRadius.current)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.text
                    )
                    if (!hint.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.muted
                        )
                    }
                }
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = palette.muted
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(Modifier.padding(bottom = 16.dp)) {
                    content()
                }
            }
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

@Composable
private fun ToggleRow(
    title: String,
    hint: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (!hint.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemePaletteRow(
    settings: AppSettings,
    strings: AppStrings,
    onSelect: (AppThemePalette) -> Unit
) {
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val options = listOf(
        AppThemePalette.STAR to strings.themeStar,
        AppThemePalette.OCEAN to strings.themeOcean,
        AppThemePalette.FOREST to strings.themeForest,
        AppThemePalette.ROSE to strings.themeRose,
        AppThemePalette.VIOLET to strings.themeViolet,
        AppThemePalette.MONO to strings.themeMono
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { (theme, label) ->
            val preview = starPalette(theme, dark)
            val selected = theme == settings.appTheme
            Column(
                modifier = Modifier
                    .width(96.dp)
                    .clip(RoundedCornerShape(LocalStarCornerRadius.current))
                    .background(preview.background)
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) preview.accent else preview.outline,
                        shape = RoundedCornerShape(LocalStarCornerRadius.current)
                    )
                    .clickable { onSelect(theme) }
                    .padding(10.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(preview.surfaceVariant)
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .height(12.dp)
                            .width(12.dp)
                            .clip(CircleShape)
                            .background(preview.accent)
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier
                            .height(8.dp)
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(preview.muted)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    label,
                    color = preview.text,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccentColorRow(
    settings: AppSettings,
    strings: AppStrings,
    onSelect: (Int) -> Unit
) {
    val palette = LocalStarPalette.current
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AccentColorChoices.forEachIndexed { index, color ->
            val selected = index == settings.accentColor
            if (color == null) {
                FilterChip(
                    selected = selected,
                    onClick = { onSelect(index) },
                    label = { Text(strings.accentThemeDefault) }
                )
            } else {
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .width(38.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) palette.text else palette.outline,
                            shape = CircleShape
                        )
                        .clickable { onSelect(index) }
                )
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    Spacer(Modifier.height(18.dp))
    HorizontalDivider(color = LocalStarPalette.current.outline.copy(alpha = 0.5f))
    Spacer(Modifier.height(18.dp))
}
