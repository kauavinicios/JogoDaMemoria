package com.kaua.jogodamemoria.domain.achievements

import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameMode
import com.kaua.jogodamemoria.domain.model.GameResult
import com.kaua.jogodamemoria.domain.statistics.StatisticsCalculator

object AchievementManager {

    private val requiredExplorerDecks = setOf("animals", "food", "nature", "objects")

    val catalog: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = "first_win",
            title = "Primeira Vitória",
            description = "Conclua sua primeira partida.",
            category = AchievementCategory.PROGRESSION,
            targetProgress = 1
        ),
        AchievementDefinition(
            id = "veteran_5",
            title = "Jogador Dedicado",
            description = "Conclua 5 partidas.",
            category = AchievementCategory.PROGRESSION,
            targetProgress = 5
        ),
        AchievementDefinition(
            id = "master_20",
            title = "Mestre da Memória",
            description = "Conclua 20 partidas.",
            category = AchievementCategory.PROGRESSION,
            targetProgress = 20
        ),
        AchievementDefinition(
            id = "streak_3",
            title = "Embalado",
            description = "Alcance uma sequência de 3 vitórias seguidas.",
            category = AchievementCategory.STREAK,
            targetProgress = 3
        ),
        AchievementDefinition(
            id = "streak_5",
            title = "Imbatível",
            description = "Alcance uma sequência de 5 vitórias seguidas.",
            category = AchievementCategory.STREAK,
            targetProgress = 5
        ),
        AchievementDefinition(
            id = "sharp_eye",
            title = "Olhar Aguçado",
            description = "Vença uma partida com 90% ou mais de precisão.",
            category = AchievementCategory.PRECISION,
            targetProgress = 1
        ),
        AchievementDefinition(
            id = "perfect_game",
            title = "Memória Perfeita",
            description = "Vença uma partida com 100% de precisão, sem erros.",
            category = AchievementCategory.PRECISION,
            targetProgress = 1
        ),
        AchievementDefinition(
            id = "speed_runner",
            title = "Relâmpago",
            description = "Vença com 8 ou mais pares em até 35 segundos.",
            category = AchievementCategory.PRECISION,
            targetProgress = 1
        ),
        AchievementDefinition(
            id = "hard_conqueror",
            title = "Desafio Difícil",
            description = "Vença uma partida no nível Difícil (12+ pares).",
            category = AchievementCategory.EXPLORATION,
            targetProgress = 1
        ),
        AchievementDefinition(
            id = "custom_explorer",
            title = "Criador de Desafios",
            description = "Conclua uma partida na dificuldade Personalizada.",
            category = AchievementCategory.EXPLORATION,
            targetProgress = 1
        ),
        AchievementDefinition(
            id = "theme_explorer",
            title = "Explorador de Temas",
            description = "Vença ao menos uma partida em cada um dos 4 temas.",
            category = AchievementCategory.EXPLORATION,
            targetProgress = 4
        ),
        AchievementDefinition(
            id = "mega_board",
            title = "Tabuleiro Gigante",
            description = "Vença uma partida personalizada com 16 ou mais pares.",
            category = AchievementCategory.EXPLORATION,
            targetProgress = 1
        ),
        AchievementDefinition(
            id = "time_master",
            title = "Corredor do Tempo",
            description = "Vença uma partida no modo Contra o Tempo.",
            category = AchievementCategory.EXPLORATION,
            targetProgress = 1
        ),
        AchievementDefinition(
            id = "precision_master",
            title = "Mestre da Precisão",
            description = "Vença uma partida no modo Desafio de Precisão.",
            category = AchievementCategory.PRECISION,
            targetProgress = 1
        )
    )

    fun findById(id: String): AchievementDefinition? =
        catalog.firstOrNull { it.id == id }

    fun evaluate(
        results: List<GameResult>,
        bestWinStreak: Int,
        currentWinStreak: Int,
        previouslyUnlocked: Map<String, Long>,
        nowMillis: Long = System.currentTimeMillis()
    ): AchievementEvaluationResult {
        val validResults = results.filter(StatisticsCalculator::isValidResult)
        val completedCount = validResults.size
        val effectiveBestStreak = maxOf(bestWinStreak, currentWinStreak)
        val distinctExplorerDecks = validResults
            .map { it.deckId }
            .filter { it in requiredExplorerDecks }
            .toSet()

        val newlyUnlocked = mutableListOf<AchievementDefinition>()

        val items = catalog.map { definition ->
            val rawProgress = computeRawProgress(
                id = definition.id,
                completedCount = completedCount,
                effectiveBestStreak = effectiveBestStreak,
                validResults = validResults,
                distinctExplorerDeckCount = distinctExplorerDecks.size
            )
            val alreadyUnlockedAt = previouslyUnlocked[definition.id]
            val reachedTarget = rawProgress >= definition.targetProgress
            val isUnlocked = alreadyUnlockedAt != null || reachedTarget
            val resolvedProgress = if (isUnlocked) {
                definition.targetProgress
            } else {
                rawProgress.coerceIn(0, definition.targetProgress)
            }
            val resolvedUnlockedAt = when {
                alreadyUnlockedAt != null -> alreadyUnlockedAt
                reachedTarget -> {
                    newlyUnlocked += definition
                    nowMillis
                }
                else -> null
            }

            AchievementProgress(
                definition = definition,
                isUnlocked = isUnlocked,
                unlockedAt = resolvedUnlockedAt,
                currentProgress = resolvedProgress,
                targetProgress = definition.targetProgress
            )
        }

        return AchievementEvaluationResult(
            items = items,
            newlyUnlocked = newlyUnlocked
        )
    }

    private fun computeRawProgress(
        id: String,
        completedCount: Int,
        effectiveBestStreak: Int,
        validResults: List<GameResult>,
        distinctExplorerDeckCount: Int
    ): Int = when (id) {
        "first_win", "veteran_5", "master_20" -> completedCount
        "streak_3", "streak_5" -> effectiveBestStreak
        "sharp_eye" -> if (validResults.any { it.accuracy >= 90.0 }) 1 else 0
        "perfect_game" -> if (validResults.any { it.accuracy >= 99.99 || it.moves == it.totalPairs }) 1 else 0
        "speed_runner" -> if (validResults.any { it.totalPairs >= 8 && it.elapsedTimeSeconds <= 35L }) 1 else 0
        "hard_conqueror" -> if (validResults.any { it.difficulty == GameDifficulty.HARD || it.totalPairs >= 12 }) 1 else 0
        "custom_explorer" -> if (validResults.any { it.difficulty == GameDifficulty.CUSTOM }) 1 else 0
        "theme_explorer" -> distinctExplorerDeckCount
        "mega_board" -> if (validResults.any { it.difficulty == GameDifficulty.CUSTOM && it.totalPairs >= 16 }) 1 else 0
        "time_master" -> if (validResults.any { it.gameMode == GameMode.TIMED.id }) 1 else 0
        "precision_master" -> if (validResults.any { it.gameMode == GameMode.CHALLENGE_PRECISION.id }) 1 else 0
        else -> 0
    }
}
