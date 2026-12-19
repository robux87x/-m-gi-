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
    val twoFingerResetTitle: String,
    val twoFingerResetOnDesc: String,
    val twoFingerResetOffDesc: String,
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
        twoFingerResetTitle = "Chạm hai ngón để về 0",
        twoFingerResetOnDesc = "Đang bật — chạm hai ngón tay để đặt lại",
        twoFingerResetOffDesc = "Đang tắt",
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
        twoFingerResetTitle = "Two-finger tap to reset to 0",
        twoFingerResetOnDesc = "On — tap with two fingers to reset",
        twoFingerResetOffDesc = "Off",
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
        versionFormat = "Version %1\$s",
        authorCredit = "by Hoàng Quang Đạo",
        audioErrorToast = "Could not load this audio file",
    )
}
