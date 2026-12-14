package com.kaua.jogodamemoria.domain.game

import com.kaua.jogodamemoria.domain.model.BoardCard
import com.kaua.jogodamemoria.domain.model.CardDeck
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameMode
import com.kaua.jogodamemoria.domain.model.GameOutcome
import kotlin.random.Random

data class GameBoardState(
    val difficulty: GameDifficulty,
    val deckId: String,
    val deckName: String,
    val cards: List<BoardCard>,
    val selectedCardIds: List<Int> = emptyList(),
    val moves: Int = 0,
    val mistakes: Int = 0,
    val matchedPairs: Int = 0,
    val totalPairs: Int,
    val columns: Int = difficulty.columns,
    val gameMode: GameMode = GameMode.CLASSIC,
    val maxErrors: Int? = null,
    val isAwaitingMismatchReset: Boolean = false,
    val isCompleted: Boolean = false,
    val outcome: GameOutcome? = null
) {
    val accuracy: Double
        get() = GameRules.calculateAccuracy(totalPairs, moves)

    val accuracyPercent: Int
        get() = accuracy.toInt()

    val remainingLives: Int?
        get() = maxErrors?.let { (it - mistakes).coerceAtLeast(0) }

    val isEnded: Boolean
        get() = isCompleted || outcome != null
}

sealed interface FlipOutcome {
    data object Ignored : FlipOutcome
    data class FirstCardRevealed(val state: GameBoardState) : FlipOutcome
    data class MatchFound(val state: GameBoardState, val isGameCompleted: Boolean) : FlipOutcome
    data class Mismatch(val state: GameBoardState, val isErrorLimitReached: Boolean) : FlipOutcome
}

class GameEngine(
    private val random: Random = Random.Default
) {

    fun createNewGame(
        deck: CardDeck,
        difficulty: GameDifficulty,
        customPairs: Int? = null,
        gameMode: GameMode = GameMode.CLASSIC
    ): GameBoardState {
        val resolvedPairs = GameDifficulty.sanitizePairs(difficulty, customPairs)
        val columns = GameDifficulty.columnsForPairs(difficulty, resolvedPairs)
        GameRules.validateDeckForDifficulty(deck, difficulty, resolvedPairs)

        val chosenDefinitions = deck.cards.shuffled(random).take(resolvedPairs)
        var nextUniqueId = 1
        val boardCards = chosenDefinitions
            .flatMap { definition ->
                listOf(
                    BoardCard(
                        uniqueId = nextUniqueId++,
                        definitionId = definition.id,
                        name = definition.name,
                        imageResource = definition.imageResource,
                        description = definition.description
                    ),
                    BoardCard(
                        uniqueId = nextUniqueId++,
                        definitionId = definition.id,
                        name = definition.name,
                        imageResource = definition.imageResource,
                        description = definition.description
                    )
                )
            }
            .shuffled(random)

        val maxErrors = if (gameMode == GameMode.CHALLENGE_PRECISION) {
            GameMode.maxErrorsForPairs(resolvedPairs)
        } else {
            null
        }

        return GameBoardState(
            difficulty = difficulty,
            deckId = deck.id,
            deckName = deck.name,
            cards = boardCards,
            totalPairs = resolvedPairs,
            columns = columns,
            gameMode = gameMode,
            maxErrors = maxErrors
        )
    }

    fun flipCard(state: GameBoardState, uniqueCardId: Int): FlipOutcome {
        val targetCard = state.cards.firstOrNull { it.uniqueId == uniqueCardId }
            ?: return FlipOutcome.Ignored

        if (!GameRules.canRevealCard(
                card = targetCard,
                selectedCount = state.selectedCardIds.size,
                isAwaitingMismatchReset = state.isAwaitingMismatchReset,
                isCompleted = state.isEnded
            )
        ) {
            return FlipOutcome.Ignored
        }

        val updatedCards = state.cards.map { card ->
            if (card.uniqueId == uniqueCardId) card.copy(isRevealed = true) else card
        }
        val updatedSelection = state.selectedCardIds + uniqueCardId

        if (updatedSelection.size == 1) {
            return FlipOutcome.FirstCardRevealed(
                state.copy(
                    cards = updatedCards,
                    selectedCardIds = updatedSelection
                )
            )
        }

        val firstCard = updatedCards.first { it.uniqueId == updatedSelection[0] }
        val secondCard = updatedCards.first { it.uniqueId == updatedSelection[1] }
        val newMoves = state.moves + 1

        return if (GameRules.isPairMatch(firstCard, secondCard)) {
            val matchedCards = updatedCards.map { card ->
                if (card.uniqueId == firstCard.uniqueId || card.uniqueId == secondCard.uniqueId) {
                    card.copy(isRevealed = false, isMatched = true)
                } else {
                    card
                }
            }
            val newMatchedPairs = state.matchedPairs + 1
            val completed = newMatchedPairs >= state.totalPairs
            FlipOutcome.MatchFound(
                state = state.copy(
                    cards = matchedCards,
                    selectedCardIds = emptyList(),
                    moves = newMoves,
                    matchedPairs = newMatchedPairs,
                    isAwaitingMismatchReset = false,
                    isCompleted = completed,
                    outcome = if (completed) GameOutcome.VICTORY else null
                ),
                isGameCompleted = completed
            )
        } else {
            val newMistakes = state.mistakes + 1
            val errorLimitReached = state.maxErrors != null && newMistakes >= state.maxErrors
            FlipOutcome.Mismatch(
                state = state.copy(
                    cards = updatedCards,
                    selectedCardIds = updatedSelection,
                    moves = newMoves,
                    mistakes = newMistakes,
                    isAwaitingMismatchReset = !errorLimitReached,
                    outcome = if (errorLimitReached) GameOutcome.ERROR_LIMIT else null
                ),
                isErrorLimitReached = errorLimitReached
            )
        }
    }

    fun hideMismatchedCards(state: GameBoardState): GameBoardState {
        if (!state.isAwaitingMismatchReset) return state
        val hiddenIds = state.selectedCardIds.toSet()
        val updatedCards = state.cards.map { card ->
            if (card.uniqueId in hiddenIds && !card.isMatched) {
                card.copy(isRevealed = false)
            } else {
                card
            }
        }
        return state.copy(
            cards = updatedCards,
            selectedCardIds = emptyList(),
            isAwaitingMismatchReset = false
        )
    }

    fun markTimeExpired(state: GameBoardState): GameBoardState {
        if (state.isEnded) return state
        return state.copy(
            isAwaitingMismatchReset = false,
            outcome = GameOutcome.TIME_UP
        )
    }
}
