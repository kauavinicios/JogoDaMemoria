package com.kaua.jogodamemoria.feature.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.kaua.jogodamemoria.MemoryGameApplication
import com.kaua.jogodamemoria.core.navigation.AppRoute
import com.kaua.jogodamemoria.core.util.SoundEffectsPlayer
import com.kaua.jogodamemoria.data.local.preferences.SharedPreferencesTimerSnapshotStore
import com.kaua.jogodamemoria.data.repository.AchievementRepository
import com.kaua.jogodamemoria.data.repository.DeckRepository
import com.kaua.jogodamemoria.data.repository.GameRepository
import com.kaua.jogodamemoria.data.repository.LocalDeckRepository
import com.kaua.jogodamemoria.domain.achievements.AchievementManager
import com.kaua.jogodamemoria.domain.game.AndroidTimeProvider
import com.kaua.jogodamemoria.domain.game.FlipOutcome
import com.kaua.jogodamemoria.domain.game.GameBoardState
import com.kaua.jogodamemoria.domain.game.GameEngine
import com.kaua.jogodamemoria.domain.game.GameTimer
import com.kaua.jogodamemoria.domain.model.CardDeck
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class GameUiState(
    val board: GameBoardState,
    val elapsedSeconds: Long = 0L,
    val isPaused: Boolean = false,
    val showRestartConfirmation: Boolean = false,
    val showAbandonConfirmation: Boolean = false,
    val isPersistenceComplete: Boolean = false,
    val newlyUnlockedAchievementIds: List<String> = emptyList(),
    val hasNavigatedToResult: Boolean = false
)

class GameViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val appContainer = (application as? MemoryGameApplication)?.appContainer
    private val deckRepository: DeckRepository = appContainer?.deckRepository ?: LocalDeckRepository()
    private val gameRepository: GameRepository? = appContainer?.gameRepository
    private val achievementRepository: AchievementRepository? = appContainer?.achievementRepository
    private val settingsRepository = appContainer?.settingsRepository
    private val soundEffectsPlayer = SoundEffectsPlayer()
    private val gameEngine = GameEngine()
    private val gameTimer = GameTimer(
        timeProvider = AndroidTimeProvider(application),
        snapshotStore = SharedPreferencesTimerSnapshotStore(application)
    )

    private val difficulty: GameDifficulty = GameDifficulty.fromId(
        savedStateHandle.get<String>(AppRoute.Game.ARG_DIFFICULTY_ID).orEmpty()
    )
    private val requestedPairs: Int = GameDifficulty.sanitizePairs(
        difficulty = difficulty,
        requestedPairs = savedStateHandle.get<Int>(AppRoute.Game.ARG_TOTAL_PAIRS)
    )
    private val deck: CardDeck = deckRepository.getDeckById(
        savedStateHandle.get<String>(AppRoute.Game.ARG_DECK_ID).orEmpty()
    ) ?: deckRepository.getDefaultDeck()

    private var currentSessionId: String = UUID.randomUUID().toString()
    private var mismatchResetJob: Job? = null
    private var tickerJob: Job? = null
    private var isInForeground: Boolean = true
    private var hasSavedResult: Boolean = false

    private val _uiState = MutableStateFlow(
        GameUiState(
            board = gameEngine.createNewGame(
                deck = deck,
                difficulty = difficulty,
                customPairs = requestedPairs
            )
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        gameTimer.start(currentSessionId)
        startTicker()
        settingsRepository?.let { repo ->
            viewModelScope.launch {
                repo.userPreferences.collect { prefs ->
                    soundEffectsPlayer.isEnabled = prefs.soundEnabled
                }
            }
        }
    }

    fun onForegroundChanged(inForeground: Boolean) {
        isInForeground = inForeground
        if (inForeground) {
            if (!_uiState.value.board.isCompleted) {
                gameTimer.reconcile(currentSessionId)
                _uiState.update {
                    it.copy(
                        elapsedSeconds = gameTimer.currentElapsedSeconds(),
                        isPaused = gameTimer.isPaused
                    )
                }
                startTicker()
            }
        } else {
            tickerJob?.cancel()
            tickerJob = null
        }
    }

    fun onCardClicked(uniqueCardId: Int) {
        val current = _uiState.value
        if (current.isPaused || current.board.isCompleted) return

        when (val outcome = gameEngine.flipCard(current.board, uniqueCardId)) {
            FlipOutcome.Ignored -> Unit

            is FlipOutcome.FirstCardRevealed -> {
                soundEffectsPlayer.playFlip()
                _uiState.update { it.copy(board = outcome.state) }
            }

            is FlipOutcome.MatchFound -> {
                if (outcome.isGameCompleted) {
                    soundEffectsPlayer.playVictory()
                    mismatchResetJob?.cancel()
                    tickerJob?.cancel()
                    val finalSeconds = gameTimer.stop() / 1000L
                    _uiState.update {
                        it.copy(
                            board = outcome.state,
                            elapsedSeconds = finalSeconds
                        )
                    }
                    persistCompletedGame(outcome.state, finalSeconds)
                } else {
                    soundEffectsPlayer.playMatch()
                    _uiState.update { it.copy(board = outcome.state) }
                }
            }

            is FlipOutcome.Mismatch -> {
                soundEffectsPlayer.playMismatch()
                _uiState.update { it.copy(board = outcome.state) }
                mismatchResetJob?.cancel()
                mismatchResetJob = viewModelScope.launch {
                    delay(MISMATCH_PREVIEW_DELAY_MS)
                    _uiState.update { state ->
                        state.copy(board = gameEngine.hideMismatchedCards(state.board))
                    }
                }
            }
        }
    }

    fun pauseGame() {
        val current = _uiState.value
        if (current.isPaused || current.board.isCompleted) return
        gameTimer.pause()
        tickerJob?.cancel()
        _uiState.update {
            it.copy(
                isPaused = true,
                elapsedSeconds = gameTimer.currentElapsedSeconds()
            )
        }
    }

    fun resumeGame() {
        val current = _uiState.value
        if (!current.isPaused || current.board.isCompleted) return
        gameTimer.resume()
        _uiState.update { it.copy(isPaused = false) }
        startTicker()
    }

    fun requestRestart() {
        _uiState.update { it.copy(showRestartConfirmation = true) }
    }

    fun dismissRestart() {
        _uiState.update { it.copy(showRestartConfirmation = false) }
    }

    fun confirmRestart() {
        val current = _uiState.value
        if (!current.board.isCompleted && current.board.moves > 0) {
            viewModelScope.launch {
                settingsRepository?.resetCurrentWinStreak()
            }
        }
        mismatchResetJob?.cancel()
        hasSavedResult = false
        currentSessionId = UUID.randomUUID().toString()
        val freshBoard = gameEngine.createNewGame(
            deck = deck,
            difficulty = difficulty,
            customPairs = requestedPairs
        )
        gameTimer.start(currentSessionId)
        _uiState.value = GameUiState(
            board = freshBoard,
            elapsedSeconds = 0L,
            isPaused = false
        )
        startTicker()
    }

    fun requestAbandon() {
        _uiState.update { it.copy(showAbandonConfirmation = true) }
    }

    fun dismissAbandon() {
        _uiState.update { it.copy(showAbandonConfirmation = false) }
    }

    fun confirmAbandon() {
        val current = _uiState.value
        if (!current.board.isCompleted && current.board.moves > 0) {
            viewModelScope.launch {
                settingsRepository?.resetCurrentWinStreak()
            }
        }
        mismatchResetJob?.cancel()
        tickerJob?.cancel()
        gameTimer.reset()
        _uiState.update { it.copy(showAbandonConfirmation = false) }
    }

    fun markResultNavigated() {
        _uiState.update { it.copy(hasNavigatedToResult = true) }
    }

    override fun onCleared() {
        tickerJob?.cancel()
        mismatchResetJob?.cancel()
        soundEffectsPlayer.release()
    }

    private fun persistCompletedGame(board: GameBoardState, elapsedSeconds: Long) {
        if (hasSavedResult) return
        val repository = gameRepository
        if (repository == null) {
            _uiState.update { it.copy(isPersistenceComplete = true) }
            return
        }
        hasSavedResult = true
        val completedAt = System.currentTimeMillis()
        val result = GameResult(
            difficulty = board.difficulty,
            deckId = board.deckId,
            deckName = board.deckName,
            moves = board.moves,
            elapsedTimeSeconds = elapsedSeconds,
            totalPairs = board.totalPairs,
            matchedPairs = board.matchedPairs,
            accuracy = board.accuracy,
            completedAt = completedAt
        )
        viewModelScope.launch {
            repository.saveResult(result)
            val (currentStreak, bestStreak) = settingsRepository?.recordWinStreak() ?: (1 to 1)
            val allResults = repository.observeAllResults().first()
            val unlockedMap = achievementRepository?.getUnlockedMap().orEmpty()
            val evaluation = AchievementManager.evaluate(
                results = allResults,
                bestWinStreak = bestStreak,
                currentWinStreak = currentStreak,
                previouslyUnlocked = unlockedMap,
                nowMillis = completedAt
            )
            achievementRepository?.saveNewlyUnlocked(evaluation.newlyUnlocked, completedAt)
            _uiState.update {
                it.copy(
                    isPersistenceComplete = true,
                    newlyUnlockedAchievementIds = evaluation.newlyUnlocked.map { def -> def.id }
                )
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        val current = _uiState.value
        if (!isInForeground || current.isPaused || current.board.isCompleted) return

        tickerJob = viewModelScope.launch {
            while (true) {
                val seconds = gameTimer.currentElapsedSeconds()
                _uiState.update { state ->
                    if (state.elapsedSeconds != seconds) state.copy(elapsedSeconds = seconds) else state
                }
                delay(TICKER_INTERVAL_MS)
            }
        }
    }

    private companion object {
        const val MISMATCH_PREVIEW_DELAY_MS = 750L
        const val TICKER_INTERVAL_MS = 250L
    }
}
