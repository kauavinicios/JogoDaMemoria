package com.kaua.jogodamemoria.core.di

import android.content.Context
import com.kaua.jogodamemoria.core.util.DefaultDispatcherProvider
import com.kaua.jogodamemoria.core.util.DispatcherProvider
import com.kaua.jogodamemoria.data.local.database.AppDatabase
import com.kaua.jogodamemoria.data.local.preferences.SettingsPreferencesDataSource
import com.kaua.jogodamemoria.data.local.preferences.SharedPreferencesTimerSnapshotStore
import com.kaua.jogodamemoria.data.repository.AchievementRepository
import com.kaua.jogodamemoria.data.repository.DataStoreSettingsRepository
import com.kaua.jogodamemoria.data.repository.DeckRepository
import com.kaua.jogodamemoria.data.repository.GameRepository
import com.kaua.jogodamemoria.data.repository.LocalDeckRepository
import com.kaua.jogodamemoria.data.repository.RoomAchievementRepository
import com.kaua.jogodamemoria.data.repository.RoomGameRepository
import com.kaua.jogodamemoria.data.repository.SettingsRepository
import com.kaua.jogodamemoria.domain.game.AndroidTimeProvider
import com.kaua.jogodamemoria.domain.game.TimeProvider
import com.kaua.jogodamemoria.domain.game.TimerSnapshotStore

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val dispatchers: DispatcherProvider = DefaultDispatcherProvider

    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    private val settingsDataSource: SettingsPreferencesDataSource by lazy {
        SettingsPreferencesDataSource(appContext)
    }

    val timerSnapshotStore: TimerSnapshotStore by lazy {
        SharedPreferencesTimerSnapshotStore(
            context = appContext,
            ioDispatcher = dispatchers.io,
        )
    }

    val timeProvider: TimeProvider by lazy {
        AndroidTimeProvider(appContext)
    }

    val deckRepository: DeckRepository by lazy {
        LocalDeckRepository()
    }

    val gameRepository: GameRepository by lazy {
        RoomGameRepository(database.gameResultDao())
    }

    val achievementRepository: AchievementRepository by lazy {
        RoomAchievementRepository(database.unlockedAchievementDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(settingsDataSource)
    }
}
