package com.kaua.jogodamemoria.feature.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kaua.jogodamemoria.core.theme.JogoDaMemoriaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    difficultyId: String,
    deckId: String,
    onGameFinished: (moves: Int, elapsedSeconds: Long, totalPairs: Int, accuracyPercent: Int) -> Unit,
    onAbandonGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Partida ($deckId)") },
                navigationIcon = {
                    IconButton(onClick = onAbandonGame) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Abandonar partida"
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
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tabuleiro em preparação",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Dificuldade: $difficultyId • Tema: $deckId",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
            Button(
                onClick = { onGameFinished(10, 32L, 8, 80) },
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Simular Conclusão (Etapa 1)")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GameScreenPreview() {
    JogoDaMemoriaTheme {
        GameScreen(
            difficultyId = "MEDIUM",
            deckId = "animals",
            onGameFinished = { _, _, _, _ -> },
            onAbandonGame = {}
        )
    }
}
