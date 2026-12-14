package com.kaua.jogodamemoria.data.local.preferences

import android.content.Context
import androidx.core.content.edit
import com.kaua.jogodamemoria.domain.game.TimerSnapshot
import com.kaua.jogodamemoria.domain.game.TimerSnapshotStore

class SharedPreferencesTimerSnapshotStore(
    context: Context
) : TimerSnapshotStore {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun save(snapshot: TimerSnapshot) {
        prefs.edit {
            putString(KEY_SESSION_ID, snapshot.gameSessionId)
            putLong(KEY_ACCUMULATED_MS, snapshot.accumulatedActiveMs)
            putLong(KEY_START_ELAPSED_MS, snapshot.activeSegmentStartElapsedMs ?: NO_VALUE)
            putLong(KEY_START_WALL_MS, snapshot.activeSegmentStartWallClockMs ?: NO_VALUE)
            putInt(KEY_BOOT_COUNT, snapshot.bootCount)
            putBoolean(KEY_IS_RUNNING, snapshot.isRunning)
            putBoolean(KEY_IS_PAUSED, snapshot.isPaused)
        }
    }

    override fun load(): TimerSnapshot? {
        val sessionId = prefs.getString(KEY_SESSION_ID, null) ?: return null
        val startElapsedRaw = prefs.getLong(KEY_START_ELAPSED_MS, NO_VALUE)
        val startWallRaw = prefs.getLong(KEY_START_WALL_MS, NO_VALUE)
        return TimerSnapshot(
            gameSessionId = sessionId,
            accumulatedActiveMs = prefs.getLong(KEY_ACCUMULATED_MS, 0L),
            activeSegmentStartElapsedMs = startElapsedRaw.takeIf { it != NO_VALUE },
            activeSegmentStartWallClockMs = startWallRaw.takeIf { it != NO_VALUE },
            bootCount = prefs.getInt(KEY_BOOT_COUNT, -1),
            isRunning = prefs.getBoolean(KEY_IS_RUNNING, false),
            isPaused = prefs.getBoolean(KEY_IS_PAUSED, false)
        )
    }

    override fun clear() {
        prefs.edit { clear() }
    }

    private companion object {
        const val PREFS_NAME = "memory_game_timer_snapshot"
        const val KEY_SESSION_ID = "session_id"
        const val KEY_ACCUMULATED_MS = "accumulated_ms"
        const val KEY_START_ELAPSED_MS = "start_elapsed_ms"
        const val KEY_START_WALL_MS = "start_wall_ms"
        const val KEY_BOOT_COUNT = "boot_count"
        const val KEY_IS_RUNNING = "is_running"
        const val KEY_IS_PAUSED = "is_paused"
        const val NO_VALUE = -1L
    }
}
