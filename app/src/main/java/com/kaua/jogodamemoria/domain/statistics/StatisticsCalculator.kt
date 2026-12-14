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

data class TimelinePoint(
    val label: String,
    val accuracy: Double,
    val elapsedTimeSeconds: Long,
    val moves: Int,
    val difficulty: GameDifficulty,
    val deckName: String,
    val completedAt: Long
)

data class PerformanceEvolution(
    val recentGamesCount: Int = 0,
    val recentAverageAccuracy: Double = 0.0,
    val previousAverageAccuracy: Double? = null,
    val recentAverageTimeSeconds: Double = 0.0,
    val previousAverageTimeSeconds: Double? = null,
    val timelinePoints: List<TimelinePoint> = emptyList()
) {
    val accuracyTrendDelta: Double?
        get() = previousAverageAccuracy?.let { recentAverageAccuracy - it }

    val timeTrendDeltaSeconds: Double?
        get() = previousAverageTimeSeconds?.let { recentAverageTimeSeconds - it }
}

data class GameStatistics(
    val totalCompletedGames: Int = 0,
    val totalWins: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val averageMoves: Double = 0.0,
    val averageTimeSeconds: Double = 0.0,
    val bestTimeSeconds: Long? = null,
    val fewestMoves: Int? = null,
    val averageAccuracy: Double = 0.0,
    val mostPlayedDeckName: String? = null,
    val mostPlayedDifficulty: GameDifficulty? = null,
    val recordsByDifficulty: List<DifficultyRecord> = emptyList(),
    val recordsByDeckAndDifficulty: List<DeckDifficultyRecord> = emptyList(),
    val evolution: PerformanceEvolution = PerformanceEvolution()
)

object StatisticsCalculator {

    private const val RECENT_WINDOW_SIZE = 5
    private const val MAX_TIMELINE_POINTS = 10

    fun isValidResult(result: GameResult): Boolean =
        result.totalPairs > 0 &&
            result.matchedPairs >= result.totalPairs &&
            result.moves > 0 &&
            result.elapsedTimeSeconds >= 0L &&
            result.accuracy in 0.0..100.0

    fun calculate(
        results: List<GameResult>,
        currentWinStreak: Int = 0,
        bestWinStreak: Int = 0
    ): GameStatistics {
        val validResults = results.filter(::isValidResult)
        if (validResults.isEmpty()) {
            return GameStatistics(
                currentWinStreak = currentWinStreak.coerceAtLeast(0),
                bestWinStreak = maxOf(bestWinStreak, currentWinStreak).coerceAtLeast(0)
            )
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

        val evolution = calculateEvolution(validResults)
        val normalizedCurrentStreak = currentWinStreak.coerceAtLeast(0)
        val normalizedBestStreak = maxOf(bestWinStreak, normalizedCurrentStreak, 1)

        return GameStatistics(
            totalCompletedGames = totalGames,
            totalWins = totalGames,
            currentWinStreak = normalizedCurrentStreak,
            bestWinStreak = normalizedBestStreak,
            averageMoves = averageMoves,
            averageTimeSeconds = averageTimeSeconds,
            bestTimeSeconds = bestTimeSeconds,
            fewestMoves = fewestMoves,
            averageAccuracy = averageAccuracy,
            mostPlayedDeckName = mostPlayedDeckName,
            mostPlayedDifficulty = mostPlayedDifficulty,
            recordsByDifficulty = recordsByDifficulty,
            recordsByDeckAndDifficulty = recordsByDeckAndDifficulty,
            evolution = evolution
        )
    }

    private fun calculateEvolution(validResults: List<GameResult>): PerformanceEvolution {
        val chronological = validResults.sortedBy { it.completedAt }
        val timelineSlice = chronological.takeLast(MAX_TIMELINE_POINTS)
        val startIndex = chronological.size - timelineSlice.size

        val timelinePoints = timelineSlice.mapIndexed { index, item ->
            TimelinePoint(
                label = "#${startIndex + index + 1}",
                accuracy = item.accuracy,
                elapsedTimeSeconds = item.elapsedTimeSeconds,
                moves = item.moves,
                difficulty = item.difficulty,
                deckName = item.deckName,
                completedAt = item.completedAt
            )
        }

        val recentSlice = chronological.takeLast(minOf(RECENT_WINDOW_SIZE, chronological.size))
        val previousSlice = chronological.dropLast(recentSlice.size)

        return PerformanceEvolution(
            recentGamesCount = recentSlice.size,
            recentAverageAccuracy = recentSlice.map { it.accuracy }.average(),
            previousAverageAccuracy = previousSlice.takeIf { it.isNotEmpty() }?.map { it.accuracy }?.average(),
            recentAverageTimeSeconds = recentSlice.map { it.elapsedTimeSeconds }.average(),
            previousAverageTimeSeconds = previousSlice.takeIf { it.isNotEmpty() }
                ?.map { it.elapsedTimeSeconds }
                ?.average(),
            timelinePoints = timelinePoints
        )
    }
}
