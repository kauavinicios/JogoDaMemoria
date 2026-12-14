package com.kaua.jogodamemoria.feature.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kaua.jogodamemoria.core.theme.JogoDaMemoriaTheme
import com.kaua.jogodamemoria.core.util.TimeFormatter
import com.kaua.jogodamemoria.data.repository.LocalDeckRepository
import com.kaua.jogodamemoria.domain.achievements.AchievementManager
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameMode
import com.kaua.jogodamemoria.domain.model.GameOutcome

@Composable
fun ResultScreen(
    difficultyId: String,
    deckId: String,
    moves: Int,
    elapsedSeconds: Long,
    totalPairs: Int,
    accuracyPercent: Int,
    onPlayAgain: () -> Unit,
    onChangeThemeOrDifficulty: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
    gameModeId: String = GameMode.CLASSIC.id,
    outcome: GameOutcome = GameOutcome.VICTORY,
    unlockedAchievementIds: List<String> = emptyList(),
    onOpenAchievements: () -> Unit = {}
) {
    val difficulty = remember(difficultyId) { GameDifficulty.fromId(difficultyId) }
    val gameMode = remember(gameModeId) { GameMode.fromId(gameModeId) }
    val deckName = remember(deckId) {
        LocalDeckRepository().getDeckById(deckId)?.name ?: deckId
    }
    val unlockedAchievements = remember(unlockedAchievementIds) {
        unlockedAchievementIds.mapNotNull(AchievementManager::findById)
    }
    val isVictory = outcome == GameOutcome.VICTORY

    val badgeIcon = when (outcome) {
        GameOutcome.VICTORY -> Icons.Rounded.EmojiEvents
        GameOutcome.TIME_UP -> Icons.Rounded.TimerOff
        GameOutcome.ERROR_LIMIT -> Icons.Rounded.HeartBroken
    }
    val badgeContainerColor = if (isVictory) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val badgeTint = if (isVictory) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.error
    }
    val headlineText = when (outcome) {
        GameOutcome.VICTORY -> "Partida Concluída!"
        GameOutcome.TIME_UP -> "Tempo Esgotado!"
        GameOutcome.ERROR_LIMIT -> "Vidas Esgotadas!"
    }
    val subtitleText = when (outcome) {
        GameOutcome.VICTORY -> "Todos os pares foram encontrados."
        GameOutcome.TIME_UP -> "O cronômetro zerou antes de concluir o tabuleiro."
        GameOutcome.ERROR_LIMIT -> "Você atingiu o limite de erros do desafio de precisão."
    }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = badgeContainerColor,
                modifier = Modifier.size(80.dp)
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.padding(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = headlineText,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            if (isVictory && unlockedAchievements.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    onClick = onOpenAchievements,
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (unlockedAchievements.size == 1) {
                                    "Nova conquista desbloqueada!"
                                } else {
                                    "${unlockedAchievements.size} novas conquistas desbloqueadas!"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = unlockedAchievements.joinToString(" • ") { it.title },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ResultMetricRow(label = "Modo", value = gameMode.displayName)
                    ResultMetricRow(label = "Tema", value = deckName)
                    ResultMetricRow(
                        label = "Dificuldade",
                        value = GameDifficulty.formatLabel(difficulty, totalPairs)
                    )
                    HorizontalDivider()
                    ResultMetricRow(
                        label = "Tempo total",
                        value = TimeFormatter.formatSeconds(elapsedSeconds)
                    )
                    if (isVictory) {
                        ResultMetricRow(label = "Pares encontrados", value = "$totalPairs/$totalPairs")
                    }
                    ResultMetricRow(label = "Movimentos", value = moves.toString())
                    ResultMetricRow(label = "Precisão", value = "$accuracyPercent%")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onPlayAgain,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Jogar Novamente")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onChangeThemeOrDifficulty,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Trocar Tema ou Dificuldade")
            }

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(
                onClick = onBackToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Voltar ao Menu")
            }
        }
    }
}

@Composable
private fun ResultMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultScreenPreview() {
    JogoDaMemoriaTheme {
        ResultScreen(
            difficultyId = "MEDIUM",
            deckId = "animals",
            moves = 10,
            elapsedSeconds = 42L,
            totalPairs = 8,
            accuracyPercent = 80,
            gameModeId = GameMode.TIMED.id,
            outcome = GameOutcome.VICTORY,
            unlockedAchievementIds = listOf("first_win"),
            onPlayAgain = {},
            onChangeThemeOrDifficulty = {},
            onBackToHome = {}
        )
    }
}
