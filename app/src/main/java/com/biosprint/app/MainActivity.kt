package com.biosprint.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
            CompositionLocalProvider(LocalAppStrings provides strings) {
                BioSprintTheme(darkTheme = darkTheme) {
                    BioSprintNavHost(viewModel = viewModel)
                }
            }
        }
    }
}
