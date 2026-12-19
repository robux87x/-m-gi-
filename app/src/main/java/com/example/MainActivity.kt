package com.example

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stopwatch.AppFont
import com.example.stopwatch.AppLanguage
import com.example.stopwatch.AppTheme
import com.example.stopwatch.StopwatchRoute
import com.example.stopwatch.StopwatchViewModel
import com.example.ui.theme.DemGioTheme

class MainActivity : ComponentActivity() {
    private val prefs by lazy {
        applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val viewModel: StopwatchViewModel by viewModels {
        StopwatchViewModel.Factory(
            initialTwoFingerResetEnabled = prefs.getBoolean(KEY_TWO_FINGER_RESET_ENABLED, true),
            initialAuraFarmingEnabled = prefs.getBoolean(KEY_AURA_FARMING_ENABLED, false),
            initialCustomAudioName = prefs.getString(KEY_CUSTOM_AUDIO_NAME, null),
            initialLanguage = AppLanguage.fromKey(prefs.getString(KEY_LANGUAGE, null)),
            initialFont = AppFont.fromKey(prefs.getString(KEY_FONT, null)),
            initialTheme = AppTheme.fromKey(prefs.getString(KEY_THEME, null)),
            onPersistTwoFingerReset = { enabled ->
                prefs.edit().putBoolean(KEY_TWO_FINGER_RESET_ENABLED, enabled).apply()
            },
            onPersistAuraFarming = { enabled ->
                prefs.edit().putBoolean(KEY_AURA_FARMING_ENABLED, enabled).apply()
            },
            onPersistCustomAudioName = { name ->
                prefs.edit().apply {
                    if (name == null) remove(KEY_CUSTOM_AUDIO_NAME) else putString(KEY_CUSTOM_AUDIO_NAME, name)
                }.apply()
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
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val initialTheme = AppTheme.fromKey(prefs.getString(KEY_THEME, null))
        applySystemBars(initialTheme)
        super.onCreate(savedInstanceState)
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.theme) {
                applySystemBars(uiState.theme)
            }

            DemGioTheme(
                appTheme = uiState.theme,
                appFont = uiState.font,
            ) {
                StopwatchRoute(
                    uiState = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }

    private fun applySystemBars(theme: AppTheme) {
        val style = when (theme) {
            AppTheme.DARK -> SystemBarStyle.dark(Color.TRANSPARENT)
            AppTheme.LIGHT -> SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(
            statusBarStyle = style,
            navigationBarStyle = style,
        )
    }

    companion object {
        private const val PREFS_NAME = "stopwatch_prefs"
        private const val KEY_TWO_FINGER_RESET_ENABLED = "two_finger_reset_enabled"
        private const val KEY_AURA_FARMING_ENABLED = "aura_farming_enabled"
        private const val KEY_CUSTOM_AUDIO_NAME = "custom_audio_name"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_FONT = "app_font"
        private const val KEY_THEME = "app_theme"
    }
}
