package com.kaua.jogodamemoria.data.local.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UnlockedAchievementDao {

    @Query("SELECT * FROM unlocked_achievements ORDER BY unlocked_at DESC")
    fun observeAll(): Flow<List<UnlockedAchievementEntity>>

    @Query("SELECT * FROM unlocked_achievements")
    suspend fun getAll(): List<UnlockedAchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<UnlockedAchievementEntity>)

    @Query("DELETE FROM unlocked_achievements")
    suspend fun clearAll()
}
