package com.kaua.jogodamemoria.feature.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.kaua.jogodamemoria.MemoryGameApplication
import com.kaua.jogodamemoria.core.navigation.AppRoute
import com.kaua.jogodamemoria.core.util.DefaultDispatcherProvider
import com.kaua.jogodamemoria.core.util.DispatcherProvider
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
import com.kaua.jogodamemoria.domain.model.GameMode
import com.kaua.jogodamemoria.domain.model.GameResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

data class HapticSignal(
    val id: Long = 0L,
    val strong: Boolean = false,
)

data class GameUiState(
    val board: GameBoardState,
    val elapsedSeconds: Long = 0L,
    val timeLimitSeconds: Long? = null,
    val isPaused: Boolean = false,
    val hapticEnabled: Boolean = true,
    val hapticSignal: HapticSignal = HapticSignal(),
    val showRestartConfirmation: Boolean = false,
    val showAbandonConfirmation: Boolean = false,
    val isPersistenceComplete: Boolean = false,
    val newlyUnlockedAchievementIds: List<String> = emptyList(),
    val hasNavigatedToResult: Boolean = false,
) {
    val remainingSeconds: Long?
        get() = timeLimitSeconds?.let { (it - elapsedSeconds).coerceAtLeast(0L) }
}

class GameViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val appContainer = (application as? MemoryGameApplication)?.appContainer
    private val dispatchers: DispatcherProvider = appContainer?.dispatchers ?: DefaultDispatcherProvider
    private val deckRepository: DeckRepository = appContainer?.deckRepository ?: LocalDeckRepository()
    private val gameRepository: GameRepository? = appContainer?.gameRepository
    private val achievementRepository: AchievementRepository? = appContainer?.achievementRepository
    private val settingsRepository = appContainer?.settingsRepository
    private val soundEffectsPlayer = SoundEffectsPlayer(dispatcher = dispatchers.default)
    private val gameEngine = GameEngine()
    private val gameTimer = GameTimer(
        timeProvider = appContainer?.timeProvider ?: AndroidTimeProvider(application),
        snapshotStore = appContainer?.timerSnapshotStore
            ?: SharedPreferencesTimerSnapshotStore(application, dispatchers.io),
    )

    private val difficulty: GameDifficulty = GameDifficulty.fromId(
        savedStateHandle.get<String>(AppRoute.Game.ARG_DIFFICULTY_ID).orEmpty(),
    )
    private val requestedPairs: Int = GameDifficulty.sanitizePairs(
        difficulty = difficulty,
        requestedPairs = savedStateHandle.get<Int>(AppRoute.Game.ARG_TOTAL_PAIRS),
    )
    private val gameMode: GameMode = GameMode.fromId(
        savedStateHandle.get<String>(AppRoute.Game.ARG_GAME_MODE_ID),
    )
    private val timeLimitSeconds: Long? = if (gameMode == GameMode.TIMED) {
        GameMode.timeLimitSecondsForPairs(requestedPairs)
    } else {
        null
    }
    private val deck: CardDeck = deckRepository.getDeckById(
        savedStateHandle.get<String>(AppRoute.Game.ARG_DECK_ID).orEmpty(),
    ) ?: deckRepository.getDefaultDeck()

    private var currentSessionId: String = UUID.randomUUID().toString()
    private var mismatchResetJob: Job? = null
    private var tickerJob: Job? = null
    private var isInForeground: Boolean = true
    private var hasSavedResult: Boolean = false
    private var hapticCounter: Long = 0L

    private val _uiState = MutableStateFlow(
        GameUiState(
            board = gameEngine.createNewGame(
                deck = deck,
                difficulty = difficulty,
                customPairs = requestedPairs,
                gameMode = gameMode,
            ),
            timeLimitSeconds = timeLimitSeconds,
        ),
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        gameTimer.start(currentSessionId)
        startTicker()
        settingsRepository?.let { repo ->
            viewModelScope.launch {
                repo.userPreferences.collect { prefs ->
                    soundEffectsPlayer.isEnabled = prefs.soundEnabled
                    _uiState.update { it.copy(hapticEnabled = prefs.hapticEnabled) }
                }
            }
        }
    }

    fun onForegroundChanged(inForeground: Boolean) {
        isInForeground = inForeground
        if (inForeground) {
            if (!_uiState.value.board.isEnded) {
                gameTimer.reconcile(currentSessionId)
                val currentSeconds = gameTimer.currentElapsedSeconds()
                if ((timeLimitSeconds != null) && (currentSeconds >= timeLimitSeconds) && !gameTimer.isPaused) {
                    handleTimeExpired(timeLimitSeconds)
                } else {
                    _uiState.update {
                        it.copy(
                            elapsedSeconds = currentSeconds,
                            isPaused = gameTimer.isPaused,
                        )
                    }
                    startTicker()
                }
            }
        } else {
            tickerJob?.cancel()
            tickerJob = null
        }
    }

    fun onCardClicked(uniqueCardId: Int) {
        val current = _uiState.value
        if (current.isPaused || current.board.isEnded) return

        when (val outcome = gameEngine.flipCard(current.board, uniqueCardId)) {
            FlipOutcome.Ignored -> Unit

            is FlipOutcome.FirstCardRevealed -> {
                soundEffectsPlayer.playFlip()
                _uiState.update {
                    it.copy(
                        board = outcome.state,
                        hapticSignal = nextHaptic(strong = false),
                    )
                }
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
                            elapsedSeconds = finalSeconds,
                            hapticSignal = nextHaptic(strong = true),
                        )
                    }
                    persistCompletedGame(outcome.state, finalSeconds)
                } else {
                    soundEffectsPlayer.playMatch()
                    _uiState.update {
                        it.copy(
                            board = outcome.state,
                            hapticSignal = nextHaptic(strong = true),
                        )
                    }
                }
            }

            is FlipOutcome.Mismatch -> {
                if (outcome.isErrorLimitReached) {
                    soundEffectsPlayer.playDefeat()
                    mismatchResetJob?.cancel()
                    tickerJob?.cancel()
                    val finalSeconds = gameTimer.stop() / 1000L
                    _uiState.update {
                        it.copy(
                            board = outcome.state,
                            elapsedSeconds = finalSeconds,
                            isPersistenceComplete = true,
                            hapticSignal = nextHaptic(strong = true),
                        )
                    }
                    resetWinStreakSafely()
                } else {
                    soundEffectsPlayer.playMismatch()
                    _uiState.update {
                        it.copy(
                            board = outcome.state,
                            hapticSignal = nextHaptic(strong = false),
                        )
                    }
                    mismatchResetJob?.cancel()
                    mismatchResetJob = viewModelScope.launch {
                        delay(MISMATCH_PREVIEW_DELAY_MS.milliseconds)
                        _uiState.update { state ->
                            if (state.board.isEnded) state
                            else state.copy(board = gameEngine.hideMismatchedCards(state.board))
                        }
                    }
                }
            }
        }
    }

    fun pauseGame() {
        val current = _uiState.value
        if (current.isPaused || current.board.isEnded) return
        gameTimer.pause()
        tickerJob?.cancel()
        _uiState.update {
            it.copy(
                isPaused = true,
                elapsedSeconds = gameTimer.currentElapsedSeconds(),
            )
        }
    }

    fun resumeGame() {
        val current = _uiState.value
        if (!current.isPaused || current.board.isEnded) return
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
        if (!current.board.isEnded && current.board.moves > 0) {
            resetWinStreakSafely()
        }
        mismatchResetJob?.cancel()
        hasSavedResult = false
        currentSessionId = UUID.randomUUID().toString()
        val freshBoard = gameEngine.createNewGame(
            deck = deck,
            difficulty = difficulty,
            customPairs = requestedPairs,
            gameMode = gameMode,
        )
        gameTimer.start(currentSessionId)
        _uiState.value = GameUiState(
            board = freshBoard,
            elapsedSeconds = 0L,
            timeLimitSeconds = timeLimitSeconds,
            isPaused = false,
            hapticEnabled = current.hapticEnabled,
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
        if (!current.board.isEnded && current.board.moves > 0) {
            resetWinStreakSafely()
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

    private fun handleTimeExpired(limitSeconds: Long) {
        val current = _uiState.value
        if (current.board.isEnded) return
        mismatchResetJob?.cancel()
        tickerJob?.cancel()
        gameTimer.stop()
        soundEffectsPlayer.playDefeat()
        _uiState.update {
            it.copy(
                board = gameEngine.markTimeExpired(it.board),
                elapsedSeconds = limitSeconds,
                isPaused = false,
                isPersistenceComplete = true,
                hapticSignal = nextHaptic(strong = true),
            )
        }
        resetWinStreakSafely()
    }

    private fun resetWinStreakSafely() {
        viewModelScope.launch {
            try {
                settingsRepository?.resetCurrentWinStreak()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Falha transitória de escrita não deve interromper o fluxo de partida.
            }
        }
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
            completedAt = completedAt,
            gameMode = board.gameMode.id,
        )
        viewModelScope.launch {
            var unlockedIds: List<String> = emptyList()
            try {
                repository.saveResult(result)
                val (currentStreak, bestStreak) = settingsRepository?.recordWinStreak() ?: (1 to 1)
                val allResults = repository.observeAllResults().first()
                val unlockedMap = achievementRepository?.getUnlockedMap().orEmpty()
                val evaluation = AchievementManager.evaluate(
                    results = allResults,
                    bestWinStreak = bestStreak,
                    currentWinStreak = currentStreak,
                    previouslyUnlocked = unlockedMap,
                    nowMillis = completedAt,
                )
                achievementRepository?.saveNewlyUnlocked(evaluation.newlyUnlocked, completedAt)
                unlockedIds = evaluation.newlyUnlocked.map { def -> def.id }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Garante transição para a tela de resultado mesmo se houver falha de armazenamento.
            } finally {
                _uiState.update {
                    it.copy(
                        isPersistenceComplete = true,
                        newlyUnlockedAchievementIds = unlockedIds,
                    )
                }
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        val current = _uiState.value
        if (!isInForeground || current.isPaused || current.board.isEnded) return

        tickerJob = viewModelScope.launch {
            while (true) {
                val seconds = gameTimer.currentElapsedSeconds()
                if (timeLimitSeconds != null && seconds >= timeLimitSeconds) {
                    handleTimeExpired(timeLimitSeconds)
                    break
                }
                _uiState.update { state ->
                    if (state.elapsedSeconds != seconds) state.copy(elapsedSeconds = seconds) else state
                }
                delay(TICKER_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun nextHaptic(strong: Boolean): HapticSignal =
        HapticSignal(id = ++hapticCounter, strong = strong)

    private companion object {
        const val MISMATCH_PREVIEW_DELAY_MS = 750L
        const val TICKER_INTERVAL_MS = 250L
    }
}
