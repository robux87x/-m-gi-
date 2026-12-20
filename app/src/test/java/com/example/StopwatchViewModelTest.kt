package com.example

import com.example.stopwatch.AppFont
import com.example.stopwatch.AppLanguage
import com.example.stopwatch.AppTheme
import com.example.stopwatch.AudioTrackItem
import com.example.stopwatch.ScreenDestination
import com.example.stopwatch.StopwatchFormatter
import com.example.stopwatch.StopwatchPhase
import com.example.stopwatch.StopwatchViewModel
import com.example.stopwatch.formatHexRgb
import com.example.stopwatch.parseHexRgb
import com.example.stopwatch.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    fun navigation_landscape_andCustomColors_updateAndPersist() {
        var persistedLandscape: Boolean? = null
        var persistedBg: Int? = null
        var persistedText: Int? = null

        val vm = StopwatchViewModel(
            clockNanos = { fakeNanos },
            onPersistLandscapeMode = { persistedLandscape = it },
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

        // Landscape defaults to false
        assertEquals(false, vm.uiState.value.isLandscapeMode)
        vm.setLandscapeMode(true)
        assertEquals(true, vm.uiState.value.isLandscapeMode)
        assertEquals(true, persistedLandscape)

        // Default dark background is #141414
        assertEquals(0xFF141414.toInt(), vm.uiState.value.backgroundColorArgb)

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

        // Theme presets use #141414 for dark and #FFFFFF for light
        vm.setThemePreset(AppTheme.LIGHT)
        assertEquals(0xFFFFFFFF.toInt(), vm.uiState.value.backgroundColorArgb)
        assertEquals(0xFF141414.toInt(), vm.uiState.value.textColorArgb)

        vm.setThemePreset(AppTheme.DARK)
        assertEquals(0xFF141414.toInt(), vm.uiState.value.backgroundColorArgb)
        assertEquals(0xFFFFFFFF.toInt(), vm.uiState.value.textColorArgb)
    }

    @Test
    fun musicLibrary_builtIns_history_andDeleteAll_workProperly() {
        var persistedTracks: List<AudioTrackItem>? = null
        var persistedSelectedId: String? = null

        val vm = StopwatchViewModel(
            clockNanos = { fakeNanos },
            onPersistCustomTracks = { persistedTracks = it },
            onPersistSelectedTrackId = { persistedSelectedId = it },
        )

        // Defaults to "be su be su"
        assertEquals(AudioTrackItem.TRACK_ID_BE_SU_BE_SU, vm.uiState.value.selectedTrackId)
        assertEquals("be su be su", vm.uiState.value.selectedTrack().displayName)
        assertEquals(
            listOf("be su be su", "hai phút hơn"),
            AudioTrackItem.BUILT_IN_TRACKS.map { it.displayName },
        )

        // Switch to built-in "hai phút hơn"
        vm.selectTrack(AudioTrackItem.TRACK_ID_HAI_PHUT_HON)
        assertEquals("hai phút hơn", vm.uiState.value.selectedTrack().displayName)
        assertEquals(AudioTrackItem.TRACK_ID_HAI_PHUT_HON, persistedSelectedId)

        // Add two custom tracks — both preserved in history
        val custom1 = AudioTrackItem(id = "custom:1", displayName = "track_1.mp3", isBuiltIn = false, fileName = "1.mp3")
        val custom2 = AudioTrackItem(id = "custom:2", displayName = "track_2.mp3", isBuiltIn = false, fileName = "2.mp3")
        vm.addCustomTrack(custom1)
        vm.addCustomTrack(custom2)
        assertEquals(listOf(custom1, custom2), vm.uiState.value.customTracks)
        assertEquals("track_2.mp3", vm.uiState.value.selectedTrack().displayName)
        assertEquals(listOf(custom1, custom2), persistedTracks)

        // Switch back to custom1 and delete selected only
        vm.selectTrack(custom1.id)
        vm.deleteSelectedCustomTrack()
        assertEquals(listOf(custom2), vm.uiState.value.customTracks)
        assertEquals(AudioTrackItem.TRACK_ID_BE_SU_BE_SU, vm.uiState.value.selectedTrackId)

        // Select remaining custom track and delete all -> reverts to "be su be su"
        vm.selectTrack(custom2.id)
        vm.deleteAllCustomTracks()
        assertTrue(vm.uiState.value.customTracks.isEmpty())
        assertEquals(AudioTrackItem.TRACK_ID_BE_SU_BE_SU, vm.uiState.value.selectedTrackId)
        assertEquals(emptyList<AudioTrackItem>(), persistedTracks)
        assertEquals(AudioTrackItem.TRACK_ID_BE_SU_BE_SU, persistedSelectedId)
    }

    @Test
    fun preferences_defaultsAndLabelsMatchSpec() {
        val vm = createViewModel()
        assertEquals(AppLanguage.VI, vm.uiState.value.language)
        assertEquals(AppFont.SANS, vm.uiState.value.font)
        assertEquals(AppTheme.DARK, vm.uiState.value.theme)
        assertEquals(0xFF141414.toInt(), vm.uiState.value.backgroundColorArgb)
        assertEquals(false, vm.uiState.value.isAuraFarmingEnabled)
        assertEquals(false, vm.uiState.value.isLandscapeMode)
        assertTrue(vm.uiState.value.customTracks.isEmpty())

        val vi = stringsFor(AppLanguage.VI)
        assertEquals("Tùy chỉnh", vi.customizeTitle)
        assertEquals("Thêm nhạc", vi.changeMusicTitle)
        assertEquals("Xoay ngang", vi.landscapeTitle)
        assertEquals("Xóa hết", vi.deleteAllMusic)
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
