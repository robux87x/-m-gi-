package com.example.stopwatch

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.DemGioTheme
import com.example.ui.theme.SubtleWhiteRipple
import kotlinx.coroutines.isActive

@Composable
fun StopwatchRoute(
    viewModel: StopwatchViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var displayMillis by remember { mutableLongStateOf(viewModel.currentElapsedMillis()) }

    val view = LocalView.current
    DisposableEffect(view, uiState.phase) {
        view.keepScreenOn = uiState.phase == StopwatchPhase.RUNNING
        onDispose {
            view.keepScreenOn = false
        }
    }

    LaunchedEffect(uiState.phase, uiState.startTimeNanos, uiState.frozenElapsedMillis) {
        when (uiState.phase) {
            StopwatchPhase.IDLE -> {
                displayMillis = 0L
            }

            StopwatchPhase.STOPPED -> {
                displayMillis = uiState.frozenElapsedMillis
            }

            StopwatchPhase.RUNNING -> {
                displayMillis = viewModel.currentElapsedMillis()
                while (isActive) {
                    withFrameNanos {
                        displayMillis = viewModel.currentElapsedMillis()
                    }
                }
            }
        }
    }

    StopwatchScreen(
        phase = uiState.phase,
        displayMillis = displayMillis,
        onTap = viewModel::onTap,
        modifier = modifier,
    )
}

@Composable
fun StopwatchScreen(
    phase: StopwatchPhase,
    displayMillis: Long,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "stopwatch_press_scale",
    )

    val formattedTime = StopwatchFormatter.formatElapsedMillis(displayMillis)

    val stateLabel = when (phase) {
        StopwatchPhase.IDLE -> stringResource(R.string.state_idle)
        StopwatchPhase.RUNNING -> stringResource(R.string.state_running)
        StopwatchPhase.STOPPED -> stringResource(R.string.state_stopped)
    }

    val tapActionLabel = when (phase) {
        StopwatchPhase.IDLE -> stringResource(R.string.action_start)
        StopwatchPhase.RUNNING -> stringResource(R.string.action_stop)
        StopwatchPhase.STOPPED -> stringResource(R.string.action_restart)
    }

    val accessibilityDescription = stringResource(
        R.string.cd_stopwatch_status,
        formattedTime,
        stateLabel,
    )

    val triggerTap = {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onTap()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("stopwatch_surface")
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = SubtleWhiteRipple,
                ),
                onClickLabel = tapActionLabel,
                role = Role.Button,
                onClick = triggerTap,
            )
            .semantics {
                contentDescription = accessibilityDescription
                stateDescription = stateLabel
                role = Role.Button
                onClick(label = tapActionLabel) {
                    triggerTap()
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
            val usableWidthDp = maxWidth.value.coerceAtLeast(180f)
            val usableHeightDp = maxHeight.value.coerceAtLeast(120f)
            val charCount = formattedTime.length.coerceAtLeast(5)
            // JetBrains Mono glyphs occupy ~0.60em horizontally; add a slight safety margin
            // so the timer stays crisp on a single line across phones, foldables, and tablets.
            val widthConstrainedSp = usableWidthDp / (charCount * 0.64f)
            val heightConstrainedSp = usableHeightDp * 0.42f
            val targetFontSizeSp = minOf(widthConstrainedSp, heightConstrainedSp, 160f) / fontScale

            Text(
                text = formattedTime,
                modifier = Modifier
                    .testTag("stopwatch_display")
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = targetFontSizeSp.coerceAtLeast(24f).sp,
                    lineHeight = (targetFontSizeSp.coerceAtLeast(24f) * 1.1f).sp,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun StopwatchScreenIdlePreview() {
    DemGioTheme {
        StopwatchScreen(
            phase = StopwatchPhase.IDLE,
            displayMillis = 0L,
            onTap = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun StopwatchScreenRunningPreview() {
    DemGioTheme {
        StopwatchScreen(
            phase = StopwatchPhase.RUNNING,
            displayMillis = 12_345L,
            onTap = {},
        )
    }
}
