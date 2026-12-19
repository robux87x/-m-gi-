package com.example

import com.example.stopwatch.StopwatchFormatter
import com.example.stopwatch.StopwatchPhase
import com.example.stopwatch.StopwatchViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class StopwatchViewModelTest {

    private var fakeNanos = 1_000_000_000L
    private fun createViewModel() = StopwatchViewModel(clockNanos = { fakeNanos })

    @Test
    fun initialState_isIdleAtZero() {
        val vm = createViewModel()
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
        assertEquals("0.000", StopwatchFormatter.formatElapsedMillis(vm.currentElapsedMillis()))
    }

    @Test
    fun tapCycle_startStopRestartFromBeginning() {
        val vm = createViewModel()

        // Tap 1: start running
        vm.onTap()
        assertEquals(StopwatchPhase.RUNNING, vm.uiState.value.phase)
        fakeNanos += 1_234_000_000L // +1.234s
        assertEquals(1_234L, vm.currentElapsedMillis())

        // Tap 2: stop and freeze at exact time
        vm.onTap()
        assertEquals(StopwatchPhase.STOPPED, vm.uiState.value.phase)
        fakeNanos += 5_000_000_000L // time keeps advancing while stopped
        assertEquals(1_234L, vm.currentElapsedMillis())

        // Tap 3: reset to 0 and immediately count again from the beginning
        vm.onTap()
        assertEquals(StopwatchPhase.RUNNING, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
        fakeNanos += 500_000_000L // +0.500s
        assertEquals(500L, vm.currentElapsedMillis())
    }

    @Test
    fun reset_returnsToIdleZeroFromRunningAndStopped() {
        val vm = createViewModel()

        // Reset while running
        vm.onTap()
        fakeNanos += 2_345_000_000L
        assertEquals(2_345L, vm.currentElapsedMillis())
        vm.onReset()
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
        assertEquals("0.000", StopwatchFormatter.formatElapsedMillis(vm.currentElapsedMillis()))

        // Reset while stopped
        vm.onTap()
        fakeNanos += 987_000_000L
        vm.onTap()
        assertEquals(StopwatchPhase.STOPPED, vm.uiState.value.phase)
        vm.onReset()
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
        assertEquals("0.000", StopwatchFormatter.formatElapsedMillis(vm.currentElapsedMillis()))
    }

    @Test
    fun settings_andTwoFingerResetToggle_workAsExpected() {
        var persisted: Boolean? = null
        val vm = StopwatchViewModel(
            clockNanos = { fakeNanos },
            initialTwoFingerResetEnabled = true,
            onPersistTwoFingerReset = { persisted = it },
        )

        assertEquals(false, vm.uiState.value.isSettingsOpen)
        vm.openSettings()
        assertEquals(true, vm.uiState.value.isSettingsOpen)
        vm.closeSettings()
        assertEquals(false, vm.uiState.value.isSettingsOpen)

        vm.setTwoFingerResetEnabled(false)
        assertEquals(false, vm.uiState.value.isTwoFingerResetEnabled)
        assertEquals(false, persisted)

        vm.onTap()
        fakeNanos += 1_500_000_000L
        vm.onReset()
        assertEquals(StopwatchPhase.RUNNING, vm.uiState.value.phase)
        assertEquals(1_500L, vm.currentElapsedMillis())

        vm.setTwoFingerResetEnabled(true)
        assertEquals(true, persisted)
        vm.onReset()
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
    }

    @Test
    fun auraFarming_defaultsToOffAndPersistsToggle() {
        var persistedAura: Boolean? = null
        val vm = StopwatchViewModel(
            clockNanos = { fakeNanos },
            onPersistAuraFarming = { persistedAura = it },
        )

        assertEquals(false, vm.uiState.value.isAuraFarmingEnabled)
        vm.setAuraFarmingEnabled(true)
        assertEquals(true, vm.uiState.value.isAuraFarmingEnabled)
        assertEquals(true, persistedAura)

        vm.setAuraFarmingEnabled(false)
        assertEquals(false, vm.uiState.value.isAuraFarmingEnabled)
        assertEquals(false, persistedAura)
    }

    @Test
    fun formatter_formatsSubMinuteMinuteAndHourCorrectly() {
        assertEquals("0.000", StopwatchFormatter.formatElapsedMillis(0L))
        assertEquals("0.000", StopwatchFormatter.formatElapsedMillis(-100L))
        assertEquals("0.005", StopwatchFormatter.formatElapsedMillis(5L))
        assertEquals("12.345", StopwatchFormatter.formatElapsedMillis(12_345L))
        assertEquals("59.999", StopwatchFormatter.formatElapsedMillis(59_999L))
        assertEquals("1:00.000", StopwatchFormatter.formatElapsedMillis(60_000L))
        assertEquals("12:34.567", StopwatchFormatter.formatElapsedMillis(754_567L))
        assertEquals("1:00:00.000", StopwatchFormatter.formatElapsedMillis(3_600_000L))
        assertEquals("2:05:09.008", StopwatchFormatter.formatElapsedMillis(7_509_008L))
    }
}
