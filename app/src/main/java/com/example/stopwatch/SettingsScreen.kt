package com.example.stopwatch

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkTrack
import com.example.ui.theme.DemGioTheme
import com.example.ui.theme.MutedWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleDivider

@Composable
fun SettingsScreen(
    isTwoFingerResetEnabled: Boolean,
    onToggleTwoFingerReset: (Boolean) -> Unit,
    isAuraFarmingEnabled: Boolean,
    onToggleAuraFarming: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    versionName: String = BuildConfig.VERSION_NAME,
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("settings_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .fillMaxWidth(),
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
                        contentDescription = stringResource(R.string.settings_back_cd),
                        tint = PureWhite,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.settings_title),
                    color = PureWhite,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            HorizontalDivider(color = SubtleDivider, thickness = 1.dp)

            SettingsToggleRow(
                title = stringResource(R.string.settings_two_finger_reset_title),
                description = if (isTwoFingerResetEnabled) {
                    stringResource(R.string.settings_two_finger_reset_on)
                } else {
                    stringResource(R.string.settings_two_finger_reset_off)
                },
                checked = isTwoFingerResetEnabled,
                onCheckedChange = onToggleTwoFingerReset,
                rowTestTag = "settings_two_finger_row",
                switchTestTag = "settings_two_finger_switch",
                modifier = Modifier.padding(top = 12.dp),
            )

            HorizontalDivider(
                color = SubtleDivider,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )

            SettingsToggleRow(
                title = stringResource(R.string.settings_aura_farming_title),
                description = stringResource(R.string.settings_aura_farming_desc),
                checked = isAuraFarmingEnabled,
                onCheckedChange = onToggleAuraFarming,
                rowTestTag = "settings_aura_farming_row",
                switchTestTag = "settings_aura_farming_switch",
            )

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp)
                    .testTag("settings_footer"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_version_format, versionName),
                    color = MutedWhite,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        letterSpacing = 0.3.sp,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("settings_version_text"),
                )
                Text(
                    text = stringResource(R.string.settings_author),
                    color = MutedWhite,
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
}

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    rowTestTag: String,
    switchTestTag: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .heightIn(min = 72.dp)
            .clickable(role = Role.Switch) {
                onCheckedChange(!checked)
            }
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag(rowTestTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = PureWhite,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Text(
                text = description,
                color = MutedWhite,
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
                checkedThumbColor = PureBlack,
                checkedTrackColor = PureWhite,
                checkedBorderColor = PureWhite,
                uncheckedThumbColor = PureWhite,
                uncheckedTrackColor = DarkTrack,
                uncheckedBorderColor = DarkOutline,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SettingsScreenPreview() {
    DemGioTheme {
        SettingsScreen(
            isTwoFingerResetEnabled = true,
            onToggleTwoFingerReset = {},
            isAuraFarmingEnabled = false,
            onToggleAuraFarming = {},
            onBack = {},
            versionName = "1.4",
        )
    }
}
