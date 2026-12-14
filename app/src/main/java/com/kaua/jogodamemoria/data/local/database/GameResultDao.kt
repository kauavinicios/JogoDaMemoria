package com.kaua.jogodamemoria.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameResultDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: GameResultEntity): Long

    @Query("SELECT * FROM game_results ORDER BY completed_at DESC")
    fun observeAllResults(): Flow<List<GameResultEntity>>

    @Query(
        """
        SELECT * FROM game_results
        WHERE (:difficulty IS NULL OR difficulty = :difficulty)
          AND (:deckId IS NULL OR deck_id = :deckId)
        ORDER BY completed_at DESC
        """
    )
    fun observeFilteredResults(
        difficulty: String?,
        deckId: String?
    ): Flow<List<GameResultEntity>>

    @Query("SELECT * FROM game_results WHERE id = :id LIMIT 1")
    suspend fun getResultById(id: Long): GameResultEntity?

    @Query("DELETE FROM game_results")
    suspend fun clearAllResults()
}
