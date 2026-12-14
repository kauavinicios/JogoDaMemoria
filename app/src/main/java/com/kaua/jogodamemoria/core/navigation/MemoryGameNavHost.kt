package com.kaua.jogodamemoria.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameMode
import com.kaua.jogodamemoria.domain.model.GameOutcome
import com.kaua.jogodamemoria.feature.achievements.AchievementsScreen
import com.kaua.jogodamemoria.feature.deck.DeckSelectionScreen
import com.kaua.jogodamemoria.feature.game.DifficultyScreen
import com.kaua.jogodamemoria.feature.game.GameScreen
import com.kaua.jogodamemoria.feature.history.GameDetailsScreen
import com.kaua.jogodamemoria.feature.history.HistoryScreen
import com.kaua.jogodamemoria.feature.home.HomeScreen
import com.kaua.jogodamemoria.feature.result.ResultScreen
import com.kaua.jogodamemoria.feature.settings.SettingsScreen
import com.kaua.jogodamemoria.feature.statistics.StatisticsScreen

@Composable
fun MemoryGameNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Home.route,
        modifier = modifier
    ) {
        composable(route = AppRoute.Home.route) {
            HomeScreen(
                onStartNewGame = {
                    navController.navigate(AppRoute.Difficulty.route)
                },
                onOpenHistory = {
                    navController.navigate(AppRoute.History.route)
                },
                onOpenStatistics = {
                    navController.navigate(AppRoute.Statistics.route)
                },
                onOpenAchievements = {
                    navController.navigate(AppRoute.Achievements.route)
                },
                onOpenSettings = {
                    navController.navigate(AppRoute.Settings.route)
                }
            )
        }

        composable(route = AppRoute.Difficulty.route) {
            DifficultyScreen(
                onSelectDifficulty = { difficultyId, totalPairs, gameModeId ->
                    navController.navigate(
                        AppRoute.DeckSelection.createRoute(difficultyId, totalPairs, gameModeId)
                    )
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoute.DeckSelection.route,
            arguments = listOf(
                navArgument(AppRoute.DeckSelection.ARG_DIFFICULTY_ID) {
                    type = NavType.StringType
                },
                navArgument(AppRoute.DeckSelection.ARG_TOTAL_PAIRS) {
                    type = NavType.IntType
                },
                navArgument(AppRoute.DeckSelection.ARG_GAME_MODE_ID) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments
            val difficultyId = args?.getString(AppRoute.DeckSelection.ARG_DIFFICULTY_ID).orEmpty()
            val difficulty = GameDifficulty.fromId(difficultyId)
            val totalPairs = args?.getInt(AppRoute.DeckSelection.ARG_TOTAL_PAIRS)
                ?: difficulty.totalPairs
            val gameModeId = args?.getString(AppRoute.DeckSelection.ARG_GAME_MODE_ID)
                ?: GameMode.CLASSIC.id

            DeckSelectionScreen(
                difficultyId = difficultyId,
                totalPairs = totalPairs,
                gameModeId = gameModeId,
                onSelectDeck = { deckId ->
                    navController.navigate(
                        AppRoute.Game.createRoute(difficultyId, deckId, totalPairs, gameModeId)
                    )
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoute.Game.route,
            arguments = listOf(
                navArgument(AppRoute.Game.ARG_DIFFICULTY_ID) { type = NavType.StringType },
                navArgument(AppRoute.Game.ARG_DECK_ID) { type = NavType.StringType },
                navArgument(AppRoute.Game.ARG_TOTAL_PAIRS) { type = NavType.IntType },
                navArgument(AppRoute.Game.ARG_GAME_MODE_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments
            val difficultyId = args?.getString(AppRoute.Game.ARG_DIFFICULTY_ID).orEmpty()
            val deckId = args?.getString(AppRoute.Game.ARG_DECK_ID).orEmpty()

            GameScreen(
                onGameFinished = { moves, elapsedSeconds, totalPairs, accuracyPercent, gameModeId, outcome, unlockedIds ->
                    navController.navigate(
                        AppRoute.Result.createRoute(
                            difficultyId = difficultyId,
                            deckId = deckId,
                            moves = moves,
                            elapsedSeconds = elapsedSeconds,
                            totalPairs = totalPairs,
                            accuracyPercent = accuracyPercent,
                            gameModeId = gameModeId,
                            outcome = outcome,
                            unlockedAchievementIds = unlockedIds
                        )
                    ) {
                        popUpTo(AppRoute.Game.route) { inclusive = true }
                    }
                },
                onAbandonGame = {
                    navController.popBackStack(AppRoute.Home.route, inclusive = false)
                }
            )
        }

        composable(
            route = AppRoute.Result.route,
            arguments = listOf(
                navArgument(AppRoute.Result.ARG_DIFFICULTY_ID) { type = NavType.StringType },
                navArgument(AppRoute.Result.ARG_DECK_ID) { type = NavType.StringType },
                navArgument(AppRoute.Result.ARG_MOVES) { type = NavType.IntType },
                navArgument(AppRoute.Result.ARG_ELAPSED_SECONDS) { type = NavType.LongType },
                navArgument(AppRoute.Result.ARG_TOTAL_PAIRS) { type = NavType.IntType },
                navArgument(AppRoute.Result.ARG_ACCURACY_PERCENT) { type = NavType.IntType },
                navArgument(AppRoute.Result.ARG_GAME_MODE_ID) {
                    type = NavType.StringType
                    defaultValue = GameMode.CLASSIC.id
                },
                navArgument(AppRoute.Result.ARG_OUTCOME) {
                    type = NavType.StringType
                    defaultValue = GameOutcome.VICTORY.name
                },
                navArgument(AppRoute.Result.ARG_UNLOCKED) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments
            val difficultyId = args?.getString(AppRoute.Result.ARG_DIFFICULTY_ID).orEmpty()
            val deckId = args?.getString(AppRoute.Result.ARG_DECK_ID).orEmpty()
            val moves = args?.getInt(AppRoute.Result.ARG_MOVES) ?: 0
            val elapsedSeconds = args?.getLong(AppRoute.Result.ARG_ELAPSED_SECONDS) ?: 0L
            val totalPairs = args?.getInt(AppRoute.Result.ARG_TOTAL_PAIRS) ?: 0
            val accuracyPercent = args?.getInt(AppRoute.Result.ARG_ACCURACY_PERCENT) ?: 0
            val gameModeId = args?.getString(AppRoute.Result.ARG_GAME_MODE_ID) ?: GameMode.CLASSIC.id
            val outcomeName = args?.getString(AppRoute.Result.ARG_OUTCOME) ?: GameOutcome.VICTORY.name
            val outcome = runCatching { GameOutcome.valueOf(outcomeName) }.getOrDefault(GameOutcome.VICTORY)
            val unlockedIds = args?.getString(AppRoute.Result.ARG_UNLOCKED)
                .orEmpty()
                .split(",")
                .filter { it.isNotBlank() }

            ResultScreen(
                difficultyId = difficultyId,
                deckId = deckId,
                moves = moves,
                elapsedSeconds = elapsedSeconds,
                totalPairs = totalPairs,
                accuracyPercent = accuracyPercent,
                gameModeId = gameModeId,
                outcome = outcome,
                unlockedAchievementIds = unlockedIds,
                onPlayAgain = {
                    navController.navigate(
                        AppRoute.Game.createRoute(difficultyId, deckId, totalPairs, gameModeId)
                    ) {
                        popUpTo(AppRoute.Result.route) { inclusive = true }
                    }
                },
                onChangeThemeOrDifficulty = {
                    navController.navigate(AppRoute.Difficulty.route) {
                        popUpTo(AppRoute.Home.route) { inclusive = false }
                    }
                },
                onOpenAchievements = {
                    navController.navigate(AppRoute.Achievements.route)
                },
                onBackToHome = {
                    navController.popBackStack(AppRoute.Home.route, inclusive = false)
                }
            )
        }

        composable(route = AppRoute.History.route) {
            HistoryScreen(
                onOpenDetails = { resultId ->
                    navController.navigate(AppRoute.GameDetails.createRoute(resultId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoute.GameDetails.route,
            arguments = listOf(
                navArgument(AppRoute.GameDetails.ARG_RESULT_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val resultId = backStackEntry.arguments
                ?.getLong(AppRoute.GameDetails.ARG_RESULT_ID)
                ?: 0L

            GameDetailsScreen(
                resultId = resultId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = AppRoute.Statistics.route) {
            StatisticsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = AppRoute.Achievements.route) {
            AchievementsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = AppRoute.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
