package com.kaua.jogodamemoria.core.di

import android.content.Context
import com.kaua.jogodamemoria.data.local.database.AppDatabase
import com.kaua.jogodamemoria.data.local.preferences.SettingsPreferencesDataSource
import com.kaua.jogodamemoria.data.repository.DataStoreSettingsRepository
import com.kaua.jogodamemoria.data.repository.DeckRepository
import com.kaua.jogodamemoria.data.repository.GameRepository
import com.kaua.jogodamemoria.data.repository.LocalDeckRepository
import com.kaua.jogodamemoria.data.repository.RoomGameRepository
import com.kaua.jogodamemoria.data.repository.SettingsRepository

class AppContainer(context: Context) {

    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(context)
    }

    private val settingsDataSource: SettingsPreferencesDataSource by lazy {
        SettingsPreferencesDataSource(context)
    }

    val deckRepository: DeckRepository by lazy {
        LocalDeckRepository()
    }

    val gameRepository: GameRepository by lazy {
        RoomGameRepository(database.gameResultDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(settingsDataSource)
    }
}
