package com.kaua.jogodamemoria.data.repository

import com.kaua.jogodamemoria.data.local.preferences.SettingsPreferencesDataSource
import com.kaua.jogodamemoria.data.local.preferences.ThemeMode
import com.kaua.jogodamemoria.data.local.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val userPreferences: Flow<UserPreferences>
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setLastSelectedDeckId(deckId: String)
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

    override suspend fun setLastSelectedDeckId(deckId: String) {
        dataSource.setLastSelectedDeckId(deckId)
    }
}
