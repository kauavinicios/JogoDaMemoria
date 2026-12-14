package com.kaua.jogodamemoria.core.navigation

sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Difficulty : AppRoute("difficulty")
    data object History : AppRoute("history")
    data object Statistics : AppRoute("statistics")
    data object Settings : AppRoute("settings")

    data object GameDetails : AppRoute("game_details/{resultId}") {
        const val ARG_RESULT_ID = "resultId"
        fun createRoute(resultId: Long): String = "game_details/$resultId"
    }

    data object DeckSelection : AppRoute("deck_selection/{difficultyId}") {
        const val ARG_DIFFICULTY_ID = "difficultyId"
        fun createRoute(difficultyId: String): String = "deck_selection/$difficultyId"
    }

    data object Game : AppRoute("game/{difficultyId}/{deckId}") {
        const val ARG_DIFFICULTY_ID = "difficultyId"
        const val ARG_DECK_ID = "deckId"
        fun createRoute(difficultyId: String, deckId: String): String =
            "game/$difficultyId/$deckId"
    }

    data object Result : AppRoute(
        "result/{difficultyId}/{deckId}/{moves}/{elapsedSeconds}/{totalPairs}/{accuracyPercent}"
    ) {
        const val ARG_DIFFICULTY_ID = "difficultyId"
        const val ARG_DECK_ID = "deckId"
        const val ARG_MOVES = "moves"
        const val ARG_ELAPSED_SECONDS = "elapsedSeconds"
        const val ARG_TOTAL_PAIRS = "totalPairs"
        const val ARG_ACCURACY_PERCENT = "accuracyPercent"

        fun createRoute(
            difficultyId: String,
            deckId: String,
            moves: Int,
            elapsedSeconds: Long,
            totalPairs: Int,
            accuracyPercent: Int
        ): String =
            "result/$difficultyId/$deckId/$moves/$elapsedSeconds/$totalPairs/$accuracyPercent"
    }
}
