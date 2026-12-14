package com.kaua.jogodamemoria.domain.model

import androidx.annotation.DrawableRes

data class BoardCard(
    val uniqueId: Int,
    val definitionId: String,
    val name: String,
    @param:DrawableRes val imageResource: Int,
    val description: String,
    val isRevealed: Boolean = false,
    val isMatched: Boolean = false
) {
    val isFaceUp: Boolean
        get() = isRevealed || isMatched
}
