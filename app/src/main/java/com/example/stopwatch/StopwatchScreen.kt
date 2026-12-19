package com.example.stopwatch

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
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
        onReset = viewModel::onReset,
        modifier = modifier,
    )
}

@Composable
fun StopwatchScreen(
    phase: StopwatchPhase,
    displayMillis: Long,
    onTap: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    var isPressed by remember { mutableStateOf(false) }

    val currentPhase by rememberUpdatedState(phase)
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnReset by rememberUpdatedState(onReset)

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

    val resetActionLabel = stringResource(R.string.action_reset)

    val accessibilityDescription = stringResource(
        R.string.cd_stopwatch_status,
        formattedTime,
        stateLabel,
    )

    val triggerSingleTap = {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        currentOnTap()
    }

    val triggerReset = {
        if (currentPhase != StopwatchPhase.IDLE) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        currentOnReset()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("stopwatch_surface")
            .indication(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = SubtleWhiteRipple,
                ),
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    val press = PressInteraction.Press(firstDown.position)
                    interactionSource.tryEmit(press)
                    isPressed = true

                    var maxPointerCount = 1
                    var anyPressed = true
                    var anyCancelled = false

                    while (anyPressed) {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount > maxPointerCount) {
                            maxPointerCount = pressedCount
                        }
                        if (event.changes.any { it.isConsumed }) {
                            anyCancelled = true
                        }
                        event.changes.forEach { it.consume() }
                        anyPressed = pressedCount > 0
                    }

                    isPressed = false
                    if (anyCancelled) {
                        interactionSource.tryEmit(PressInteraction.Cancel(press))
                    } else {
                        interactionSource.tryEmit(PressInteraction.Release(press))
                        if (maxPointerCount >= 2) {
                            triggerReset()
                        } else {
                            triggerSingleTap()
                        }
                    }
                }
            }
            .semantics {
                contentDescription = accessibilityDescription
                stateDescription = stateLabel
                role = Role.Button
                onClick(label = tapActionLabel) {
                    triggerSingleTap()
                    true
                }
                customActions = listOf(
                    CustomAccessibilityAction(label = resetActionLabel) {
                        triggerReset()
                        true
                    },
                )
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
            onReset = {},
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
            onReset = {},
        )
    }
}
