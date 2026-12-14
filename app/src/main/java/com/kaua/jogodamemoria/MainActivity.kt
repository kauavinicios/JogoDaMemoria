package com.kaua.jogodamemoria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaua.jogodamemoria.core.navigation.MemoryGameNavHost
import com.kaua.jogodamemoria.core.theme.JogoDaMemoriaTheme
import com.kaua.jogodamemoria.data.local.preferences.ThemeMode
import com.kaua.jogodamemoria.data.local.preferences.UserPreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settingsRepository = (application as MemoryGameApplication).appContainer.settingsRepository

        setContent {
            val userPreferences by settingsRepository.userPreferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            val darkTheme = when (userPreferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            JogoDaMemoriaTheme(darkTheme = darkTheme) {
                MemoryGameNavHost()
            }
        }
    }
}