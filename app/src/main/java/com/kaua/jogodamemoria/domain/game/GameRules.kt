package com.kaua.jogodamemoria.domain.game

import com.kaua.jogodamemoria.domain.model.BoardCard
import com.kaua.jogodamemoria.domain.model.CardDeck
import com.kaua.jogodamemoria.domain.model.GameDifficulty

object GameRules {

    fun validateDeckForDifficulty(
        deck: CardDeck,
        difficulty: GameDifficulty,
        totalPairs: Int = difficulty.totalPairs
    ) {
        val uniqueIds = deck.cards.map { it.id }.toSet()
        require(uniqueIds.size == deck.cards.size) {
            "O tema '${deck.name}' possui identificadores de cartas duplicados (RN018)."
        }
        val resolvedPairs = GameDifficulty.sanitizePairs(difficulty, totalPairs)
        require(deck.supportsPairs(resolvedPairs)) {
            "O tema '${deck.name}' precisa de ao menos $resolvedPairs pares para a dificuldade ${difficulty.displayName} (RN019)."
        }
    }

    fun calculateAccuracy(totalPairs: Int, moves: Int): Double {
        if (totalPairs <= 0 || moves <= 0) return 0.0
        val raw = (totalPairs.toDouble() / moves.toDouble()) * 100.0
        return raw.coerceIn(0.0, 100.0)
    }

    fun isPairMatch(first: BoardCard, second: BoardCard): Boolean =
        first.uniqueId != second.uniqueId && first.definitionId == second.definitionId

    fun canRevealCard(
        card: BoardCard,
        selectedCount: Int,
        isAwaitingMismatchReset: Boolean,
        isCompleted: Boolean
    ): Boolean {
        if (isCompleted || isAwaitingMismatchReset) return false
        if (selectedCount >= 2) return false
        if (card.isMatched || card.isRevealed) return false
        return true
    }
}
