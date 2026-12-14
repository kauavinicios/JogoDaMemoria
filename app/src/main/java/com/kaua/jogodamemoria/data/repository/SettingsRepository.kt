package com.kaua.jogodamemoria.data.repository

import com.kaua.jogodamemoria.data.local.preferences.SettingsPreferencesDataSource
import com.kaua.jogodamemoria.data.local.preferences.ThemeMode
import com.kaua.jogodamemoria.data.local.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val userPreferences: Flow<UserPreferences>
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setHapticEnabled(enabled: Boolean)
    suspend fun setLastSelectedDeckId(deckId: String)
    suspend fun recordWinStreak(): Pair<Int, Int>
    suspend fun resetCurrentWinStreak()
    suspend fun clearStreakStats()
}

class DataStoreSettingsRepository(
    private val dataSource: SettingsPreferencesDataSource
) : SettingsRepository {

    override val userPreferences: Flow<UserPreferences> = dataSource.userPreferences

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataSource.setThemeMode(themeMode)
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        dataSource.setSoundEnabled(enabled)
    }

    override suspend fun setHapticEnabled(enabled: Boolean) {
        dataSource.setHapticEnabled(enabled)
    }

    override suspend fun setLastSelectedDeckId(deckId: String) {
        dataSource.setLastSelectedDeckId(deckId)
    }

    override suspend fun recordWinStreak(): Pair<Int, Int> =
        dataSource.recordWinStreak()

    override suspend fun resetCurrentWinStreak() {
        dataSource.resetCurrentWinStreak()
    }

    override suspend fun clearStreakStats() {
        dataSource.clearStreakStats()
    }
}
