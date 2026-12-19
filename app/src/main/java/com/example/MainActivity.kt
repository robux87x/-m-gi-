package com.example

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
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
            onPersistTwoFingerReset = { enabled ->
                prefs.edit().putBoolean(KEY_TWO_FINGER_RESET_ENABLED, enabled).apply()
            },
            onPersistAuraFarming = { enabled ->
                prefs.edit().putBoolean(KEY_AURA_FARMING_ENABLED, enabled).apply()
            },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            DemGioTheme {
                StopwatchRoute(viewModel = viewModel)
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "stopwatch_prefs"
        private const val KEY_TWO_FINGER_RESET_ENABLED = "two_finger_reset_enabled"
        private const val KEY_AURA_FARMING_ENABLED = "aura_farming_enabled"
    }
}
