package com.kaua.jogodamemoria.feature.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kaua.jogodamemoria.core.util.TimeFormatter

@Composable
fun PauseDialog(
    elapsedSeconds: Long,
    moves: Int,
    matchedPairs: Int,
    totalPairs: Int,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onAbandon: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        title = {
            Text(
                text = "Partida Pausada",
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "O cronômetro está suspenso enquanto a pausa estiver ativa.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Tempo: ${TimeFormatter.formatSeconds(elapsedSeconds)} • " +
                        "Pares: $matchedPairs/$totalPairs • Movimentos: $moves",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = onResume,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Continuar")
                }
                OutlinedButton(
                    onClick = onRestart,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Reiniciar Partida")
                }
                TextButton(
                    onClick = onAbandon,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Abandonar Partida",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {}
    )
}
