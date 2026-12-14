package com.kaua.jogodamemoria.data.repository

import com.kaua.jogodamemoria.data.local.database.GameResultDao
import com.kaua.jogodamemoria.data.local.database.toEntity
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface GameRepository {
    fun observeAllResults(): Flow<List<GameResult>>
    fun observeFilteredResults(
        difficulty: GameDifficulty? = null,
        deckId: String? = null
    ): Flow<List<GameResult>>
    suspend fun getResultById(id: Long): GameResult?
    suspend fun saveResult(result: GameResult): Long
    suspend fun clearHistory()
}

class RoomGameRepository(
    private val gameResultDao: GameResultDao
) : GameRepository {

    override fun observeAllResults(): Flow<List<GameResult>> =
        gameResultDao.observeAllResults().map { list -> list.map { it.toDomain() } }

    override fun observeFilteredResults(
        difficulty: GameDifficulty?,
        deckId: String?
    ): Flow<List<GameResult>> =
        gameResultDao.observeFilteredResults(
            difficulty = difficulty?.id,
            deckId = deckId
        ).map { list -> list.map { it.toDomain() } }

    override suspend fun getResultById(id: Long): GameResult? =
        gameResultDao.getResultById(id)?.toDomain()

    override suspend fun saveResult(result: GameResult): Long =
        gameResultDao.insertResult(result.toEntity())

    override suspend fun clearHistory() {
        gameResultDao.clearAllResults()
    }
}
