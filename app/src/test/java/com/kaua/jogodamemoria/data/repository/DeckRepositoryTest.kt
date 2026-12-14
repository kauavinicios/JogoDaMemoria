package com.kaua.jogodamemoria.data.repository

import com.kaua.jogodamemoria.domain.game.GameRules
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeckRepositoryTest {

    private val repository = LocalDeckRepository()

    @Test
    fun `all initial decks are available and support all difficulties`() {
        val decks = repository.getAllDecks()

        assertEquals(4, decks.size)
        assertEquals(setOf("animals", "food", "nature", "objects"), decks.map { it.id }.toSet())

        decks.forEach { deck ->
            assertTrue("Deck ${deck.id} deve ter ao menos 12 cartas", deck.cardCount >= 12)
            GameDifficulty.entries.forEach { difficulty ->
                GameRules.validateDeckForDifficulty(deck, difficulty)
            }
        }
    }

    @Test
    fun `getDeckById returns matching deck and default deck exists`() {
        val defaultDeck = repository.getDefaultDeck()
        assertEquals("animals", defaultDeck.id)

        val foodDeck = repository.getDeckById("food")
        assertNotNull(foodDeck)
        assertEquals("Alimentos", foodDeck?.name)
    }
}
