package com.kaua.jogodamemoria.domain.game

import com.kaua.jogodamemoria.data.repository.LocalDeckRepository
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private val repository = LocalDeckRepository()

    @Test
    fun `createNewGame generates exact number of pairs for selected difficulty and deck`() {
        val engine = GameEngine(Random(42))
        val deck = repository.getDeckById("animals")!!

        val state = engine.createNewGame(deck, GameDifficulty.MEDIUM)

        assertEquals("animals", state.deckId)
        assertEquals("Animais", state.deckName)
        assertEquals(GameDifficulty.MEDIUM.totalCards, state.cards.size)
        assertEquals(GameDifficulty.MEDIUM.totalPairs, state.totalPairs)

        val groupedByDefinition = state.cards.groupBy { it.definitionId }
        assertEquals(GameDifficulty.MEDIUM.totalPairs, groupedByDefinition.size)
        assertTrue(groupedByDefinition.values.all { it.size == 2 })
    }

    @Test
    fun `createNewGame supports custom difficulty with clamped pairs and adaptive columns`() {
        val engine = GameEngine(Random(99))
        val deck = repository.getDeckById("objects")!!

        val smallCustom = engine.createNewGame(deck, GameDifficulty.CUSTOM, customPairs = 2)
        assertEquals(GameDifficulty.MIN_CUSTOM_PAIRS, smallCustom.totalPairs)
        assertEquals(GameDifficulty.MIN_CUSTOM_PAIRS * 2, smallCustom.cards.size)
        assertEquals(2, smallCustom.columns)

        val largeCustom = engine.createNewGame(deck, GameDifficulty.CUSTOM, customPairs = 25)
        assertEquals(GameDifficulty.MAX_CUSTOM_PAIRS, largeCustom.totalPairs)
        assertEquals(GameDifficulty.MAX_CUSTOM_PAIRS * 2, largeCustom.cards.size)
        assertEquals(5, largeCustom.columns)
    }

    @Test
    fun `flipCard matches pair, ignores duplicate tap and completes game`() {
        val engine = GameEngine(Random(7))
        val deck = repository.getDeckById("food")!!
        var state = engine.createNewGame(deck, GameDifficulty.EASY)

        val pairs = state.cards.groupBy { it.definitionId }.values.toList()
        pairs.forEachIndexed { index, pair ->
            val firstFlip = engine.flipCard(state, pair[0].uniqueId)
            assertTrue(firstFlip is FlipOutcome.FirstCardRevealed)
            state = (firstFlip as FlipOutcome.FirstCardRevealed).state

            // Clicking the same card again must be ignored
            val duplicateTap = engine.flipCard(state, pair[0].uniqueId)
            assertTrue(duplicateTap is FlipOutcome.Ignored)

            val secondFlip = engine.flipCard(state, pair[1].uniqueId)
            assertTrue(secondFlip is FlipOutcome.MatchFound)
            val matchOutcome = secondFlip as FlipOutcome.MatchFound
            state = matchOutcome.state

            assertEquals(index == pairs.lastIndex, matchOutcome.isGameCompleted)
        }

        assertTrue(state.isCompleted)
        assertEquals(GameDifficulty.EASY.totalPairs, state.matchedPairs)
        assertEquals(GameDifficulty.EASY.totalPairs, state.moves)
        assertEquals(100.0, state.accuracy, 0.01)
    }

    @Test
    fun `mismatch blocks third card until hideMismatchedCards is called`() {
        val engine = GameEngine(Random(11))
        val deck = repository.getDeckById("nature")!!
        var state = engine.createNewGame(deck, GameDifficulty.EASY)

        val distinctDefs = state.cards.groupBy { it.definitionId }.values.toList()
        val cardA = distinctDefs[0][0]
        val cardB = distinctDefs[1][0]
        val cardC = distinctDefs[2][0]

        state = (engine.flipCard(state, cardA.uniqueId) as FlipOutcome.FirstCardRevealed).state
        val mismatch = engine.flipCard(state, cardB.uniqueId)
        assertTrue(mismatch is FlipOutcome.Mismatch)
        state = (mismatch as FlipOutcome.Mismatch).state

        assertTrue(state.isAwaitingMismatchReset)
        assertEquals(1, state.moves)
        assertEquals(0, state.matchedPairs)

        // Third card must be blocked while mismatch is visible
        assertTrue(engine.flipCard(state, cardC.uniqueId) is FlipOutcome.Ignored)

        state = engine.hideMismatchedCards(state)
        assertFalse(state.isAwaitingMismatchReset)
        assertFalse(state.cards.first { it.uniqueId == cardA.uniqueId }.isFaceUp)
        assertFalse(state.cards.first { it.uniqueId == cardB.uniqueId }.isFaceUp)
    }
}
