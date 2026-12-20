package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.stopwatch.AppFont

@Composable
fun DemGioTheme(
    backgroundColor: Color = DefaultDarkBg,
    textColor: Color = PureWhite,
    appFont: AppFont = AppFont.SANS,
    content: @Composable () -> Unit,
) {
    val isDarkBackground = backgroundColor.luminance() < 0.5f
    val surfaceVariant = if (isDarkBackground) {
        lerp(backgroundColor, PureWhite, 0.09f)
    } else {
        lerp(backgroundColor, PureBlack, 0.06f)
    }
    val outlineVariant = if (isDarkBackground) {
        lerp(backgroundColor, PureWhite, 0.14f)
    } else {
        lerp(backgroundColor, PureBlack, 0.12f)
    }
    val outline = if (isDarkBackground) {
        lerp(backgroundColor, PureWhite, 0.36f)
    } else {
        lerp(backgroundColor, PureBlack, 0.28f)
    }
    val onSurfaceVariant = lerp(textColor, backgroundColor, 0.38f)

    val colorScheme = if (isDarkBackground) {
        darkColorScheme(
            primary = textColor,
            onPrimary = backgroundColor,
            secondary = textColor,
            onSecondary = backgroundColor,
            tertiary = textColor,
            onTertiary = backgroundColor,
            background = backgroundColor,
            onBackground = textColor,
            surface = backgroundColor,
            onSurface = textColor,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant,
        )
    } else {
        lightColorScheme(
            primary = textColor,
            onPrimary = backgroundColor,
            secondary = textColor,
            onSecondary = backgroundColor,
            tertiary = textColor,
            onTertiary = backgroundColor,
            background = backgroundColor,
            onBackground = textColor,
            surface = backgroundColor,
            onSurface = textColor,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant,
        )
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
