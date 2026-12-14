package com.kaua.jogodamemoria.feature.game

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kaua.jogodamemoria.domain.model.BoardCard

@Composable
fun MemoryCardItem(
    card: BoardCard,
    positionNumber: Int,
    isBoardObscured: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showFront = card.isFaceUp && !isBoardObscured
    val rotation by animateFloatAsState(
        targetValue = if (showFront) 180f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "cardRotation"
    )
    val scale by animateFloatAsState(
        targetValue = when {
            card.isMatched && !isBoardObscured -> 0.96f
            showFront -> 1.03f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardScale"
    )
    val density = LocalDensity.current.density
    val isFrontVisible = rotation > 90f

    val borderColor by animateColorAsState(
        targetValue = when {
            card.isMatched && !isBoardObscured -> MaterialTheme.colorScheme.secondary
            isFrontVisible -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        },
        label = "cardBorder"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            card.isMatched && !isBoardObscured ->
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            isFrontVisible -> MaterialTheme.colorScheme.surface
            else -> MaterialTheme.colorScheme.primary
        },
        label = "cardBackground"
    )

    val accessibilityText = when {
        isBoardObscured -> "Carta oculta durante a pausa, posição $positionNumber"
        card.isMatched -> "Par encontrado: ${card.name}, posição $positionNumber"
        card.isRevealed -> "Carta revelada: ${card.name}, posição $positionNumber"
        else -> "Carta fechada, posição $positionNumber. Toque para virar."
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(width = if (card.isMatched) 2.5.dp else 1.5.dp, color = borderColor),
        shadowElevation = if (card.isMatched) 1.dp else 4.dp,
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                scaleX = scale
                scaleY = scale
                cameraDistance = 12f * density
            }
            .semantics { contentDescription = accessibilityText }
            .clickable(
                enabled = !isBoardObscured && !card.isFaceUp,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        if (isFrontVisible) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .alpha(if (card.isMatched) 0.85f else 1f)
                    .padding(8.dp)
            ) {
                Image(
                    painter = painterResource(id = card.imageResource),
                    contentDescription = card.description,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.82f)
                            )
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Rounded.QuestionMark,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
