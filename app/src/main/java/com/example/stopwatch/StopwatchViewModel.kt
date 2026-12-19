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
    val customAudioName: String? = null,
    val audioRevision: Int = 0,
    val language: AppLanguage = AppLanguage.VI,
    val font: AppFont = AppFont.SANS,
    val theme: AppTheme = AppTheme.DARK,
    val isSettingsOpen: Boolean = false,
)

class StopwatchViewModel(
    private val clockNanos: () -> Long = { SystemClock.elapsedRealtimeNanos() },
    initialTwoFingerResetEnabled: Boolean = true,
    initialAuraFarmingEnabled: Boolean = false,
    initialCustomAudioName: String? = null,
    initialLanguage: AppLanguage = AppLanguage.VI,
    initialFont: AppFont = AppFont.SANS,
    initialTheme: AppTheme = AppTheme.DARK,
    private val onPersistTwoFingerReset: (Boolean) -> Unit = {},
    private val onPersistAuraFarming: (Boolean) -> Unit = {},
    private val onPersistCustomAudioName: (String?) -> Unit = {},
    private val onPersistLanguage: (AppLanguage) -> Unit = {},
    private val onPersistFont: (AppFont) -> Unit = {},
    private val onPersistTheme: (AppTheme) -> Unit = {},
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StopwatchUiState(
            isTwoFingerResetEnabled = initialTwoFingerResetEnabled,
            isAuraFarmingEnabled = initialAuraFarmingEnabled,
            customAudioName = initialCustomAudioName,
            language = initialLanguage,
            font = initialFont,
            theme = initialTheme,
        ),
    )
    val uiState: StateFlow<StopwatchUiState> = _uiState.asStateFlow()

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

    fun setCustomAudioName(name: String?) {
        _uiState.update {
            it.copy(
                customAudioName = name,
                audioRevision = it.audioRevision + 1,
            )
        }
        onPersistCustomAudioName(name)
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        onPersistLanguage(language)
    }

    fun setFont(font: AppFont) {
        _uiState.update { it.copy(font = font) }
        onPersistFont(font)
    }

    fun setTheme(theme: AppTheme) {
        _uiState.update { it.copy(theme = theme) }
        onPersistTheme(theme)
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
        private val initialCustomAudioName: String?,
        private val initialLanguage: AppLanguage,
        private val initialFont: AppFont,
        private val initialTheme: AppTheme,
        private val onPersistTwoFingerReset: (Boolean) -> Unit,
        private val onPersistAuraFarming: (Boolean) -> Unit,
        private val onPersistCustomAudioName: (String?) -> Unit,
        private val onPersistLanguage: (AppLanguage) -> Unit,
        private val onPersistFont: (AppFont) -> Unit,
        private val onPersistTheme: (AppTheme) -> Unit,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StopwatchViewModel(
                initialTwoFingerResetEnabled = initialTwoFingerResetEnabled,
                initialAuraFarmingEnabled = initialAuraFarmingEnabled,
                initialCustomAudioName = initialCustomAudioName,
                initialLanguage = initialLanguage,
                initialFont = initialFont,
                initialTheme = initialTheme,
                onPersistTwoFingerReset = onPersistTwoFingerReset,
                onPersistAuraFarming = onPersistAuraFarming,
                onPersistCustomAudioName = onPersistCustomAudioName,
                onPersistLanguage = onPersistLanguage,
                onPersistFont = onPersistFont,
                onPersistTheme = onPersistTheme,
            ) as T
        }
    }

    companion object {
        private const val NANOS_PER_MILLI = 1_000_000L
    }
}
