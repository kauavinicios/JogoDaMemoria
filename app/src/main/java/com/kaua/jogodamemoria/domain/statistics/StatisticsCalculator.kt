package com.kaua.jogodamemoria.domain.statistics

import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameResult

data class DifficultyRecord(
    val difficulty: GameDifficulty,
    val bestTimeSeconds: Long,
    val fewestMoves: Int,
    val averageAccuracy: Double,
    val gamesPlayed: Int
)

data class DeckDifficultyRecord(
    val deckId: String,
    val deckName: String,
    val difficulty: GameDifficulty,
    val bestTimeSeconds: Long,
    val fewestMoves: Int,
    val gamesPlayed: Int
)

data class GameStatistics(
    val totalCompletedGames: Int = 0,
    val totalWins: Int = 0,
    val averageMoves: Double = 0.0,
    val averageTimeSeconds: Double = 0.0,
    val bestTimeSeconds: Long? = null,
    val fewestMoves: Int? = null,
    val averageAccuracy: Double = 0.0,
    val mostPlayedDeckName: String? = null,
    val mostPlayedDifficulty: GameDifficulty? = null,
    val recordsByDifficulty: List<DifficultyRecord> = emptyList(),
    val recordsByDeckAndDifficulty: List<DeckDifficultyRecord> = emptyList()
)

object StatisticsCalculator {

    fun isValidResult(result: GameResult): Boolean =
        result.totalPairs > 0 &&
            result.matchedPairs >= result.totalPairs &&
            result.moves > 0 &&
            result.elapsedTimeSeconds >= 0L &&
            result.accuracy in 0.0..100.0

    fun calculate(results: List<GameResult>): GameStatistics {
        val validResults = results.filter(::isValidResult)
        if (validResults.isEmpty()) {
            return GameStatistics()
        }

        val totalGames = validResults.size
        val averageMoves = validResults.map { it.moves }.average()
        val averageTimeSeconds = validResults.map { it.elapsedTimeSeconds }.average()
        val bestTimeSeconds = validResults.minOf { it.elapsedTimeSeconds }
        val fewestMoves = validResults.minOf { it.moves }
        val averageAccuracy = validResults.map { it.accuracy }.average()

        val mostPlayedDeckName = validResults
            .groupBy { it.deckId }
            .maxByOrNull { (_, items) -> items.size }
            ?.value
            ?.firstOrNull()
            ?.deckName

        val mostPlayedDifficulty = validResults
            .groupBy { it.difficulty }
            .maxByOrNull { (_, items) -> items.size }
            ?.key

        val recordsByDifficulty = validResults
            .groupBy { it.difficulty }
            .entries
            .sortedBy { it.key.ordinal }
            .map { (difficulty, group) ->
                DifficultyRecord(
                    difficulty = difficulty,
                    bestTimeSeconds = group.minOf { it.elapsedTimeSeconds },
                    fewestMoves = group.minOf { it.moves },
                    averageAccuracy = group.map { it.accuracy }.average(),
                    gamesPlayed = group.size
                )
            }

        val recordsByDeckAndDifficulty = validResults
            .groupBy { it.deckId to it.difficulty }
            .values
            .sortedWith(
                compareBy<List<GameResult>> { it.first().deckName }
                    .thenBy { it.first().difficulty.ordinal }
            )
            .map { group ->
                val sample = group.first()
                DeckDifficultyRecord(
                    deckId = sample.deckId,
                    deckName = sample.deckName,
                    difficulty = sample.difficulty,
                    bestTimeSeconds = group.minOf { it.elapsedTimeSeconds },
                    fewestMoves = group.minOf { it.moves },
                    gamesPlayed = group.size
                )
            }

        return GameStatistics(
            totalCompletedGames = totalGames,
            totalWins = totalGames,
            averageMoves = averageMoves,
            averageTimeSeconds = averageTimeSeconds,
            bestTimeSeconds = bestTimeSeconds,
            fewestMoves = fewestMoves,
            averageAccuracy = averageAccuracy,
            mostPlayedDeckName = mostPlayedDeckName,
            mostPlayedDifficulty = mostPlayedDifficulty,
            recordsByDifficulty = recordsByDifficulty,
            recordsByDeckAndDifficulty = recordsByDeckAndDifficulty
        )
    }
}
