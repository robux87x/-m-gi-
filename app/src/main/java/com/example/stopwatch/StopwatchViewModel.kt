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
    val isTwoFingerResetEnabled: Boolean = false,
    val isVibrationEnabled: Boolean = true,
    val isLandscapeMode: Boolean = false,
    val isAuraFarmingEnabled: Boolean = false,
    val selectedTrackId: String = AudioTrackItem.TRACK_ID_BE_SU_BE_SU,
    val customTracks: List<AudioTrackItem> = emptyList(),
    val audioRevision: Int = 0,
    val language: AppLanguage = AppLanguage.VI,
    val font: AppFont = AppFont.SANS,
    val theme: AppTheme = AppTheme.DARK,
    val backgroundColorArgb: Int = DEFAULT_BG_COLOR,
    val textColorArgb: Int = DEFAULT_TEXT_COLOR,
    val destination: ScreenDestination = ScreenDestination.STOPWATCH,
) {
    fun selectedTrack(): AudioTrackItem {
        return AudioTrackItem.BUILT_IN_TRACKS.firstOrNull { it.id == selectedTrackId }
            ?: customTracks.firstOrNull { it.id == selectedTrackId }
            ?: AudioTrackItem.BE_SU_BE_SU
    }

    companion object {
        const val DEFAULT_BG_COLOR: Int = 0xFF000000.toInt()
        const val DEFAULT_TEXT_COLOR: Int = 0xFFFFFFFF.toInt()
    }
}

