package com.kaua.jogodamemoria.feature.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kaua.jogodamemoria.core.theme.JogoDaMemoriaTheme

@Composable
fun ResultScreen(
    difficultyId: String,
    deckId: String,
    moves: Int,
    elapsedSeconds: Long,
    totalPairs: Int,
    accuracyPercent: Int,
    onPlayAgain: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Partida Concluída!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tema: $deckId", style = MaterialTheme.typography.titleMedium)
                    Text("Dificuldade: $difficultyId", style = MaterialTheme.typography.bodyLarge)
                    Text("Pares: $totalPairs/$totalPairs", style = MaterialTheme.typography.bodyLarge)
                    Text("Movimentos: $moves", style = MaterialTheme.typography.bodyLarge)
                    Text("Tempo: ${elapsedSeconds}s", style = MaterialTheme.typography.bodyLarge)
                    Text("Precisão: $accuracyPercent%", style = MaterialTheme.typography.bodyLarge)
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

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onBackToHome,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Voltar ao Menu")
            }
        }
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
            elapsedSeconds = 32L,
            totalPairs = 8,
            accuracyPercent = 80,
            onPlayAgain = {},
            onBackToHome = {}
        )
    }
}
