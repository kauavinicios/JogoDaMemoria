package com.kaua.jogodamemoria.data.repository

import com.kaua.jogodamemoria.data.local.database.UnlockedAchievementDao
import com.kaua.jogodamemoria.data.local.database.UnlockedAchievementEntity
import com.kaua.jogodamemoria.domain.achievements.AchievementDefinition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface AchievementRepository {
    fun observeUnlockedMap(): Flow<Map<String, Long>>
    suspend fun getUnlockedMap(): Map<String, Long>
    suspend fun saveNewlyUnlocked(definitions: List<AchievementDefinition>, unlockedAt: Long)
}

class RoomAchievementRepository(
    private val dao: UnlockedAchievementDao
) : AchievementRepository {

    override fun observeUnlockedMap(): Flow<Map<String, Long>> =
        dao.observeAll().map { entities ->
            entities.associate { it.achievementId to it.unlockedAt }
        }

    override suspend fun getUnlockedMap(): Map<String, Long> =
        dao.getAll().associate { it.achievementId to it.unlockedAt }

    override suspend fun saveNewlyUnlocked(
        definitions: List<AchievementDefinition>,
        unlockedAt: Long
    ) {
        if (definitions.isEmpty()) return
        dao.insertAll(
            definitions.map { definition ->
                UnlockedAchievementEntity(
                    achievementId = definition.id,
                    unlockedAt = unlockedAt
                )
            }
        )
    }
}
