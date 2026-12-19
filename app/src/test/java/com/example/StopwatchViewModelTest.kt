package com.example

import com.example.stopwatch.AppFont
import com.example.stopwatch.AppLanguage
import com.example.stopwatch.AppTheme
import com.example.stopwatch.StopwatchFormatter
import com.example.stopwatch.StopwatchPhase
import com.example.stopwatch.StopwatchViewModel
import com.example.stopwatch.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

        vm.onTap()
        assertEquals(StopwatchPhase.RUNNING, vm.uiState.value.phase)
        fakeNanos += 1_234_000_000L
        assertEquals(1_234L, vm.currentElapsedMillis())

        vm.onTap()
        assertEquals(StopwatchPhase.STOPPED, vm.uiState.value.phase)
        fakeNanos += 5_000_000_000L
        assertEquals(1_234L, vm.currentElapsedMillis())

        vm.onTap()
        assertEquals(StopwatchPhase.RUNNING, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
        fakeNanos += 500_000_000L
        assertEquals(500L, vm.currentElapsedMillis())
    }

    @Test
    fun reset_returnsToIdleZeroFromRunningAndStopped() {
        val vm = createViewModel()

        vm.onTap()
        fakeNanos += 2_345_000_000L
        vm.onReset()
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())

        vm.onTap()
        fakeNanos += 987_000_000L
        vm.onTap()
        vm.onReset()
        assertEquals(StopwatchPhase.IDLE, vm.uiState.value.phase)
        assertEquals(0L, vm.currentElapsedMillis())
    }

    @Test
    fun preferences_andCustomAudio_updateAndPersist() {
        var persistedLang: AppLanguage? = null
        var persistedFont: AppFont? = null
        var persistedTheme: AppTheme? = null
        var persistedAudio: String? = "unset"

        val vm = StopwatchViewModel(
            clockNanos = { fakeNanos },
            onPersistLanguage = { persistedLang = it },
            onPersistFont = { persistedFont = it },
            onPersistTheme = { persistedTheme = it },
            onPersistCustomAudioName = { persistedAudio = it },
        )

        assertEquals(AppLanguage.VI, vm.uiState.value.language)
        assertEquals(AppFont.SANS, vm.uiState.value.font)
        assertEquals(AppTheme.DARK, vm.uiState.value.theme)
        assertEquals(false, vm.uiState.value.isAuraFarmingEnabled)
        assertNull(vm.uiState.value.customAudioName)

        vm.setLanguage(AppLanguage.EN)
        assertEquals(AppLanguage.EN, persistedLang)
        vm.setFont(AppFont.ORIGINAL)
        assertEquals(AppFont.ORIGINAL, persistedFont)
        vm.setTheme(AppTheme.LIGHT)
        assertEquals(AppTheme.LIGHT, persistedTheme)

        vm.setCustomAudioName("my_track.mp3")
        assertEquals("my_track.mp3", vm.uiState.value.customAudioName)
        assertEquals("my_track.mp3", persistedAudio)
        val revAfterSet = vm.uiState.value.audioRevision

        vm.setCustomAudioName(null)
        assertNull(vm.uiState.value.customAudioName)
        assertNull(persistedAudio)
        assertEquals(revAfterSet + 1, vm.uiState.value.audioRevision)
    }

    @Test
    fun vietnameseStrings_matchRequestedLabels() {
        val vi = stringsFor(AppLanguage.VI)
        assertEquals("Chạm hai ngón để về 0", vi.twoFingerResetTitle)
        assertEquals("Đang tắt - bật để phát nhạc khi tính giờ", vi.auraFarmingOffDesc)
        assertEquals("Đang bật - bật để phát nhạc khi tính giờ", vi.auraFarmingOnDesc)
        assertEquals("Thay nhạc", vi.changeMusicTitle)
        assertEquals("JetBrains Mono", vi.fontOriginal)
        assertEquals("by Hoàng Quang Đạo", vi.authorCredit)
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
