package com.example.stopwatch

enum class AppLanguage(val key: String) {
    VI("vi"),
    EN("en");

    companion object {
        fun fromKey(key: String?): AppLanguage = entries.firstOrNull { it.key == key } ?: VI
    }
}

enum class AppFont(val key: String) {
    ORIGINAL("mono"),
    SANS("sans");

    companion object {
        fun fromKey(key: String?): AppFont = entries.firstOrNull { it.key == key } ?: SANS
    }
}

enum class AppTheme(val key: String) {
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromKey(key: String?): AppTheme = entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class ScreenDestination {
    STOPWATCH,
    SETTINGS,
    CUSTOMIZE,
}

data class AudioTrackItem(
    val id: String,
    val displayName: String,
    val isBuiltIn: Boolean,
    val fileName: String? = null,
) {
    companion object {
        const val TRACK_ID_BE_SU_BE_SU = "builtin:be_su_be_su"
        const val TRACK_ID_HAI_PHUT_HON = "builtin:hai_phut_hon"

        val BE_SU_BE_SU = AudioTrackItem(
            id = TRACK_ID_BE_SU_BE_SU,
            displayName = "be su be su",
            isBuiltIn = true,
        )

        val HAI_PHUT_HON = AudioTrackItem(
            id = TRACK_ID_HAI_PHUT_HON,
            displayName = "hai phút hơn",
            isBuiltIn = true,
        )

        val BUILT_IN_TRACKS: List<AudioTrackItem> = listOf(BE_SU_BE_SU, HAI_PHUT_HON)
    }
}

data class AppStrings(
    val stateIdle: String,
    val stateRunning: String,
    val stateStopped: String,
    val actionStart: String,
    val actionStop: String,
    val actionRestart: String,
    val actionReset: String,
    val actionOpenSettings: String,
    val statusFormat: String,
    val settingsTitle: String,
    val settingsBackCd: String,
    val customizeTitle: String,
    val customizeDesc: String,
    val customizeBackCd: String,
    val twoFingerResetTitle: String,
    val twoFingerResetOnDesc: String,
    val twoFingerResetOffDesc: String,
    val vibrationTitle: String,
    val vibrationOnDesc: String,
    val vibrationOffDesc: String,
    val landscapeTitle: String,
    val landscapeOnDesc: String,
    val landscapeOffDesc: String,
    val auraFarmingTitle: String,
    val auraFarmingOnDesc: String,
    val auraFarmingOffDesc: String,
    val changeMusicTitle: String,
    val defaultMusicLabel: String,
    val deleteMusicCd: String,
    val musicPickerTitle: String,
    val builtInMusicSection: String,
    val savedMusicSection: String,
    val emptySavedMusicHint: String,
    val deleteAllMusic: String,
    val closeAction: String,
    val languageTitle: String,
    val languageVi: String,
    val languageEn: String,
    val fontTitle: String,
    val fontOriginal: String,
    val fontSans: String,
    val themeTitle: String,
    val themeDark: String,
    val themeLight: String,
    val backgroundColorTitle: String,
    val textColorTitle: String,
    val hexColorLabel: String,
    val cancelAction: String,
    val applyAction: String,
    val versionFormat: String,
    val authorCredit: String,
    val audioErrorToast: String,
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.VI -> AppStrings(
        stateIdle = "Sẵn sàng",
        stateRunning = "Đang chạy",
        stateStopped = "Đã dừng",
        actionStart = "Bắt đầu đếm giờ",
        actionStop = "Dừng đếm giờ",
        actionRestart = "Đếm lại từ đầu",
        actionReset = "Đưa về 0",
        actionOpenSettings = "Mở cài đặt",
        statusFormat = "Đồng hồ bấm giờ %1\$s. %2\$s",
        settingsTitle = "Cài đặt",
        settingsBackCd = "Quay lại đồng hồ",
        customizeTitle = "Tùy chỉnh",
        customizeDesc = "Giao diện, màu sắc, phông chữ và xoay ngang",
        customizeBackCd = "Quay lại cài đặt",
        twoFingerResetTitle = "Chạm hai ngón để về 0",
        twoFingerResetOnDesc = "Đang bật — chạm 1 ngón: chạy / dừng / đếm lại, 2 ngón: về 0",
        twoFingerResetOffDesc = "Đang tắt — chạm 1 ngón: chạy / dừng / về 0 / chạy tiếp",
        vibrationTitle = "Rung",
        vibrationOnDesc = "Đang bật",
        vibrationOffDesc = "Đang tắt",
        landscapeTitle = "Xoay ngang",
        landscapeOnDesc = "Đang bật",
        landscapeOffDesc = "Đang tắt",
        auraFarmingTitle = "Bá khí tràn trề",
        auraFarmingOnDesc = "Đang bật - phát nhạc khi tính giờ, giữ để chọn nhạc",
        auraFarmingOffDesc = "Đang tắt - bật để phát nhạc khi tính giờ, giữ để chọn nhạc",
        changeMusicTitle = "Thay nhạc",
        defaultMusicLabel = AudioTrackItem.BE_SU_BE_SU.displayName,
        deleteMusicCd = "Xóa nhạc đang chọn và đặt về mặc định",
        musicPickerTitle = "Chọn nhạc",
        builtInMusicSection = "Nhạc có sẵn",
        savedMusicSection = "Nhạc đã thêm",
        emptySavedMusicHint = "Chưa có nhạc nào đã thêm",
        deleteAllMusic = "Xóa hết",
        closeAction = "Đóng",
        languageTitle = "Language",
        languageVi = "Tiếng Việt",
        languageEn = "English",
        fontTitle = "Phông chữ",
        fontOriginal = "JetBrains Mono",
        fontSans = "Sans",
        themeTitle = "Giao diện",
        themeDark = "Đen",
        themeLight = "Trắng",
        backgroundColorTitle = "Chọn màu nền",
        textColorTitle = "Chọn màu chữ",
        hexColorLabel = "Mã màu Hex",
        cancelAction = "Hủy",
        applyAction = "Áp dụng",
        versionFormat = "Phiên bản %1\$s",
        authorCredit = "by Hoàng Quang Đạo",
        audioErrorToast = "Không thể đọc file nhạc này",
    )

    AppLanguage.EN -> AppStrings(
        stateIdle = "Ready",
        stateRunning = "Running",
        stateStopped = "Stopped",
        actionStart = "Start stopwatch",
        actionStop = "Stop stopwatch",
        actionRestart = "Restart from zero",
        actionReset = "Reset to 0",
        actionOpenSettings = "Open settings",
        statusFormat = "Stopwatch %1\$s. %2\$s",
        settingsTitle = "Settings",
        settingsBackCd = "Back to stopwatch",
        customizeTitle = "Customize",
        customizeDesc = "Theme, colors, font and landscape",
        customizeBackCd = "Back to settings",
        twoFingerResetTitle = "Two-finger tap to reset to 0",
        twoFingerResetOnDesc = "On — 1 finger: start / stop / restart, 2 fingers: reset to 0",
        twoFingerResetOffDesc = "Off — 1 finger: start / stop / reset to 0 / start",
        vibrationTitle = "Vibration",
        vibrationOnDesc = "On",
        vibrationOffDesc = "Off",
        landscapeTitle = "Landscape",
        landscapeOnDesc = "On",
        landscapeOffDesc = "Off",
        auraFarmingTitle = "Aura Farming",
        auraFarmingOnDesc = "On - play music while timing, hold to choose music",
        auraFarmingOffDesc = "Off - enable to play music while timing, hold to choose music",
        changeMusicTitle = "Change music",
        defaultMusicLabel = AudioTrackItem.BE_SU_BE_SU.displayName,
        deleteMusicCd = "Remove selected track and restore default",
        musicPickerTitle = "Choose music",
        builtInMusicSection = "Built-in music",
        savedMusicSection = "Saved music",
        emptySavedMusicHint = "No saved tracks yet",
        deleteAllMusic = "Delete all",
        closeAction = "Close",
        languageTitle = "Language",
        languageVi = "Tiếng Việt",
        languageEn = "English",
        fontTitle = "Font",
        fontOriginal = "JetBrains Mono",
        fontSans = "Sans",
        themeTitle = "Theme",
        themeDark = "Dark",
        themeLight = "Light",
        backgroundColorTitle = "Background color",
        textColorTitle = "Text color",
        hexColorLabel = "Hex code",
        cancelAction = "Cancel",
        applyAction = "Apply",
        versionFormat = "Version %1\$s",
        authorCredit = "by Hoàng Quang Đạo",
        audioErrorToast = "Could not load this audio file",
    )
}
