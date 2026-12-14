package com.kaua.jogodamemoria.core.navigation

sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Difficulty : AppRoute("difficulty")
    data object History : AppRoute("history")
    data object Statistics : AppRoute("statistics")
    data object Achievements : AppRoute("achievements")
    data object Settings : AppRoute("settings")

    data object GameDetails : AppRoute("game_details/{resultId}") {
        const val ARG_RESULT_ID = "resultId"
        fun createRoute(resultId: Long): String = "game_details/$resultId"
    }

    data object DeckSelection : AppRoute("deck_selection/{difficultyId}/{totalPairs}") {
        const val ARG_DIFFICULTY_ID = "difficultyId"
        const val ARG_TOTAL_PAIRS = "totalPairs"
        fun createRoute(difficultyId: String, totalPairs: Int): String =
            "deck_selection/$difficultyId/$totalPairs"
    }

    data object Game : AppRoute("game/{difficultyId}/{deckId}/{totalPairs}") {
        const val ARG_DIFFICULTY_ID = "difficultyId"
        const val ARG_DECK_ID = "deckId"
        const val ARG_TOTAL_PAIRS = "totalPairs"
        fun createRoute(difficultyId: String, deckId: String, totalPairs: Int): String =
            "game/$difficultyId/$deckId/$totalPairs"
    }

    data object Result : AppRoute(
        "result/{difficultyId}/{deckId}/{moves}/{elapsedSeconds}/{totalPairs}/{accuracyPercent}?unlocked={unlocked}"
    ) {
        const val ARG_DIFFICULTY_ID = "difficultyId"
        const val ARG_DECK_ID = "deckId"
        const val ARG_MOVES = "moves"
        const val ARG_ELAPSED_SECONDS = "elapsedSeconds"
        const val ARG_TOTAL_PAIRS = "totalPairs"
        const val ARG_ACCURACY_PERCENT = "accuracyPercent"
        const val ARG_UNLOCKED = "unlocked"

        fun createRoute(
            difficultyId: String,
            deckId: String,
            moves: Int,
            elapsedSeconds: Long,
            totalPairs: Int,
            accuracyPercent: Int,
            unlockedAchievementIds: List<String> = emptyList()
        ): String {
            val unlockedParam = unlockedAchievementIds.joinToString(",")
            return "result/$difficultyId/$deckId/$moves/$elapsedSeconds/$totalPairs/$accuracyPercent?unlocked=$unlockedParam"
        }
    }
}
