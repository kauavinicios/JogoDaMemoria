package com.kaua.jogodamemoria.data.local.database

import com.kaua.jogodamemoria.data.local.preferences.ThemeMode
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameResult
import org.junit.Assert.assertEquals
import org.junit.Test

class GameResultMappingTest {

    @Test
    fun `domain GameResult maps cleanly to Room entity and back`() {
        val original = GameResult(
            id = 15L,
            difficulty = GameDifficulty.HARD,
            deckId = "objects",
            deckName = "Objetos",
            moves = 18,
            elapsedTimeSeconds = 74L,
            totalPairs = 12,
            matchedPairs = 12,
            accuracy = 66.66,
            completedAt = 1_700_000_000_000L,
            gameMode = GameResult.MODE_CLASSIC
        )

        val entity = original.toEntity()
        val restored = entity.toDomain()

        assertEquals(original, restored)
        assertEquals("HARD", entity.difficulty)
    }

    @Test
    fun `ThemeMode resolves stored ids safely with SYSTEM fallback`() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromId("LIGHT"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromId("dark"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromId(null))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromId("unknown"))
    }
}
