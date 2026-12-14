package com.kaua.jogodamemoria.feature.statistics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kaua.jogodamemoria.MemoryGameApplication
import com.kaua.jogodamemoria.data.local.preferences.UserPreferences
import com.kaua.jogodamemoria.domain.statistics.GameStatistics
import com.kaua.jogodamemoria.domain.statistics.StatisticsCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val appContainer = (application as? MemoryGameApplication)?.appContainer
    private val gameRepository = appContainer?.gameRepository
    private val settingsRepository = appContainer?.settingsRepository

    val statistics: StateFlow<GameStatistics> = combine(
        gameRepository?.observeAllResults() ?: flowOf(emptyList()),
        settingsRepository?.userPreferences ?: flowOf(UserPreferences())
    ) { results, prefs ->
        StatisticsCalculator.calculate(
            results = results,
            currentWinStreak = prefs.currentWinStreak,
            bestWinStreak = prefs.bestWinStreak
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = GameStatistics()
    )
}
