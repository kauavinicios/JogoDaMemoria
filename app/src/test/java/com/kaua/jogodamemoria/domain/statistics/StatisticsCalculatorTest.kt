package com.kaua.jogodamemoria.domain.statistics

import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsCalculatorTest {

    @Test
    fun `empty history returns zeroed statistics`() {
        val stats = StatisticsCalculator.calculate(emptyList())

        assertEquals(0, stats.totalCompletedGames)
        assertNull(stats.bestTimeSeconds)
        assertNull(stats.fewestMoves)
        assertNull(stats.mostPlayedDeckName)
        assertTrue(stats.recordsByDifficulty.isEmpty())
    }

    @Test
    fun `calculates averages, favorites, records and ignores invalid results`() {
        val valid1 = GameResult(
            id = 1L,
            difficulty = GameDifficulty.EASY,
            deckId = "animals",
            deckName = "Animais",
            moves = 8,
            elapsedTimeSeconds = 20L,
            totalPairs = 6,
            matchedPairs = 6,
            accuracy = 75.0,
            completedAt = 1000L
        )
        val valid2 = GameResult(
            id = 2L,
            difficulty = GameDifficulty.EASY,
            deckId = "animals",
            deckName = "Animais",
            moves = 6,
            elapsedTimeSeconds = 15L,
            totalPairs = 6,
            matchedPairs = 6,
            accuracy = 100.0,
            completedAt = 2000L
        )
        val valid3 = GameResult(
            id = 3L,
            difficulty = GameDifficulty.MEDIUM,
            deckId = "food",
            deckName = "Alimentos",
            moves = 10,
            elapsedTimeSeconds = 40L,
            totalPairs = 8,
            matchedPairs = 8,
            accuracy = 80.0,
            completedAt = 3000L
        )
        val invalidIncomplete = GameResult(
            id = 4L,
            difficulty = GameDifficulty.HARD,
            deckId = "nature",
            deckName = "Natureza",
            moves = 0,
            elapsedTimeSeconds = 5L,
            totalPairs = 12,
            matchedPairs = 3,
            accuracy = 0.0,
            completedAt = 4000L
        )

        val stats = StatisticsCalculator.calculate(listOf(valid1, valid2, valid3, invalidIncomplete))

        assertEquals(3, stats.totalCompletedGames)
        assertEquals(8.0, stats.averageMoves, 0.01)
        assertEquals(25.0, stats.averageTimeSeconds, 0.01)
        assertEquals(15L, stats.bestTimeSeconds)
        assertEquals(6, stats.fewestMoves)
        assertEquals(85.0, stats.averageAccuracy, 0.01)
        assertEquals("Animais", stats.mostPlayedDeckName)
        assertEquals(GameDifficulty.EASY, stats.mostPlayedDifficulty)

        assertEquals(2, stats.recordsByDifficulty.size)
        val easyRecord = stats.recordsByDifficulty.first { it.difficulty == GameDifficulty.EASY }
        assertEquals(15L, easyRecord.bestTimeSeconds)
        assertEquals(6, easyRecord.fewestMoves)
        assertEquals(2, easyRecord.gamesPlayed)

        assertEquals(2, stats.recordsByDeckAndDifficulty.size)
    }
}
