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
    ),
    CUSTOM(
        id = "CUSTOM",
        displayName = "Personalizado",
        totalPairs = 10,
        columns = 4
    );

    val totalCards: Int
        get() = totalPairs * 2

    companion object {
        const val MIN_CUSTOM_PAIRS = 4
        const val MAX_CUSTOM_PAIRS = 20

        val presetEntries: List<GameDifficulty>
            get() = listOf(EASY, MEDIUM, HARD)

        fun fromId(id: String): GameDifficulty =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MEDIUM

        fun sanitizePairs(difficulty: GameDifficulty, requestedPairs: Int?): Int =
            if (difficulty == CUSTOM) {
                (requestedPairs ?: difficulty.totalPairs).coerceIn(MIN_CUSTOM_PAIRS, MAX_CUSTOM_PAIRS)
            } else {
                difficulty.totalPairs
            }

        fun columnsForPairs(difficulty: GameDifficulty, totalPairs: Int): Int {
            if (difficulty != CUSTOM) return difficulty.columns
            return when {
                totalPairs <= 4 -> 2
                totalPairs <= 6 -> 3
                totalPairs <= 14 -> 4
                else -> 5
            }
        }

        fun formatLabel(difficulty: GameDifficulty, totalPairs: Int): String =
            if (difficulty == CUSTOM) {
                "${difficulty.displayName} ($totalPairs pares)"
            } else {
                difficulty.displayName
            }
    }
}
