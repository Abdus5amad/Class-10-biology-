package com.biosprint.app

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.viewmodel.compose.viewModel
import com.biosprint.app.ui.navigation.BioSprintNavHost
import com.biosprint.app.ui.theme.BioSprintTheme
import com.biosprint.app.ui.theme.EnglishStrings
import com.biosprint.app.ui.theme.HindiStrings
import com.biosprint.app.ui.theme.LocalAppStrings
import com.biosprint.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configurePreferredRefreshRate()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()
            val darkTheme = when (settings.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }
            val strings = if (settings.language.startsWith("Hindi", ignoreCase = true) || settings.language.contains("हिंदी")) {
                HindiStrings
            } else {
                EnglishStrings
            }
            val scaleMultiplier = when (settings.readingTextSize) {
                0 -> 0.88f // Small
                2 -> 1.15f // Large
                3 -> 1.30f // Extra Large
                else -> 1.0f // Medium (Default)
            }
            val baseDensity = LocalDensity.current
            val scaledDensity = Density(
                density = baseDensity.density,
                fontScale = baseDensity.fontScale * scaleMultiplier
            )
            CompositionLocalProvider(
                LocalAppStrings provides strings,
                LocalDensity provides scaledDensity
            ) {
                BioSprintTheme(darkTheme = darkTheme) {
                    BioSprintNavHost(viewModel = viewModel)
                }
            }
        }
    }

    /**
     * Requests the highest refresh rate supported by the current display (60 / 90 / 120 Hz)
     * without forcing unsupported modes.
     */
    private fun configurePreferredRefreshRate() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        try {
            val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return

            val currentMode = activeDisplay.mode
            val bestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: return

            if (bestMode.refreshRate > currentMode.refreshRate) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = bestMode.modeId
                window.attributes = attrs
                Log.d("SciSprintPerf", "Requested display mode ${bestMode.modeId} (${bestMode.refreshRate} Hz)")
            }
        } catch (e: Exception) {
            Log.w("SciSprintPerf", "Display refresh-rate query failed: ${e.javaClass.simpleName}")
        }
    }
}
