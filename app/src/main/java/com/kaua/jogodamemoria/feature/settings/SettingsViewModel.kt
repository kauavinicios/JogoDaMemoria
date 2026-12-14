package com.kaua.jogodamemoria.feature.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kaua.jogodamemoria.MemoryGameApplication
import com.kaua.jogodamemoria.data.local.preferences.ThemeMode
import com.kaua.jogodamemoria.data.local.preferences.UserPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val showClearHistoryConfirmation: Boolean = false,
    val historyClearedFeedback: Boolean = false,
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val appContainer = (application as? MemoryGameApplication)?.appContainer
    private val settingsRepository = appContainer?.settingsRepository
    private val gameRepository = appContainer?.gameRepository

    private val showClearConfirmation = MutableStateFlow(false)
    private val historyClearedFeedback = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository?.userPreferences ?: flowOf(UserPreferences()),
        showClearConfirmation,
        historyClearedFeedback,
    ) { prefs, confirmDialog, cleared ->
        SettingsUiState(
            preferences = prefs,
            showClearHistoryConfirmation = confirmDialog,
            historyClearedFeedback = cleared,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState(),
    )

    fun setThemeMode(mode: ThemeMode) {
        launchSafely {
            settingsRepository?.setThemeMode(mode)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        launchSafely {
            settingsRepository?.setSoundEnabled(enabled)
        }
    }

    fun setHapticEnabled(enabled: Boolean) {
        launchSafely {
            settingsRepository?.setHapticEnabled(enabled)
        }
    }

    fun requestClearHistory() {
        showClearConfirmation.value = true
    }

    fun dismissClearHistory() {
        showClearConfirmation.value = false
    }

    fun confirmClearHistory() {
        showClearConfirmation.value = false
        launchSafely {
            gameRepository?.clearHistory()
            settingsRepository?.clearStreakStats()
            historyClearedFeedback.value = true
        }
    }

    fun consumeHistoryClearedFeedback() {
        historyClearedFeedback.value = false
    }

    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Evita falha fatal em erros transitórios de disco/banco ao alterar preferências.
            }
        }
    }
}
