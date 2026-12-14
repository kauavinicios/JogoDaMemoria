package com.kaua.jogodamemoria.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "memory_game_settings"
)

class SettingsPreferencesDataSource(
    private val context: Context
) {
    val userPreferences: Flow<UserPreferences> = context.settingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                themeMode = ThemeMode.fromId(prefs[KEY_THEME_MODE]),
                soundEnabled = prefs[KEY_SOUND_ENABLED] ?: true,
                hapticEnabled = prefs[KEY_HAPTIC_ENABLED] ?: true,
                lastSelectedDeckId = prefs[KEY_LAST_DECK_ID] ?: "animals",
                currentWinStreak = prefs[KEY_CURRENT_WIN_STREAK] ?: 0,
                bestWinStreak = prefs[KEY_BEST_WIN_STREAK] ?: 0
            )
        }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = themeMode.id
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_HAPTIC_ENABLED] = enabled
        }
    }

    suspend fun setLastSelectedDeckId(deckId: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_LAST_DECK_ID] = deckId
        }
    }

    suspend fun recordWinStreak(): Pair<Int, Int> {
        var updatedCurrent = 0
        var updatedBest = 0
        context.settingsDataStore.edit { prefs ->
            val current = (prefs[KEY_CURRENT_WIN_STREAK] ?: 0) + 1
            val best = maxOf(prefs[KEY_BEST_WIN_STREAK] ?: 0, current)
            prefs[KEY_CURRENT_WIN_STREAK] = current
            prefs[KEY_BEST_WIN_STREAK] = best
            updatedCurrent = current
            updatedBest = best
        }
        return updatedCurrent to updatedBest
    }

    suspend fun resetCurrentWinStreak() {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_CURRENT_WIN_STREAK] = 0
        }
    }

    suspend fun clearStreakStats() {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_CURRENT_WIN_STREAK] = 0
            prefs[KEY_BEST_WIN_STREAK] = 0
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEY_HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val KEY_LAST_DECK_ID = stringPreferencesKey("last_selected_deck_id")
        val KEY_CURRENT_WIN_STREAK = intPreferencesKey("current_win_streak")
        val KEY_BEST_WIN_STREAK = intPreferencesKey("best_win_streak")
    }
}
