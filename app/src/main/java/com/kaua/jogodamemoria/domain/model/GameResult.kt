package com.kaua.jogodamemoria.domain.model

data class GameResult(
    val id: Long = 0L,
    val difficulty: GameDifficulty,
    val deckId: String,
    val deckName: String,
    val moves: Int,
    val elapsedTimeSeconds: Long,
    val totalPairs: Int,
    val matchedPairs: Int,
    val accuracy: Double,
    val completedAt: Long,
    val gameMode: String = MODE_CLASSIC
) {
    companion object {
        const val MODE_CLASSIC = "CLASSIC"
    }
}
