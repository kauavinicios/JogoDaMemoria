package com.kaua.jogodamemoria.domain.model

enum class GameDifficulty(
    val id: String,
    val displayName: String,
    val totalPairs: Int,
    val columns: Int
) {
    EASY(
        id = "EASY",
        displayName = "Fácil",
        totalPairs = 6,
        columns = 3
    ),
    MEDIUM(
        id = "MEDIUM",
        displayName = "Médio",
        totalPairs = 8,
        columns = 4
    ),
    HARD(
        id = "HARD",
        displayName = "Difícil",
        totalPairs = 12,
        columns = 4
    );

    val totalCards: Int
        get() = totalPairs * 2

    companion object {
        fun fromId(id: String): GameDifficulty =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MEDIUM
    }
}
