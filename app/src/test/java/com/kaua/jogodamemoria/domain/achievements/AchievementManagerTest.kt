package com.kaua.jogodamemoria.domain.achievements

import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameMode
import com.kaua.jogodamemoria.domain.model.GameResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementManagerTest {

    @Test
    fun `empty history unlocks no achievements`() {
        val evaluation = AchievementManager.evaluate(
            results = emptyList(),
            bestWinStreak = 0,
            currentWinStreak = 0,
            previouslyUnlocked = emptyMap(),
            nowMillis = 1000L
        )

        assertEquals(AchievementManager.catalog.size, evaluation.items.size)
        assertTrue(evaluation.newlyUnlocked.isEmpty())
        assertTrue(evaluation.items.none { it.isUnlocked })
    }

    @Test
    fun `unlocks expected achievements across precision, speed, custom, modes and theme exploration`() {
        val results = listOf(
            GameResult(
                id = 1L,
                difficulty = GameDifficulty.EASY,
                deckId = "animals",
                deckName = "Animais",
                moves = 6,
                elapsedTimeSeconds = 20L,
                totalPairs = 6,
                matchedPairs = 6,
                accuracy = 100.0,
                completedAt = 1000L,
                gameMode = GameMode.CHALLENGE_PRECISION.id
            ),
            GameResult(
                id = 2L,
                difficulty = GameDifficulty.MEDIUM,
                deckId = "food",
                deckName = "Alimentos",
                moves = 10,
                elapsedTimeSeconds = 30L,
                totalPairs = 8,
                matchedPairs = 8,
                accuracy = 80.0,
                completedAt = 2000L,
                gameMode = GameMode.TIMED.id
            ),
            GameResult(
                id = 3L,
                difficulty = GameDifficulty.HARD,
                deckId = "nature",
                deckName = "Natureza",
                moves = 15,
                elapsedTimeSeconds = 55L,
                totalPairs = 12,
                matchedPairs = 12,
                accuracy = 80.0,
                completedAt = 3000L
            ),
            GameResult(
                id = 4L,
                difficulty = GameDifficulty.CUSTOM,
                deckId = "objects",
                deckName = "Objetos",
                moves = 20,
                elapsedTimeSeconds = 90L,
                totalPairs = 16,
                matchedPairs = 16,
                accuracy = 80.0,
                completedAt = 4000L
            )
        )

        val evaluation = AchievementManager.evaluate(
            results = results,
            bestWinStreak = 3,
            currentWinStreak = 3,
            previouslyUnlocked = mapOf("first_win" to 1000L),
            nowMillis = 5000L
        )

        val unlockedIds = evaluation.items.filter { it.isUnlocked }.map { it.definition.id }.toSet()
        val newlyUnlockedIds = evaluation.newlyUnlocked.map { it.id }.toSet()

        assertTrue("first_win" in unlockedIds)
        assertFalse("first_win" in newlyUnlockedIds)

        assertTrue("streak_3" in newlyUnlockedIds)
        assertTrue("sharp_eye" in newlyUnlockedIds)
        assertTrue("perfect_game" in newlyUnlockedIds)
        assertTrue("speed_runner" in newlyUnlockedIds)
        assertTrue("hard_conqueror" in newlyUnlockedIds)
        assertTrue("custom_explorer" in newlyUnlockedIds)
        assertTrue("theme_explorer" in newlyUnlockedIds)
        assertTrue("mega_board" in newlyUnlockedIds)
        assertTrue("time_master" in newlyUnlockedIds)
        assertTrue("precision_master" in newlyUnlockedIds)

        assertFalse("veteran_5" in unlockedIds)
        assertFalse("streak_5" in unlockedIds)
    }
}
