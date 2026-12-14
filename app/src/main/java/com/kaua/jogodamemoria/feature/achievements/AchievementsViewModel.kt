package com.kaua.jogodamemoria.feature.achievements

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kaua.jogodamemoria.MemoryGameApplication
import com.kaua.jogodamemoria.data.local.preferences.UserPreferences
import com.kaua.jogodamemoria.domain.achievements.AchievementManager
import com.kaua.jogodamemoria.domain.achievements.AchievementProgress
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class AchievementsUiState(
    val items: List<AchievementProgress> = emptyList(),
    val unlockedCount: Int = 0,
    val totalCount: Int = AchievementManager.catalog.size
)

class AchievementsViewModel(application: Application) : AndroidViewModel(application) {

    private val appContainer = (application as? MemoryGameApplication)?.appContainer
    private val gameRepository = appContainer?.gameRepository
    private val settingsRepository = appContainer?.settingsRepository
    private val achievementRepository = appContainer?.achievementRepository

    val uiState: StateFlow<AchievementsUiState> = combine(
        gameRepository?.observeAllResults() ?: flowOf(emptyList()),
        settingsRepository?.userPreferences ?: flowOf(UserPreferences()),
        achievementRepository?.observeUnlockedMap() ?: flowOf(emptyMap())
    ) { results, prefs, unlockedMap ->
        val evaluation = AchievementManager.evaluate(
            results = results,
            bestWinStreak = prefs.bestWinStreak,
            currentWinStreak = prefs.currentWinStreak,
            previouslyUnlocked = unlockedMap
        )
        AchievementsUiState(
            items = evaluation.items,
            unlockedCount = evaluation.items.count { it.isUnlocked },
            totalCount = evaluation.items.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AchievementsUiState()
    )
}
