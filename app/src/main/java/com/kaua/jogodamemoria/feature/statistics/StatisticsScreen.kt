package com.kaua.jogodamemoria.feature.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kaua.jogodamemoria.core.util.TimeFormatter
import com.kaua.jogodamemoria.domain.statistics.PerformanceEvolution
import com.kaua.jogodamemoria.domain.statistics.TimelinePoint
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StatisticsViewModel = viewModel()
) {
    val stats by viewModel.statistics.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Estatísticas e Recordes") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (stats.totalCompletedGames == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Ainda não há estatísticas disponíveis.",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Jogue e conclua partidas para visualizar médias, sequências e recordes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                item {
                    StreakHighlightCard(
                        currentStreak = stats.currentWinStreak,
                        bestStreak = stats.bestWinStreak
                    )
                }

                item {
                    SectionTitle("Resumo Geral")
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatRow("Partidas concluídas", stats.totalCompletedGames.toString())
                            StatRow("Total de vitórias", stats.totalWins.toString())
                            HorizontalDivider()
                            StatRow(
                                "Melhor tempo",
                                stats.bestTimeSeconds?.let(TimeFormatter::formatSeconds) ?: "-"
                            )
                            StatRow(
                                "Menor nº de movimentos",
                                stats.fewestMoves?.toString() ?: "-"
                            )
                            StatRow(
                                "Média de tempo",
                                TimeFormatter.formatSeconds(stats.averageTimeSeconds.toLong())
                            )
                            StatRow(
                                "Média de movimentos",
                                String.format(Locale.getDefault(), "%.1f", stats.averageMoves)
                            )
                            StatRow(
                                "Precisão média",
                                "${stats.averageAccuracy.toInt()}%"
                            )
                            HorizontalDivider()
                            StatRow("Tema mais jogado", stats.mostPlayedDeckName ?: "-")
                            StatRow(
                                "Dificuldade mais jogada",
                                stats.mostPlayedDifficulty?.displayName ?: "-"
                            )
                        }
                    }
                }

                item {
                    SectionTitle("Evolução de Desempenho")
                    Spacer(modifier = Modifier.height(8.dp))
                    EvolutionCard(evolution = stats.evolution)
                }

                item {
                    SectionTitle("Recordes por Dificuldade")
                }

                items(stats.recordsByDifficulty, key = { it.difficulty.id }) { record ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${record.difficulty.displayName} (${record.gamesPlayed} partidas)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatRow("Melhor tempo", TimeFormatter.formatSeconds(record.bestTimeSeconds))
                            StatRow("Menos movimentos", record.fewestMoves.toString())
                            StatRow("Precisão média", "${record.averageAccuracy.toInt()}%")
                        }
                    }
                }

                item {
                    SectionTitle("Recordes por Tema e Dificuldade")
                }

                items(
                    items = stats.recordsByDeckAndDifficulty,
                    key = { "${it.deckId}_${it.difficulty.id}" }
                ) { record ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${record.deckName} • ${record.difficulty.displayName}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            StatRow("Melhor tempo", TimeFormatter.formatSeconds(record.bestTimeSeconds))
                            StatRow("Menos movimentos", record.fewestMoves.toString())
                            StatRow("Partidas", record.gamesPlayed.toString())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreakHighlightCard(
    currentStreak: Int,
    bestStreak: Int
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(32.dp)
                )
                Column {
                    Text(
                        text = "Sequência de Vitórias",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Atual: $currentStreak • Recorde: $bestStreak",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
            ) {
                Text(
                    text = "${currentStreak}x",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun EvolutionCard(evolution: PerformanceEvolution) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Últimas ${evolution.recentGamesCount} partidas",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            val accuracyDeltaText = evolution.accuracyTrendDelta?.let { delta ->
                val rounded = delta.roundToInt()
                when {
                    rounded > 0 -> " (+$rounded% vs. anteriores)"
                    rounded < 0 -> " ($rounded% vs. anteriores)"
                    else -> " (estável)"
                }
            }.orEmpty()

            val timeDeltaText = evolution.timeTrendDeltaSeconds?.let { delta ->
                val rounded = delta.roundToInt()
                when {
                    rounded < 0 -> " (${rounded}s mais rápido)"
                    rounded > 0 -> " (+${rounded}s)"
                    else -> " (estável)"
                }
            }.orEmpty()

            StatRow(
                "Precisão recente",
                "${evolution.recentAverageAccuracy.roundToInt()}%$accuracyDeltaText"
            )
            StatRow(
                "Tempo médio recente",
                "${TimeFormatter.formatSeconds(evolution.recentAverageTimeSeconds.toLong())}$timeDeltaText"
            )

            if (evolution.timelinePoints.isNotEmpty()) {
                HorizontalDivider()
                Text(
                    text = "Linha do tempo de precisão",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TimelineAccuracyChart(points = evolution.timelinePoints)
            }
        }
    }
}

@Composable
private fun TimelineAccuracyChart(points: List<TimelinePoint>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        points.forEach { point ->
            val fraction = (point.accuracy / 100.0).toFloat().coerceIn(0.12f, 1f)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "${point.accuracy.toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((72.dp * fraction))
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
