package com.kaua.jogodamemoria.feature.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kaua.jogodamemoria.MemoryGameApplication
import com.kaua.jogodamemoria.domain.model.CardDeck
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class HistoryUiState(
    val results: List<GameResult> = emptyList(),
    val selectedDifficulty: GameDifficulty? = null,
    val selectedDeckId: String? = null,
    val availableDecks: List<CardDeck> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val appContainer = (application as? MemoryGameApplication)?.appContainer
    private val gameRepository = appContainer?.gameRepository
    private val availableDecks = appContainer?.deckRepository?.getAllDecks().orEmpty()

    private val selectedDifficulty = MutableStateFlow<GameDifficulty?>(null)
    private val selectedDeckId = MutableStateFlow<String?>(null)

    private val filteredResultsFlow = combine(
        selectedDifficulty,
        selectedDeckId
    ) { difficulty, deckId ->
        difficulty to deckId
    }.flatMapLatest { (difficulty, deckId) ->
        gameRepository?.observeFilteredResults(difficulty = difficulty, deckId = deckId)
            ?: flowOf(emptyList())
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        filteredResultsFlow,
        selectedDifficulty,
        selectedDeckId
    ) { results, difficulty, deckId ->
        HistoryUiState(
            results = results,
            selectedDifficulty = difficulty,
            selectedDeckId = deckId,
            availableDecks = availableDecks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HistoryUiState(availableDecks = availableDecks)
    )

    fun selectDifficulty(difficulty: GameDifficulty?) {
        selectedDifficulty.value = difficulty
    }

    fun selectDeck(deckId: String?) {
        selectedDeckId.value = deckId
    }

    suspend fun loadGameDetails(resultId: Long): GameResult? =
        gameRepository?.getResultById(resultId)
}
