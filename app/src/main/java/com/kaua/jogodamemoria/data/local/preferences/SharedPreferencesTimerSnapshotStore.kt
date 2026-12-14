package com.kaua.jogodamemoria.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.kaua.jogodamemoria.domain.game.TimerSnapshot
import com.kaua.jogodamemoria.domain.game.TimerSnapshotStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SharedPreferencesTimerSnapshotStore(
    context: Context,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TimerSnapshotStore {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences by lazy {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    private val exceptionHandler = CoroutineExceptionHandler { _, _ -> }
    private val ioScope = CoroutineScope(SupervisorJob() + ioDispatcher + exceptionHandler)
    private val ioMutex = Mutex()

    @Volatile
    private var cachedSnapshot: TimerSnapshot? = null

    @Volatile
    private var isPreloaded: Boolean = false

    @Volatile
    private var hasLocalMutation: Boolean = false

    init {
        ioScope.launch {
            ioMutex.withLock {
                if (!isPreloaded && !hasLocalMutation) {
                    cachedSnapshot = runCatching { readFromDisk() }.getOrNull()
                }
                isPreloaded = true
            }
        }
    }

    override fun save(snapshot: TimerSnapshot) {
        hasLocalMutation = true
        cachedSnapshot = snapshot
        ioScope.launch {
            ioMutex.withLock {
                runCatching {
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
                isPreloaded = true
            }
        }
    }

    override fun load(): TimerSnapshot? = cachedSnapshot

    override fun clear() {
        hasLocalMutation = true
        cachedSnapshot = null
        ioScope.launch {
            ioMutex.withLock {
                runCatching {
                    prefs.edit { clear() }
                }
                isPreloaded = true
            }
        }
    }

    private fun readFromDisk(): TimerSnapshot? {
        val sessionId = prefs.getString(KEY_SESSION_ID, null) ?: return null
        val startElapsedRaw = prefs.getLong(KEY_START_ELAPSED_MS, NO_VALUE)
        val startWallRaw = prefs.getLong(KEY_START_WALL_MS, NO_VALUE)
        return TimerSnapshot(
            gameSessionId = sessionId,
            accumulatedActiveMs = prefs.getLong(KEY_ACCUMULATED_MS, 0L).coerceAtLeast(0L),
            activeSegmentStartElapsedMs = startElapsedRaw.takeIf { it != NO_VALUE },
            activeSegmentStartWallClockMs = startWallRaw.takeIf { it != NO_VALUE },
            bootCount = prefs.getInt(KEY_BOOT_COUNT, -1),
            isRunning = prefs.getBoolean(KEY_IS_RUNNING, false),
            isPaused = prefs.getBoolean(KEY_IS_PAUSED, false),
        )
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
