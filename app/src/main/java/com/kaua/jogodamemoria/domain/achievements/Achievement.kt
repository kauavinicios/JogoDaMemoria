package com.kaua.jogodamemoria.domain.achievements

enum class AchievementCategory(val label: String) {
    PROGRESSION("Progressão"),
    STREAK("Sequências"),
    PRECISION("Precisão"),
    EXPLORATION("Exploração")
}

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val targetProgress: Int
)

data class AchievementProgress(
    val definition: AchievementDefinition,
    val isUnlocked: Boolean,
    val unlockedAt: Long?,
    val currentProgress: Int,
    val targetProgress: Int
) {
    val progressFraction: Float
        get() = if (targetProgress <= 0) {
            0f
        } else {
            (currentProgress.toFloat() / targetProgress.toFloat()).coerceIn(0f, 1f)
        }
}

data class AchievementEvaluationResult(
    val items: List<AchievementProgress>,
    val newlyUnlocked: List<AchievementDefinition>
)
