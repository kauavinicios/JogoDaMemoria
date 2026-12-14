package com.kaua.jogodamemoria.feature.statistics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kaua.jogodamemoria.MemoryGameApplication
import com.kaua.jogodamemoria.domain.statistics.GameStatistics
import com.kaua.jogodamemoria.domain.statistics.StatisticsCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val gameRepository = (application as? MemoryGameApplication)?.appContainer?.gameRepository

    val statistics: StateFlow<GameStatistics> = (gameRepository?.observeAllResults() ?: flowOf(emptyList()))
        .map { results -> StatisticsCalculator.calculate(results) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = GameStatistics()
        )
}
