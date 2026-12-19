package com.example.stopwatch

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class StopwatchPhase {
    IDLE,
    RUNNING,
    STOPPED,
}

data class StopwatchUiState(
    val phase: StopwatchPhase = StopwatchPhase.IDLE,
    val startTimeNanos: Long = 0L,
    val frozenElapsedMillis: Long = 0L,
)

class StopwatchViewModel(
    private val clockNanos: () -> Long = { SystemClock.elapsedRealtimeNanos() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(StopwatchUiState())
    val uiState: StateFlow<StopwatchUiState> = _uiState.asStateFlow()

    /**
     * Single-tap cycle:
     * IDLE (0.000) -> RUNNING (counts continuously)
     * RUNNING -> STOPPED (freezes current time)
     * STOPPED -> RUNNING (resets to 0.000 and immediately counts from the beginning)
     */
    fun onTap() {
        val nowNanos = clockNanos()
        _uiState.update { current ->
            when (current.phase) {
                StopwatchPhase.IDLE -> StopwatchUiState(
                    phase = StopwatchPhase.RUNNING,
                    startTimeNanos = nowNanos,
                    frozenElapsedMillis = 0L,
                )

                StopwatchPhase.RUNNING -> {
                    val elapsedMillis = ((nowNanos - current.startTimeNanos).coerceAtLeast(0L)) / NANOS_PER_MILLI
                    StopwatchUiState(
                        phase = StopwatchPhase.STOPPED,
                        startTimeNanos = 0L,
                        frozenElapsedMillis = elapsedMillis,
                    )
                }

                StopwatchPhase.STOPPED -> StopwatchUiState(
                    phase = StopwatchPhase.RUNNING,
                    startTimeNanos = nowNanos,
                    frozenElapsedMillis = 0L,
                )
            }
        }
    }

    fun onReset() {
        _uiState.value = StopwatchUiState(
            phase = StopwatchPhase.IDLE,
            startTimeNanos = 0L,
            frozenElapsedMillis = 0L,
        )
    }

    fun currentElapsedMillis(): Long {
        val snapshot = _uiState.value
        return when (snapshot.phase) {
            StopwatchPhase.IDLE -> 0L
            StopwatchPhase.STOPPED -> snapshot.frozenElapsedMillis
            StopwatchPhase.RUNNING -> ((clockNanos() - snapshot.startTimeNanos).coerceAtLeast(0L)) / NANOS_PER_MILLI
        }
    }

    companion object {
        private const val NANOS_PER_MILLI = 1_000_000L
    }
}
