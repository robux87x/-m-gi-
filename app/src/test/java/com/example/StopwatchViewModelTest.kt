package com.example

import com.example.stopwatch.AppFont
import com.example.stopwatch.AppLanguage
import com.example.stopwatch.AppTheme
import com.example.stopwatch.ScreenDestination
import com.example.stopwatch.StopwatchFormatter
import com.example.stopwatch.StopwatchPhase
import com.example.stopwatch.StopwatchViewModel
import com.example.stopwatch.formatHexRgb
import com.example.stopwatch.parseHexRgb
import com.example.stopwatch.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StopwatchViewModelTest {

    private var fakeNanos = 1_000_000_000L
    private fun createViewModel() = StopwatchViewModel(clockNanos = { fakeNanos })

    @Test
    fun defaultMode_tapCycleIsStartStopResetToZeroStart() {
        val vm = createViewModel()
        assertEquals(false, vm.uiState.value.isTwoFingerResetEnabled)
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)

        // Tap 1: start
        vm.onTap()
        assertEquals(StopwatchPhase.RUNNING, vm.uiState.value.phase)
        fakeNanos += 1_234_000_000L
        assertEquals(1_234L, vm.currentElapsedMillis())

        // Tap 2: stop
        vm.onTap()
        assertEquals(StopwatchPhase.STOPPED, vm.uiState.value.phase)
        fakeNanos += 5_000_000_000L
        assertEquals(1_234L, vm.currentElapsedMillis())

        // Tap 3: reset to 0.000 and wait (IDLE)
        vm.onTap()
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())

        // Tap 4: start again
        vm.onTap()
        assertEquals(StopwatchPhase.RUNNING, vm.uiState.value.phase)
        fakeNanos += 500_000_000L
        assertEquals(500L, vm.currentElapsedMillis())
    }

    @Test
    fun twoFingerMode_keepsLegacyCycleAndReset() {
        val vm = StopwatchViewModel(
            clockNanos = { fakeNanos },
            initialTwoFingerResetEnabled = true,
        )

        // Tap 1 -> RUNNING
        vm.onTap()
        fakeNanos += 2_000_000_000L
        // Tap 2 -> STOPPED
        vm.onTap()
        assertEquals(StopwatchPhase.STOPPED, vm.uiState.value.phase)
        // Tap 3 -> immediately restart RUNNING from 0
        vm.onTap()
        assertEquals(StopwatchPhase.RUNNING, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
        fakeNanos += 750_000_000L
        assertEquals(750L, vm.currentElapsedMillis())

        // Two-finger reset -> IDLE 0.000
        vm.onReset()
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
    }

    @Test
    fun navigation_vibration_andCustomColors_updateAndPersist() {
        var persistedVib: Boolean? = null
        var persistedBg: Int? = null
        var persistedText: Int? = null

        val vm = StopwatchViewModel(
            clockNanos = { fakeNanos },
            onPersistVibration = { persistedVib = it },
            onPersistBackgroundColor = { persistedBg = it },
            onPersistTextColor = { persistedText = it },
        )

        // Screen navigation
        assertEquals(ScreenDestination.STOPWATCH, vm.uiState.value.destination)
        vm.openSettings()
        assertEquals(ScreenDestination.SETTINGS, vm.uiState.value.destination)
        vm.openCustomize()
        assertEquals(ScreenDestination.CUSTOMIZE, vm.uiState.value.destination)
        vm.closeCustomize()
        assertEquals(ScreenDestination.SETTINGS, vm.uiState.value.destination)
        vm.closeSettings()
        assertEquals(ScreenDestination.STOPWATCH, vm.uiState.value.destination)

        // Vibration defaults to true
        assertEquals(true, vm.uiState.value.isVibrationEnabled)
        vm.setVibrationEnabled(false)
        assertEquals(false, vm.uiState.value.isVibrationEnabled)
        assertEquals(false, persistedVib)

        // Custom 16M colors
        val cyan = 0xFF00BCD4.toInt()
        val yellow = 0xFFFFEB3B.toInt()
        vm.setBackgroundColor(cyan)
        vm.setTextColor(yellow)
        assertEquals(cyan, vm.uiState.value.backgroundColorArgb)
        assertEquals(yellow, vm.uiState.value.textColorArgb)
        assertEquals(cyan, persistedBg)
        assertEquals(yellow, persistedText)
        assertEquals("00BCD4", formatHexRgb(cyan))
        assertEquals(cyan, parseHexRgb("00BCD4"))

        // Theme preset restores black/white or white/black
        vm.setThemePreset(AppTheme.LIGHT)
        assertEquals(0xFFFFFFFF.toInt(), vm.uiState.value.backgroundColorArgb)
        assertEquals(0xFF000000.toInt(), vm.uiState.value.textColorArgb)
    }

    @Test
    fun preferences_defaultsAndLabelsMatchSpec() {
        val vm = createViewModel()
        assertEquals(AppLanguage.VI, vm.uiState.value.language)
        assertEquals(AppFont.SANS, vm.uiState.value.font)
        assertEquals(AppTheme.DARK, vm.uiState.value.theme)
        assertEquals(false, vm.uiState.value.isAuraFarmingEnabled)
        assertNull(vm.uiState.value.customAudioName)

        val vi = stringsFor(AppLanguage.VI)
        assertEquals("Tùy chỉnh", vi.customizeTitle)
        assertEquals("Rung", vi.vibrationTitle)
        assertEquals("Chọn màu nền", vi.backgroundColorTitle)
        assertEquals("Chọn màu chữ", vi.textColorTitle)
        assertEquals("Chạm hai ngón để về 0", vi.twoFingerResetTitle)
        assertEquals("JetBrains Mono", vi.fontOriginal)
        assertEquals("by Hoàng Quang Đạo", vi.authorCredit)
    }

    @Test
    fun formatter_formatsSubMinuteMinuteAndHourCorrectly() {
        assertEquals("0.000", StopwatchFormatter.formatElapsedMillis(0L))
        assertEquals("0.000", StopwatchFormatter.formatElapsedMillis(-100L))
        assertEquals("12.345", StopwatchFormatter.formatElapsedMillis(12_345L))
        assertEquals("1:00.000", StopwatchFormatter.formatElapsedMillis(60_000L))
        assertEquals("1:00:00.000", StopwatchFormatter.formatElapsedMillis(3_600_000L))
    }
}
