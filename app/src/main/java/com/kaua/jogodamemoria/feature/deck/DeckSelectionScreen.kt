package com.kaua.jogodamemoria.feature.deck

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kaua.jogodamemoria.MemoryGameApplication
import com.kaua.jogodamemoria.core.theme.JogoDaMemoriaTheme
import com.kaua.jogodamemoria.data.repository.LocalDeckRepository
import com.kaua.jogodamemoria.domain.model.CardDeck
import com.kaua.jogodamemoria.domain.model.GameDifficulty
import com.kaua.jogodamemoria.domain.model.GameMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckSelectionScreen(
    difficultyId: String,
    totalPairs: Int,
    gameModeId: String,
    onSelectDeck: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as? MemoryGameApplication)?.appContainer
    val difficulty = remember(difficultyId) { GameDifficulty.fromId(difficultyId) }
    val gameMode = remember(gameModeId) { GameMode.fromId(gameModeId) }
    val resolvedPairs = remember(difficulty, totalPairs) {
        GameDifficulty.sanitizePairs(difficulty, totalPairs)
    }
    val decks = remember(appContainer) {
        appContainer?.deckRepository?.getAllDecks() ?: LocalDeckRepository().getAllDecks()
    }
    var selectedDeck by remember(decks) {
        mutableStateOf(decks.firstOrNull { it.isDefault } ?: decks.first())
    }
    val scope = rememberCoroutineScope()

    LaunchedEffect(appContainer, decks, resolvedPairs) {
        val lastDeckId = appContainer?.settingsRepository?.userPreferences?.first()?.lastSelectedDeckId
        if (!lastDeckId.isNullOrBlank()) {
            decks.firstOrNull { it.id == lastDeckId && it.supportsPairs(resolvedPairs) }?.let {
                selectedDeck = it
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Selecionar Tema") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${gameMode.displayName} • ${GameDifficulty.formatLabel(difficulty, resolvedPairs)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(decks, key = { it.id }) { deck ->
                        val isCompatible = deck.supportsPairs(resolvedPairs)
                        DeckOptionCard(
                            deck = deck,
                            isSelected = deck.id == selectedDeck.id,
                            isCompatible = isCompatible,
                            onClick = {
                                if (isCompatible) {
                                    selectedDeck = deck
                                }
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    scope.launch {
                        appContainer?.settingsRepository?.setLastSelectedDeckId(selectedDeck.id)
                    }
                    onSelectDeck(selectedDeck.id)
                },
                enabled = selectedDeck.supportsPairs(resolvedPairs),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "Iniciar com ${selectedDeck.name}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun DeckOptionCard(
    deck: CardDeck,
    isSelected: Boolean,
    isCompatible: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        onClick = onClick,
        enabled = isCompatible,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(64.dp)
            ) {
                Image(
                    painter = painterResource(id = deck.thumbnail),
                    contentDescription = "Capa do tema ${deck.name}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = deck.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isSelected) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "Selecionado",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = deck.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${deck.cardCount} cartas disponíveis",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeckSelectionScreenPreview() {
    JogoDaMemoriaTheme {
        DeckSelectionScreen(
            difficultyId = "MEDIUM",
            totalPairs = 8,
            gameModeId = GameMode.TIMED.id,
            onSelectDeck = {},
            onNavigateBack = {}
        )
    }
}
