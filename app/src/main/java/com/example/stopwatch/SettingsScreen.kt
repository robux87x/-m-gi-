package com.example.stopwatch

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.DemGioTheme

@Composable
fun SettingsScreen(
    uiState: StopwatchUiState,
    strings: AppStrings,
    onToggleTwoFingerReset: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggleAuraFarming: (Boolean) -> Unit,
    onPickCustomMusic: () -> Unit,
    onSelectTrack: (String) -> Unit,
    onDeleteCustomMusic: () -> Unit,
    onDeleteAllCustomTracks: () -> Unit,
    onOpenCustomize: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    versionName: String = BuildConfig.VERSION_NAME,
) {
    BackHandler(onBack = onBack)

    var showMusicPicker by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current
    val selectedTrack = uiState.selectedTrack()
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("settings_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = strings.settingsBackCd,
                        tint = colors.onBackground,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = strings.settingsTitle,
                    color = colors.onBackground,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)

            SettingsToggleRow(
                title = strings.twoFingerResetTitle,
                description = if (uiState.isTwoFingerResetEnabled) {
                    strings.twoFingerResetOnDesc
                } else {
                    strings.twoFingerResetOffDesc
                },
                checked = uiState.isTwoFingerResetEnabled,
                onCheckedChange = onToggleTwoFingerReset,
                rowTestTag = "settings_two_finger_row",
                switchTestTag = "settings_two_finger_switch",
                modifier = Modifier.padding(top = 12.dp),
            )

            SettingsDivider()

            SettingsToggleRow(
                title = strings.vibrationTitle,
                description = if (uiState.isVibrationEnabled) {
                    strings.vibrationOnDesc
                } else {
                    strings.vibrationOffDesc
                },
                checked = uiState.isVibrationEnabled,
                onCheckedChange = onToggleVibration,
                rowTestTag = "settings_vibration_row",
                switchTestTag = "settings_vibration_switch",
            )

            SettingsDivider()

            SettingsToggleRow(
                title = strings.auraFarmingTitle,
                description = if (uiState.isAuraFarmingEnabled) {
                    strings.auraFarmingOnDesc
                } else {
                    strings.auraFarmingOffDesc
                },
                checked = uiState.isAuraFarmingEnabled,
                onCheckedChange = onToggleAuraFarming,
                onLongClick = {
                    if (uiState.isVibrationEnabled) {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    showMusicPicker = true
                },
                rowTestTag = "settings_aura_farming_row",
                switchTestTag = "settings_aura_farming_switch",
            )

            AnimatedVisibility(
                visible = uiState.isAuraFarmingEnabled,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                CustomMusicSubRow(
                    title = strings.changeMusicTitle,
                    subtitle = selectedTrack.displayName,
                    hasCustomMusic = !selectedTrack.isBuiltIn,
                    deleteCd = strings.deleteMusicCd,
                    onPickMusic = onPickCustomMusic,
                    onDeleteMusic = onDeleteCustomMusic,
                )
            }

            SettingsDivider()

            // Navigate to dedicated Customize screen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .heightIn(min = 72.dp)
                    .clickable(role = Role.Button, onClick = onOpenCustomize)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
                    .testTag("settings_customize_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.customizeTitle,
                        color = colors.onBackground,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                    Text(
                        text = strings.customizeDesc,
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                // Overlapping mini color dots previewing current bg + text colors
                Box(modifier = Modifier.size(width = 36.dp, height = 24.dp)) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(uiState.backgroundColorArgb))
                            .border(1.dp, colors.outline, CircleShape)
                            .align(Alignment.CenterStart),
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .offset(x = 12.dp)
                            .clip(CircleShape)
                            .background(Color(uiState.textColorArgb))
                            .border(1.dp, colors.outline, CircleShape)
                            .align(Alignment.CenterStart),
                    )
                }

                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }

            SettingsDivider()

            SettingsOptionRow(
                title = strings.languageTitle,
                options = listOf(
                    AppLanguage.VI to strings.languageVi,
                    AppLanguage.EN to strings.languageEn,
                ),
                selected = uiState.language,
                onSelect = onSelectLanguage,
                rowTestTag = "settings_language_row",
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .testTag("settings_footer"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = String.format(strings.versionFormat, versionName),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        letterSpacing = 0.3.sp,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("settings_version_text"),
                )
                Text(
                    text = strings.authorCredit,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        letterSpacing = 0.3.sp,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("settings_author_credit"),
                )
            }
        }
    }

    if (showMusicPicker) {
        MusicPickerDialog(
            strings = strings,
            builtInTracks = AudioTrackItem.BUILT_IN_TRACKS,
            customTracks = uiState.customTracks,
            selectedTrackId = selectedTrack.id,
            onSelectTrack = onSelectTrack,
            onDeleteAllCustomTracks = onDeleteAllCustomTracks,
            onDismiss = { showMusicPicker = false },
        )
    }
}

@Composable
internal fun SettingsDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

@Composable
private fun CustomMusicSubRow(
    title: String,
    subtitle: String,
    hasCustomMusic: Boolean,
    deleteCd: String,
    onPickMusic: () -> Unit,
    onDeleteMusic: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceVariant)
                .heightIn(min = 52.dp)
                .clickable(role = Role.Button, onClick = onPickMusic)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("settings_change_music_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_music_note),
                contentDescription = null,
                tint = colors.onBackground,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = colors.onBackground,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                Text(
                    text = subtitle,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        IconButton(
            onClick = onDeleteMusic,
            enabled = hasCustomMusic,
            modifier = Modifier
                .alpha(if (hasCustomMusic) 1f else 0.35f)
                .testTag("settings_delete_music_button"),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = deleteCd,
                tint = colors.onBackground,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    rowTestTag: String,
    switchTestTag: String,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val clickModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            role = Role.Switch,
            onClick = { onCheckedChange(!checked) },
            onLongClick = onLongClick,
        )
    } else {
        Modifier.clickable(role = Role.Switch) {
            onCheckedChange(!checked)
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .heightIn(min = 72.dp)
            .then(clickModifier)
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag(rowTestTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.onBackground,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Text(
                text = description,
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                ),
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(switchTestTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.background,
                checkedTrackColor = colors.onBackground,
                checkedBorderColor = colors.onBackground,
                uncheckedThumbColor = colors.onBackground,
                uncheckedTrackColor = colors.surfaceVariant,
                uncheckedBorderColor = colors.outline,
            ),
        )
    }
}

@Composable
internal fun <T> SettingsOptionRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    rowTestTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag(rowTestTag),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title,
            color = colors.onBackground,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp))
                .background(colors.surfaceVariant)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isSelected) colors.onBackground else colors.surfaceVariant)
                        .clickable(role = Role.RadioButton) { onSelect(value) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("${rowTestTag}_${label.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) colors.background else colors.onBackground,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SettingsScreenDarkPreview() {
    DemGioTheme {
        SettingsScreen(
            uiState = StopwatchUiState(isAuraFarmingEnabled = true),
            strings = stringsFor(AppLanguage.VI),
            onToggleTwoFingerReset = {},
            onToggleVibration = {},
            onToggleAuraFarming = {},
            onPickCustomMusic = {},
            onSelectTrack = {},
            onDeleteCustomMusic = {},
            onDeleteAllCustomTracks = {},
            onOpenCustomize = {},
            onSelectLanguage = {},
            onBack = {},
            versionName = "1.7",
        )
    }
}
