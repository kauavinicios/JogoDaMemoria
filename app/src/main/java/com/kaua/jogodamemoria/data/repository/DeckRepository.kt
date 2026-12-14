package com.kaua.jogodamemoria.data.repository

import com.kaua.jogodamemoria.data.local.decks.LocalDecksDataSource
import com.kaua.jogodamemoria.domain.model.CardDeck

interface DeckRepository {
    fun getAllDecks(): List<CardDeck>
    fun getDeckById(deckId: String): CardDeck?
    fun getDefaultDeck(): CardDeck
}

class LocalDeckRepository(
    private val decksProvider: () -> List<CardDeck> = { LocalDecksDataSource.decks }
) : DeckRepository {

    override fun getAllDecks(): List<CardDeck> = decksProvider()

    override fun getDeckById(deckId: String): CardDeck? =
        decksProvider().firstOrNull { it.id == deckId }

    override fun getDefaultDeck(): CardDeck =
        decksProvider().firstOrNull { it.isDefault } ?: decksProvider().first()
}
