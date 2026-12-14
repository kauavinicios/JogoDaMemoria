package com.kaua.jogodamemoria.feature.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kaua.jogodamemoria.core.util.TimeFormatter
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    onGameFinished: (
        moves: Int,
        elapsedSeconds: Long,
        totalPairs: Int,
        accuracyPercent: Int,
        unlockedAchievementIds: List<String>
    ) -> Unit,
    onAbandonGame: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val board = uiState.board
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onForegroundChanged(true)
                Lifecycle.Event.ON_STOP -> viewModel.onForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(board.isCompleted, uiState.isPersistenceComplete, uiState.hasNavigatedToResult) {
        if (board.isCompleted && uiState.isPersistenceComplete && !uiState.hasNavigatedToResult) {
            delay(450L)
            viewModel.markResultNavigated()
            onGameFinished(
                board.moves,
                uiState.elapsedSeconds,
                board.totalPairs,
                board.accuracyPercent,
                uiState.newlyUnlockedAchievementIds
            )
        }
    }

    BackHandler {
        viewModel.requestAbandon()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = board.deckName,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Dificuldade: ${GameDifficulty.formatLabel(board.difficulty, board.totalPairs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = viewModel::requestAbandon) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Abandonar partida"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::requestRestart) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reiniciar partida"
                        )
                    }
                    IconButton(onClick = viewModel::pauseGame) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = "Pausar partida"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GameHudBar(
                elapsedSeconds = uiState.elapsedSeconds,
                matchedPairs = board.matchedPairs,
                totalPairs = board.totalPairs,
                moves = board.moves,
                accuracyPercent = board.accuracyPercent
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val columns = board.columns
                val rows = (board.cards.size + columns - 1) / columns
                val spacing = 8.dp
                val cellWidth = (maxWidth - spacing * (columns - 1)) / columns
                val cellHeight = (maxHeight - spacing * (rows - 1)) / rows
                val cardSize = minOf(cellWidth, cellHeight).coerceAtLeast(48.dp)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterVertically),
                    userScrollEnabled = false,
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = board.cards,
                        key = { _, card -> card.uniqueId }
                    ) { index, card ->
                        MemoryCardItem(
                            card = card,
                            positionNumber = index + 1,
                            isBoardObscured = uiState.isPaused,
                            onClick = { viewModel.onCardClicked(card.uniqueId) },
                            modifier = Modifier.size(cardSize)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }

    if (uiState.isPaused) {
        PauseDialog(
            elapsedSeconds = uiState.elapsedSeconds,
            moves = board.moves,
            matchedPairs = board.matchedPairs,
            totalPairs = board.totalPairs,
            onResume = viewModel::resumeGame,
            onRestart = {
                viewModel.resumeGame()
                viewModel.requestRestart()
            },
            onAbandon = viewModel::requestAbandon
        )
    }

    if (uiState.showRestartConfirmation) {
        AlertDialog(
            onDismissRequest = viewModel::dismissRestart,
            title = { Text("Reiniciar partida?") },
            text = { Text("O progresso atual e o cronômetro serão zerados para uma nova rodada.") },
            confirmButton = {
                TextButton(onClick = viewModel::confirmRestart) {
                    Text("Reiniciar")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissRestart) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (uiState.showAbandonConfirmation) {
        AlertDialog(
            onDismissRequest = viewModel::dismissAbandon,
            title = { Text("Abandonar partida?") },
            text = { Text("A partida atual não será concluída e o progresso será perdido.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.confirmAbandon()
                        onAbandonGame()
                    }
                ) {
                    Text("Abandonar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissAbandon) {
                    Text("Continuar jogando")
                }
            }
        )
    }
}

@Composable
private fun GameHudBar(
    elapsedSeconds: Long,
    matchedPairs: Int,
    totalPairs: Int,
    moves: Int,
    accuracyPercent: Int
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            HudMetric(label = "Tempo", value = TimeFormatter.formatSeconds(elapsedSeconds))
            HudMetric(label = "Pares", value = "$matchedPairs/$totalPairs")
            HudMetric(label = "Movimentos", value = moves.toString())
            HudMetric(label = "Precisão", value = "$accuracyPercent%")
        }
    }
}

@Composable
private fun HudMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
