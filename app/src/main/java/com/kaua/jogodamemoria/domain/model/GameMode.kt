package com.kaua.jogodamemoria.domain.model

enum class GameMode(
    val id: String,
    val displayName: String,
    val description: String
) {
    CLASSIC(
        id = "CLASSIC",
        displayName = "Clássico",
        description = "Sem limite de tempo ou erros. Jogue no seu ritmo."
    ),
    TIMED(
        id = "TIMED",
        displayName = "Contra o Tempo",
        description = "Encontre todos os pares antes do tempo acabar."
    ),
    CHALLENGE_PRECISION(
        id = "CHALLENGE_PRECISION",
        displayName = "Desafio de Precisão",
        description = "Conclua o tabuleiro antes que suas vidas acabem."
    );

    companion object {
        fun fromId(id: String?): GameMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: CLASSIC

        fun timeLimitSecondsForPairs(totalPairs: Int): Long =
            (totalPairs * 7.5).toLong().coerceAtLeast(30L)

        fun maxErrorsForPairs(totalPairs: Int): Int =
            (totalPairs / 2).coerceAtLeast(2)
    }
}

enum class GameOutcome {
    VICTORY,
    TIME_UP,
    ERROR_LIMIT
}
