package com.example.stopwatch

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
    val isTwoFingerResetEnabled: Boolean = true,
    val isAuraFarmingEnabled: Boolean = false,
    val isSettingsOpen: Boolean = false,
)

class StopwatchViewModel(
    private val clockNanos: () -> Long = { SystemClock.elapsedRealtimeNanos() },
    initialTwoFingerResetEnabled: Boolean = true,
    initialAuraFarmingEnabled: Boolean = false,
    private val onPersistTwoFingerReset: (Boolean) -> Unit = {},
    private val onPersistAuraFarming: (Boolean) -> Unit = {},
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StopwatchUiState(
            isTwoFingerResetEnabled = initialTwoFingerResetEnabled,
            isAuraFarmingEnabled = initialAuraFarmingEnabled,
        ),
    )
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
                StopwatchPhase.IDLE -> current.copy(
                    phase = StopwatchPhase.RUNNING,
                    startTimeNanos = nowNanos,
                    frozenElapsedMillis = 0L,
                )

                StopwatchPhase.RUNNING -> {
                    val elapsedMillis = ((nowNanos - current.startTimeNanos).coerceAtLeast(0L)) / NANOS_PER_MILLI
                    current.copy(
                        phase = StopwatchPhase.STOPPED,
                        startTimeNanos = 0L,
                        frozenElapsedMillis = elapsedMillis,
                    )
                }

                StopwatchPhase.STOPPED -> current.copy(
                    phase = StopwatchPhase.RUNNING,
                    startTimeNanos = nowNanos,
                    frozenElapsedMillis = 0L,
                )
            }
        }
    }

    fun onReset() {
        if (!_uiState.value.isTwoFingerResetEnabled) return
        _uiState.update { current ->
            current.copy(
                phase = StopwatchPhase.IDLE,
                startTimeNanos = 0L,
                frozenElapsedMillis = 0L,
            )
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(isSettingsOpen = true) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(isSettingsOpen = false) }
    }

    fun setTwoFingerResetEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isTwoFingerResetEnabled = enabled) }
        onPersistTwoFingerReset(enabled)
    }

    fun setAuraFarmingEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isAuraFarmingEnabled = enabled) }
        onPersistAuraFarming(enabled)
    }

    fun currentElapsedMillis(): Long {
        val snapshot = _uiState.value
        return when (snapshot.phase) {
            StopwatchPhase.IDLE -> 0L
            StopwatchPhase.STOPPED -> snapshot.frozenElapsedMillis
            StopwatchPhase.RUNNING -> ((clockNanos() - snapshot.startTimeNanos).coerceAtLeast(0L)) / NANOS_PER_MILLI
        }
    }

    class Factory(
        private val initialTwoFingerResetEnabled: Boolean,
        private val initialAuraFarmingEnabled: Boolean,
        private val onPersistTwoFingerReset: (Boolean) -> Unit,
        private val onPersistAuraFarming: (Boolean) -> Unit,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StopwatchViewModel(
                initialTwoFingerResetEnabled = initialTwoFingerResetEnabled,
                initialAuraFarmingEnabled = initialAuraFarmingEnabled,
                onPersistTwoFingerReset = onPersistTwoFingerReset,
                onPersistAuraFarming = onPersistAuraFarming,
            ) as T
        }
    }

    companion object {
        private const val NANOS_PER_MILLI = 1_000_000L
    }
}
