package com.example.stopwatch

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DemGioTheme

private enum class ActiveColorTarget {
    BACKGROUND,
    TEXT,
}

@Composable
fun CustomizeScreen(
    uiState: StopwatchUiState,
    strings: AppStrings,
    onSelectThemePreset: (AppTheme) -> Unit,
    onSelectBackgroundColor: (Int) -> Unit,
    onSelectTextColor: (Int) -> Unit,
    onSelectFont: (AppFont) -> Unit,
    onToggleLandscape: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var colorTarget by remember { mutableStateOf<ActiveColorTarget?>(null) }
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("customize_screen"),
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
                    modifier = Modifier.testTag("customize_back_button"),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = strings.customizeBackCd,
                        tint = colors.onBackground,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = strings.customizeTitle,
                    color = colors.onBackground,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)

            // Live mini stopwatch preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 16.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(uiState.backgroundColorArgb))
                    .border(1.dp, colors.outlineVariant, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "0.000",
                    color = Color(uiState.textColorArgb),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 42.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }

            ColorPickerRow(
                title = strings.backgroundColorTitle,
                colorArgb = uiState.backgroundColorArgb,
                onClick = { colorTarget = ActiveColorTarget.BACKGROUND },
                testTag = "customize_bg_color_row",
            )

            SettingsDivider()

            ColorPickerRow(
                title = strings.textColorTitle,
                colorArgb = uiState.textColorArgb,
                onClick = { colorTarget = ActiveColorTarget.TEXT },
                testTag = "customize_text_color_row",
            )

            SettingsDivider()

            SettingsOptionRow(
                title = strings.fontTitle,
                options = listOf(
                    AppFont.SANS to strings.fontSans,
                    AppFont.ORIGINAL to strings.fontOriginal,
                ),
                selected = uiState.font,
                onSelect = onSelectFont,
                rowTestTag = "customize_font_row",
            )

            SettingsDivider()

            SettingsToggleRow(
                title = strings.landscapeTitle,
                description = if (uiState.isLandscapeMode) {
                    strings.landscapeOnDesc
                } else {
                    strings.landscapeOffDesc
                },
                checked = uiState.isLandscapeMode,
                onCheckedChange = onToggleLandscape,
                rowTestTag = "customize_landscape_row",
                switchTestTag = "customize_landscape_switch",
            )

            SettingsDivider()

            SettingsOptionRow(
                title = strings.themeTitle,
                options = listOf(
                    AppTheme.DARK to strings.themeDark,
                    AppTheme.LIGHT to strings.themeLight,
                ),
                selected = if (
                    uiState.backgroundColorArgb == StopwatchUiState.DEFAULT_BG_COLOR &&
                    uiState.textColorArgb == StopwatchUiState.DEFAULT_TEXT_COLOR
                ) {
                    AppTheme.DARK
                } else if (
                    uiState.backgroundColorArgb == StopwatchUiState.DEFAULT_TEXT_COLOR &&
                    uiState.textColorArgb == StopwatchUiState.DEFAULT_BG_COLOR
                ) {
                    AppTheme.LIGHT
                } else {
                    null
                },
                onSelect = onSelectThemePreset,
                rowTestTag = "customize_theme_row",
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    when (colorTarget) {
        ActiveColorTarget.BACKGROUND -> {
            ColorPickerDialog(
                title = strings.backgroundColorTitle,
                initialColorArgb = uiState.backgroundColorArgb,
                previewBackgroundArgb = uiState.backgroundColorArgb,
                previewTextArgb = uiState.textColorArgb,
                isEditingBackground = true,
                cancelLabel = strings.cancelAction,
                applyLabel = strings.applyAction,
                hexLabel = strings.hexColorLabel,
                onDismiss = { colorTarget = null },
                onConfirm = { pickedArgb ->
                    onSelectBackgroundColor(pickedArgb)
                    colorTarget = null
                },
            )
        }

        ActiveColorTarget.TEXT -> {
            ColorPickerDialog(
                title = strings.textColorTitle,
                initialColorArgb = uiState.textColorArgb,
                previewBackgroundArgb = uiState.backgroundColorArgb,
                previewTextArgb = uiState.textColorArgb,
                isEditingBackground = false,
                cancelLabel = strings.cancelAction,
                applyLabel = strings.applyAction,
                hexLabel = strings.hexColorLabel,
                onDismiss = { colorTarget = null },
                onConfirm = { pickedArgb ->
                    onSelectTextColor(pickedArgb)
                    colorTarget = null
                },
            )
        }

        null -> Unit
    }
}

@Composable
private fun ColorPickerRow(
    title: String,
    colorArgb: Int,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .heightIn(min = 68.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag(testTag),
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
                text = "#${formatHexRgb(colorArgb)}",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(colorArgb))
                .border(1.5.dp, colors.outline, CircleShape),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun CustomizeScreenPreview() {
    DemGioTheme {
        CustomizeScreen(
            uiState = StopwatchUiState(),
            strings = stringsFor(AppLanguage.VI),
            onSelectThemePreset = {},
            onSelectBackgroundColor = {},
            onSelectTextColor = {},
            onSelectFont = {},
            onToggleLandscape = {},
            onBack = {},
        )
    }
}
