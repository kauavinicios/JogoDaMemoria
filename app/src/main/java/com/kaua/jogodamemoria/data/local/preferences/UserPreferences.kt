package com.kaua.jogodamemoria.data.local.preferences

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("SYSTEM", "Automático (Sistema)"),
    LIGHT("LIGHT", "Claro"),
    DARK("DARK", "Escuro");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val lastSelectedDeckId: String = "animals",
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0
)
