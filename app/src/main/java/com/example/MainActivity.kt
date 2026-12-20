package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.luminance
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stopwatch.AppFont
import com.example.stopwatch.AppLanguage
import com.example.stopwatch.AppTheme
import com.example.stopwatch.AudioTrackItem
import com.example.stopwatch.CustomAudioStorage
import com.example.stopwatch.StopwatchRoute
import com.example.stopwatch.StopwatchUiState
import com.example.stopwatch.StopwatchViewModel
import com.example.ui.theme.DemGioTheme

class MainActivity : ComponentActivity() {
    private val prefs by lazy {
        applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val viewModel: StopwatchViewModel by viewModels {
        val loadedTracks = CustomAudioStorage.deserializeTracks(
            context = applicationContext,
            json = prefs.getString(KEY_CUSTOM_TRACKS_JSON, null),
        ).toMutableList()
        var initialSelectedTrackId = prefs.getString(KEY_SELECTED_TRACK_ID, null)
            ?: AudioTrackItem.TRACK_ID_BE_SU_BE_SU

        // Migrate any legacy single-file custom track once so existing users keep their track
        val legacyName = prefs.getString(KEY_CUSTOM_AUDIO_NAME, null)
        val migrated = CustomAudioStorage.migrateLegacyTrackIfNeeded(
            context = applicationContext,
            legacyName = legacyName,
        )
        if (migrated != null) {
            loadedTracks.add(migrated)
            initialSelectedTrackId = migrated.id
            prefs.edit()
                .putString(KEY_CUSTOM_TRACKS_JSON, CustomAudioStorage.serializeTracks(loadedTracks))
                .putString(KEY_SELECTED_TRACK_ID, initialSelectedTrackId)
                .remove(KEY_CUSTOM_AUDIO_NAME)
                .apply()
        } else if (legacyName != null) {
            prefs.edit().remove(KEY_CUSTOM_AUDIO_NAME).apply()
        }

        StopwatchViewModel.Factory(
            initialTwoFingerResetEnabled = prefs.getBoolean(KEY_TWO_FINGER_RESET_ENABLED, false),
            initialVibrationEnabled = prefs.getBoolean(KEY_VIBRATION_ENABLED, true),
            initialLandscapeMode = prefs.getBoolean(KEY_LANDSCAPE_MODE, false),
            initialAuraFarmingEnabled = prefs.getBoolean(KEY_AURA_FARMING_ENABLED, false),
            initialSelectedTrackId = initialSelectedTrackId,
            initialCustomTracks = loadedTracks,
            initialLanguage = AppLanguage.fromKey(prefs.getString(KEY_LANGUAGE, null)),
            initialFont = AppFont.fromKey(prefs.getString(KEY_FONT, null)),
            initialTheme = AppTheme.fromKey(prefs.getString(KEY_THEME, null)),
            initialBackgroundColorArgb = prefs.getInt(KEY_BG_COLOR, StopwatchUiState.DEFAULT_BG_COLOR),
            initialTextColorArgb = prefs.getInt(KEY_TEXT_COLOR, StopwatchUiState.DEFAULT_TEXT_COLOR),
            onPersistTwoFingerReset = { enabled ->
                prefs.edit().putBoolean(KEY_TWO_FINGER_RESET_ENABLED, enabled).apply()
            },
            onPersistVibration = { enabled ->
                prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, enabled).apply()
            },
            onPersistLandscapeMode = { enabled ->
                prefs.edit().putBoolean(KEY_LANDSCAPE_MODE, enabled).apply()
            },
            onPersistAuraFarming = { enabled ->
                prefs.edit().putBoolean(KEY_AURA_FARMING_ENABLED, enabled).apply()
            },
            onPersistSelectedTrackId = { trackId ->
                prefs.edit().putString(KEY_SELECTED_TRACK_ID, trackId).apply()
            },
            onPersistCustomTracks = { tracks ->
                prefs.edit().putString(
                    KEY_CUSTOM_TRACKS_JSON,
                    CustomAudioStorage.serializeTracks(tracks),
                ).apply()
            },
            onPersistLanguage = { language ->
                prefs.edit().putString(KEY_LANGUAGE, language.key).apply()
            },
            onPersistFont = { font ->
                prefs.edit().putString(KEY_FONT, font.key).apply()
            },
            onPersistTheme = { theme ->
                prefs.edit().putString(KEY_THEME, theme.key).apply()
            },
            onPersistBackgroundColor = { argb ->
                prefs.edit().putInt(KEY_BG_COLOR, argb).apply()
            },
            onPersistTextColor = { argb ->
                prefs.edit().putInt(KEY_TEXT_COLOR, argb).apply()
            },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val initialBg = prefs.getInt(KEY_BG_COLOR, StopwatchUiState.DEFAULT_BG_COLOR)
        applySystemBars(initialBg)
        applyOrientation(prefs.getBoolean(KEY_LANDSCAPE_MODE, false))
        super.onCreate(savedInstanceState)
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.backgroundColorArgb) {
                applySystemBars(uiState.backgroundColorArgb)
            }

            LaunchedEffect(uiState.isLandscapeMode) {
                applyOrientation(uiState.isLandscapeMode)
            }

            DemGioTheme(
                backgroundColor = androidx.compose.ui.graphics.Color(uiState.backgroundColorArgb),
                textColor = androidx.compose.ui.graphics.Color(uiState.textColorArgb),
                appFont = uiState.font,
            ) {
                StopwatchRoute(
                    uiState = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }

    private fun applyOrientation(isLandscape: Boolean) {
        val target = if (isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        if (requestedOrientation != target) {
            requestedOrientation = target
        }
    }

    private fun applySystemBars(backgroundColorArgb: Int) {
        val isLight = androidx.compose.ui.graphics.Color(backgroundColorArgb).luminance() >= 0.5f
        val style = if (isLight) {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        } else {
            SystemBarStyle.dark(Color.TRANSPARENT)
        }
        enableEdgeToEdge(
            statusBarStyle = style,
            navigationBarStyle = style,
        )
    }

    companion object {
        private const val PREFS_NAME = "stopwatch_prefs"
        private const val KEY_TWO_FINGER_RESET_ENABLED = "two_finger_reset_enabled"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_LANDSCAPE_MODE = "landscape_mode"
        private const val KEY_AURA_FARMING_ENABLED = "aura_farming_enabled"
        private const val KEY_CUSTOM_AUDIO_NAME = "custom_audio_name"
        private const val KEY_SELECTED_TRACK_ID = "selected_track_id"
        private const val KEY_CUSTOM_TRACKS_JSON = "custom_tracks_json"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_FONT = "app_font"
        private const val KEY_THEME = "app_theme"
        private const val KEY_BG_COLOR = "bg_color_argb"
        private const val KEY_TEXT_COLOR = "text_color_argb"
    }
}
