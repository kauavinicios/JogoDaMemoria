package com.kaua.jogodamemoria.data.local.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameResult

@Entity(tableName = "game_results")
data class GameResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val difficulty: String,
    @ColumnInfo(name = "deck_id")
    val deckId: String,
    @ColumnInfo(name = "deck_name")
    val deckName: String,
    val moves: Int,
    @ColumnInfo(name = "elapsed_time_seconds")
    val elapsedTimeSeconds: Long,
    @ColumnInfo(name = "total_pairs")
    val totalPairs: Int,
    @ColumnInfo(name = "matched_pairs")
    val matchedPairs: Int,
    val accuracy: Double,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long,
    @ColumnInfo(name = "game_mode")
    val gameMode: String
) {
    fun toDomain(): GameResult = GameResult(
        id = id,
        difficulty = GameDifficulty.fromId(difficulty),
        deckId = deckId,
        deckName = deckName,
        moves = moves,
        elapsedTimeSeconds = elapsedTimeSeconds,
        totalPairs = totalPairs,
        matchedPairs = matchedPairs,
        accuracy = accuracy,
        completedAt = completedAt,
        gameMode = gameMode
    )
}

fun GameResult.toEntity(): GameResultEntity = GameResultEntity(
    id = id,
    difficulty = difficulty.id,
    deckId = deckId,
    deckName = deckName,
    moves = moves,
    elapsedTimeSeconds = elapsedTimeSeconds,
    totalPairs = totalPairs,
    matchedPairs = matchedPairs,
    accuracy = accuracy,
    completedAt = completedAt,
    gameMode = gameMode
)
