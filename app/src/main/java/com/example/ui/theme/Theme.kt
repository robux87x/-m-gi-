package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.example.stopwatch.AppFont
import com.example.stopwatch.AppTheme

private val PureBlackColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    secondary = PureWhite,
    onSecondary = PureBlack,
    tertiary = PureWhite,
    onTertiary = PureBlack,
    background = PureBlack,
    onBackground = PureWhite,
    surface = PureBlack,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    outlineVariant = DarkDivider,
)

private val PureWhiteColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    secondary = PureBlack,
    onSecondary = PureWhite,
    tertiary = PureBlack,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = PureBlack,
    surface = PureWhite,
    onSurface = PureBlack,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMuted,
    outline = LightOutline,
    outlineVariant = LightDivider,
)

@Composable
fun DemGioTheme(
    appTheme: AppTheme = AppTheme.DARK,
    appFont: AppFont = AppFont.SANS,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (appTheme) {
        AppTheme.DARK -> PureBlackColorScheme
        AppTheme.LIGHT -> PureWhiteColorScheme
    }
    val fontFamily = when (appFont) {
        AppFont.ORIGINAL -> JetBrainsMonoFontFamily
        AppFont.SANS -> InterFontFamily
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = createStopwatchTypography(fontFamily),
        content = content,
    )
}
