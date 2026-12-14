package com.kaua.jogodamemoria.domain.statistics

import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsCalculatorTest {

    @Test
    fun `empty history returns zeroed statistics`() {
        val stats = StatisticsCalculator.calculate(emptyList())

        assertEquals(0, stats.totalCompletedGames)
        assertEquals(0, stats.currentWinStreak)
        assertEquals(0, stats.bestWinStreak)
        assertNull(stats.bestTimeSeconds)
        assertNull(stats.fewestMoves)
        assertNull(stats.mostPlayedDeckName)
        assertTrue(stats.recordsByDifficulty.isEmpty())
        assertTrue(stats.evolution.timelinePoints.isEmpty())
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

        val stats = StatisticsCalculator.calculate(
            results = listOf(valid1, valid2, valid3, invalidIncomplete),
            currentWinStreak = 2,
            bestWinStreak = 3
        )

        assertEquals(3, stats.totalCompletedGames)
        assertEquals(2, stats.currentWinStreak)
        assertEquals(3, stats.bestWinStreak)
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
        assertEquals(3, stats.evolution.timelinePoints.size)
        assertEquals("#1", stats.evolution.timelinePoints.first().label)
    }

    @Test
    fun `calculates evolution trend deltas comparing recent 5 games with older games`() {
        val older = (1..3).map { index ->
            GameResult(
                id = index.toLong(),
                difficulty = GameDifficulty.MEDIUM,
                deckId = "animals",
                deckName = "Animais",
                moves = 16,
                elapsedTimeSeconds = 60L,
                totalPairs = 8,
                matchedPairs = 8,
                accuracy = 50.0,
                completedAt = index * 1000L
            )
        }
        val recent = (4..8).map { index ->
            GameResult(
                id = index.toLong(),
                difficulty = GameDifficulty.MEDIUM,
                deckId = "animals",
                deckName = "Animais",
                moves = 10,
                elapsedTimeSeconds = 40L,
                totalPairs = 8,
                matchedPairs = 8,
                accuracy = 80.0,
                completedAt = index * 1000L
            )
        }

        val stats = StatisticsCalculator.calculate(recent + older)

        assertEquals(5, stats.evolution.recentGamesCount)
        assertEquals(80.0, stats.evolution.recentAverageAccuracy, 0.01)
        assertNotNull(stats.evolution.accuracyTrendDelta)
        assertEquals(30.0, stats.evolution.accuracyTrendDelta!!, 0.01)
        assertNotNull(stats.evolution.timeTrendDeltaSeconds)
        assertEquals(-20.0, stats.evolution.timeTrendDeltaSeconds!!, 0.01)
        assertEquals(8, stats.evolution.timelinePoints.size)
    }
}
