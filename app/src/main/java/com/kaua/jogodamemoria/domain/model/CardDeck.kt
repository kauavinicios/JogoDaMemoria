package com.kaua.jogodamemoria.domain.model

import androidx.annotation.DrawableRes

data class CardDefinition(
    val id: String,
    val deckId: String,
    val name: String,
    @param:DrawableRes val imageResource: Int,
    val description: String
)

data class CardDeck(
    val id: String,
    val name: String,
    val description: String,
    @param:DrawableRes val thumbnail: Int,
    val cards: List<CardDefinition>,
    val isDefault: Boolean = false
) {
    val cardCount: Int
        get() = cards.size

    fun supports(difficulty: GameDifficulty): Boolean =
        cardCount >= difficulty.totalPairs

    fun supportsPairs(totalPairs: Int): Boolean =
        totalPairs > 0 && cardCount >= totalPairs
}