class StopwatchViewModel(
    private val clockNanos: () -> Long = { SystemClock.elapsedRealtimeNanos() },
    initialTwoFingerResetEnabled: Boolean = false,
    initialVibrationEnabled: Boolean = true,
    initialLandscapeMode: Boolean = false,
    initialAuraFarmingEnabled: Boolean = false,
    initialSelectedTrackId: String = AudioTrackItem.TRACK_ID_BE_SU_BE_SU,
    initialCustomTracks: List<AudioTrackItem> = emptyList(),
    initialLanguage: AppLanguage = AppLanguage.VI,
    initialFont: AppFont = AppFont.SANS,
    initialTheme: AppTheme = AppTheme.DARK,
    initialBackgroundColorArgb: Int = StopwatchUiState.DEFAULT_BG_COLOR,
    initialTextColorArgb: Int = StopwatchUiState.DEFAULT_TEXT_COLOR,
    private val onPersistTwoFingerReset: (Boolean) -> Unit = {},
    private val onPersistVibration: (Boolean) -> Unit = {},
    private val onPersistLandscapeMode: (Boolean) -> Unit = {},
    private val onPersistAuraFarming: (Boolean) -> Unit = {},
    private val onPersistSelectedTrackId: (String) -> Unit = {},
    private val onPersistCustomTracks: (List<AudioTrackItem>) -> Unit = {},
    private val onPersistLanguage: (AppLanguage) -> Unit = {},
    private val onPersistFont: (AppFont) -> Unit = {},
    private val onPersistTheme: (AppTheme) -> Unit = {},
    private val onPersistBackgroundColor: (Int) -> Unit = {},
    private val onPersistTextColor: (Int) -> Unit = {},
) : ViewModel() {

    private val resolvedInitialTrackId: String = when {
        AudioTrackItem.BUILT_IN_TRACKS.any { it.id == initialSelectedTrackId } -> initialSelectedTrackId
        initialCustomTracks.any { it.id == initialSelectedTrackId } -> initialSelectedTrackId
        else -> AudioTrackItem.TRACK_ID_BE_SU_BE_SU
    }

    private val _uiState = MutableStateFlow(
        StopwatchUiState(
            isTwoFingerResetEnabled = initialTwoFingerResetEnabled,
            isVibrationEnabled = initialVibrationEnabled,
            isLandscapeMode = initialLandscapeMode,
            isAuraFarmingEnabled = initialAuraFarmingEnabled,
            selectedTrackId = resolvedInitialTrackId,
            customTracks = initialCustomTracks,
            language = initialLanguage,
            font = initialFont,
            theme = initialTheme,
            backgroundColorArgb = initialBackgroundColorArgb,
            textColorArgb = initialTextColorArgb,
        ),
    )
    val uiState: StateFlow<StopwatchUiState> = _uiState.asStateFlow()

    /**
     * When isTwoFingerResetEnabled == false (DEFAULT):
     *   IDLE (0.000) -> RUNNING -> STOPPED -> IDLE (0.000) -> RUNNING
     * When isTwoFingerResetEnabled == true:
     *   IDLE (0.000) -> RUNNING -> STOPPED -> RUNNING (immediate restart)
     *   and two-finger tap resets to IDLE (0.000).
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

                StopwatchPhase.STOPPED -> {
                    if (current.isTwoFingerResetEnabled) {
                        current.copy(
                            phase = StopwatchPhase.RUNNING,
                            startTimeNanos = nowNanos,
                            frozenElapsedMillis = 0L,
                        )
                    } else {
                        current.copy(
                            phase = StopwatchPhase.IDLE,
                            startTimeNanos = 0L,
                            frozenElapsedMillis = 0L,
                        )
                    }
                }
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
        _uiState.update { it.copy(destination = ScreenDestination.SETTINGS) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(destination = ScreenDestination.STOPWATCH) }
    }

    fun openCustomize() {
        _uiState.update { it.copy(destination = ScreenDestination.CUSTOMIZE) }
    }

    fun closeCustomize() {
        _uiState.update { it.copy(destination = ScreenDestination.SETTINGS) }
    }

    fun setTwoFingerResetEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isTwoFingerResetEnabled = enabled) }
        onPersistTwoFingerReset(enabled)
    }

    fun setVibrationEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isVibrationEnabled = enabled) }
        onPersistVibration(enabled)
    }

    fun setLandscapeMode(enabled: Boolean) {
        _uiState.update { it.copy(isLandscapeMode = enabled) }
        onPersistLandscapeMode(enabled)
    }

    fun setAuraFarmingEnabled(enabled: Boolean) {
        _uiState.update { it.copy(isAuraFarmingEnabled = enabled) }
        onPersistAuraFarming(enabled)
    }

    fun selectTrack(trackId: String) {
        val current = _uiState.value
        val valid = AudioTrackItem.BUILT_IN_TRACKS.any { it.id == trackId } ||
            current.customTracks.any { it.id == trackId }
        val targetId = if (valid) trackId else AudioTrackItem.TRACK_ID_BE_SU_BE_SU
        _uiState.update {
            it.copy(
                selectedTrackId = targetId,
                audioRevision = it.audioRevision + 1,
            )
        }
        onPersistSelectedTrackId(targetId)
    }

    fun addCustomTrack(track: AudioTrackItem) {
        val updatedTracks = _uiState.value.customTracks + track
        _uiState.update {
            it.copy(
                customTracks = updatedTracks,
                selectedTrackId = track.id,
                audioRevision = it.audioRevision + 1,
            )
        }
        onPersistCustomTracks(updatedTracks)
        onPersistSelectedTrackId(track.id)
    }

    fun deleteSelectedCustomTrack() {
        val current = _uiState.value
        val selected = current.selectedTrack()
        if (selected.isBuiltIn) return
        val updatedTracks = current.customTracks.filterNot { it.id == selected.id }
        val fallbackId = AudioTrackItem.TRACK_ID_BE_SU_BE_SU
        _uiState.update {
            it.copy(
                customTracks = updatedTracks,
                selectedTrackId = fallbackId,
                audioRevision = it.audioRevision + 1,
            )
        }
        onPersistCustomTracks(updatedTracks)
        onPersistSelectedTrackId(fallbackId)
    }

    fun deleteAllCustomTracks() {
        val current = _uiState.value
        val selected = current.selectedTrack()
        val nextTrackId = if (selected.isBuiltIn) current.selectedTrackId else AudioTrackItem.TRACK_ID_BE_SU_BE_SU
        _uiState.update {
            it.copy(
                customTracks = emptyList(),
                selectedTrackId = nextTrackId,
                audioRevision = it.audioRevision + 1,
            )
        }
        onPersistCustomTracks(emptyList())
        onPersistSelectedTrackId(nextTrackId)
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
        onPersistLanguage(language)
    }

    fun setFont(font: AppFont) {
        _uiState.update { it.copy(font = font) }
        onPersistFont(font)
    }

    fun setThemePreset(theme: AppTheme) {
        val bg = when (theme) {
            AppTheme.DARK -> StopwatchUiState.DEFAULT_BG_COLOR
            AppTheme.LIGHT -> StopwatchUiState.DEFAULT_TEXT_COLOR
        }
        val fg = when (theme) {
            AppTheme.DARK -> StopwatchUiState.DEFAULT_TEXT_COLOR
            AppTheme.LIGHT -> StopwatchUiState.DEFAULT_BG_COLOR
        }
        _uiState.update {
            it.copy(
                theme = theme,
                backgroundColorArgb = bg,
                textColorArgb = fg,
            )
        }
        onPersistTheme(theme)
        onPersistBackgroundColor(bg)
        onPersistTextColor(fg)
    }

    fun setBackgroundColor(argb: Int) {
        _uiState.update { it.copy(backgroundColorArgb = argb) }
        onPersistBackgroundColor(argb)
    }

    fun setTextColor(argb: Int) {
        _uiState.update { it.copy(textColorArgb = argb) }
        onPersistTextColor(argb)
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
        private val initialVibrationEnabled: Boolean,
        private val initialLandscapeMode: Boolean,
        private val initialAuraFarmingEnabled: Boolean,
        private val initialSelectedTrackId: String,
        private val initialCustomTracks: List<AudioTrackItem>,
        private val initialLanguage: AppLanguage,
        private val initialFont: AppFont,
        private val initialTheme: AppTheme,
        private val initialBackgroundColorArgb: Int,
        private val initialTextColorArgb: Int,
        private val onPersistTwoFingerReset: (Boolean) -> Unit,
        private val onPersistVibration: (Boolean) -> Unit,
        private val onPersistLandscapeMode: (Boolean) -> Unit,
        private val onPersistAuraFarming: (Boolean) -> Unit,
        private val onPersistSelectedTrackId: (String) -> Unit,
        private val onPersistCustomTracks: (List<AudioTrackItem>) -> Unit,
        private val onPersistLanguage: (AppLanguage) -> Unit,
        private val onPersistFont: (AppFont) -> Unit,
        private val onPersistTheme: (AppTheme) -> Unit,
        private val onPersistBackgroundColor: (Int) -> Unit,
        private val onPersistTextColor: (Int) -> Unit,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StopwatchViewModel(
                initialTwoFingerResetEnabled = initialTwoFingerResetEnabled,
                initialVibrationEnabled = initialVibrationEnabled,
                initialLandscapeMode = initialLandscapeMode,
                initialAuraFarmingEnabled = initialAuraFarmingEnabled,
                initialSelectedTrackId = initialSelectedTrackId,
                initialCustomTracks = initialCustomTracks,
                initialLanguage = initialLanguage,
                initialFont = initialFont,
                initialTheme = initialTheme,
                initialBackgroundColorArgb = initialBackgroundColorArgb,
                initialTextColorArgb = initialTextColorArgb,
                onPersistTwoFingerReset = onPersistTwoFingerReset,
                onPersistVibration = onPersistVibration,
                onPersistLandscapeMode = onPersistLandscapeMode,
                onPersistAuraFarming = onPersistAuraFarming,
                onPersistSelectedTrackId = onPersistSelectedTrackId,
                onPersistCustomTracks = onPersistCustomTracks,
                onPersistLanguage = onPersistLanguage,
                onPersistFont = onPersistFont,
                onPersistTheme = onPersistTheme,
                onPersistBackgroundColor = onPersistBackgroundColor,
                onPersistTextColor = onPersistTextColor,
            ) as T
        }
    }

    companion object {
        private const val NANOS_PER_MILLI = 1_000_000L
    }
}
