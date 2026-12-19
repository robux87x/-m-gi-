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
    val auraFarmingTitle: String,
    val auraFarmingOnDesc: String,
    val auraFarmingOffDesc: String,
    val changeMusicTitle: String,
    val defaultMusicLabel: String,
    val deleteMusicCd: String,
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
        customizeDesc = "Giao diện, màu sắc và phông chữ",
        customizeBackCd = "Quay lại cài đặt",
        twoFingerResetTitle = "Chạm hai ngón để về 0",
        twoFingerResetOnDesc = "Đang bật — chạm 1 ngón: chạy / dừng / đếm lại, 2 ngón: về 0",
        twoFingerResetOffDesc = "Đang tắt — chạm 1 ngón: chạy / dừng / về 0 / chạy tiếp",
        vibrationTitle = "Rung",
        vibrationOnDesc = "Đang bật",
        vibrationOffDesc = "Đang tắt",
        auraFarmingTitle = "Bá khí tràn trề",
        auraFarmingOnDesc = "Đang bật - bật để phát nhạc khi tính giờ",
        auraFarmingOffDesc = "Đang tắt - bật để phát nhạc khi tính giờ",
        changeMusicTitle = "Thay nhạc",
        defaultMusicLabel = "Nhạc mặc định",
        deleteMusicCd = "Xóa nhạc và đặt về mặc định",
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
        customizeDesc = "Theme, colors and font",
        customizeBackCd = "Back to settings",
        twoFingerResetTitle = "Two-finger tap to reset to 0",
        twoFingerResetOnDesc = "On — 1 finger: start / stop / restart, 2 fingers: reset to 0",
        twoFingerResetOffDesc = "Off — 1 finger: start / stop / reset to 0 / start",
        vibrationTitle = "Vibration",
        vibrationOnDesc = "On",
        vibrationOffDesc = "Off",
        auraFarmingTitle = "Aura Farming",
        auraFarmingOnDesc = "On - enable to play music while timing",
        auraFarmingOffDesc = "Off - enable to play music while timing",
        changeMusicTitle = "Change music",
        defaultMusicLabel = "Default music",
        deleteMusicCd = "Remove custom music and restore default",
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
