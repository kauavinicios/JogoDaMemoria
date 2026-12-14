package com.kaua.jogodamemoria.domain.game

import android.content.Context
import android.os.SystemClock
import android.provider.Settings

interface TimeProvider {
    fun elapsedRealtimeMs(): Long
    fun wallClockMs(): Long
    fun bootCount(): Int
}

class AndroidTimeProvider(
    context: Context,
) : TimeProvider {
    private val appContext = context.applicationContext

    private val cachedBootCount: Int by lazy {
        runCatching {
            Settings.Global.getInt(appContext.contentResolver, Settings.Global.BOOT_COUNT, -1)
        }.getOrDefault(-1)
    }

    override fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()

    override fun wallClockMs(): Long = System.currentTimeMillis()

    override fun bootCount(): Int = cachedBootCount
}

data class TimerSnapshot(
    val gameSessionId: String,
    val accumulatedActiveMs: Long,
    val activeSegmentStartElapsedMs: Long?,
    val activeSegmentStartWallClockMs: Long?,
    val bootCount: Int,
    val isRunning: Boolean,
    val isPaused: Boolean
)

interface TimerSnapshotStore {
    fun save(snapshot: TimerSnapshot)
    fun load(): TimerSnapshot?
    fun clear()
}

object InMemoryTimerSnapshotStore : TimerSnapshotStore {
    private var current: TimerSnapshot? = null

    override fun save(snapshot: TimerSnapshot) {
        current = snapshot
    }

    override fun load(): TimerSnapshot? = current

    override fun clear() {
        current = null
    }
}

class GameTimer(
    private val timeProvider: TimeProvider,
    private val snapshotStore: TimerSnapshotStore = InMemoryTimerSnapshotStore
) {
    private var gameSessionId: String = ""
    private var accumulatedActiveMs: Long = 0L
    private var activeSegmentStartElapsedMs: Long? = null
    private var activeSegmentStartWallClockMs: Long? = null
    private var activeBootCount: Int = -1
    private var running: Boolean = false
    private var paused: Boolean = false

    val isRunning: Boolean
        get() = running

    val isPaused: Boolean
        get() = paused

    fun start(sessionId: String) {
        val nowElapsed = timeProvider.elapsedRealtimeMs()
        val nowWall = timeProvider.wallClockMs()
        val boot = timeProvider.bootCount()

        gameSessionId = sessionId
        accumulatedActiveMs = 0L
        activeSegmentStartElapsedMs = nowElapsed
        activeSegmentStartWallClockMs = nowWall
        activeBootCount = boot
        running = true
        paused = false

        persistSnapshot()
    }

    fun pause() {
        if (!running || paused) return
        accumulatedActiveMs = currentElapsedMs()
        activeSegmentStartElapsedMs = null
        activeSegmentStartWallClockMs = null
        paused = true

        persistSnapshot()
    }

    fun resume() {
        if (!running || !paused) return
        activeSegmentStartElapsedMs = timeProvider.elapsedRealtimeMs()
        activeSegmentStartWallClockMs = timeProvider.wallClockMs()
        activeBootCount = timeProvider.bootCount()
        paused = false

        persistSnapshot()
    }

    fun stop(): Long {
        val finalElapsed = currentElapsedMs()
        running = false
        paused = false
        activeSegmentStartElapsedMs = null
        activeSegmentStartWallClockMs = null
        snapshotStore.clear()
        return finalElapsed
    }

    fun reset() {
        gameSessionId = ""
        accumulatedActiveMs = 0L
        activeSegmentStartElapsedMs = null
        activeSegmentStartWallClockMs = null
        activeBootCount = -1
        running = false
        paused = false
        snapshotStore.clear()
    }

    fun reconcile(expectedSessionId: String? = null): Boolean {
        val snapshot = snapshotStore.load() ?: return false
        if (expectedSessionId != null && snapshot.gameSessionId != expectedSessionId) {
            return false
        }

        gameSessionId = snapshot.gameSessionId
        accumulatedActiveMs = snapshot.accumulatedActiveMs.coerceAtLeast(0L)
        running = snapshot.isRunning
        paused = snapshot.isPaused

        if (!snapshot.isRunning || snapshot.isPaused) {
            activeSegmentStartElapsedMs = null
            activeSegmentStartWallClockMs = null
            activeBootCount = snapshot.bootCount
            return true
        }

        val nowElapsed = timeProvider.elapsedRealtimeMs()
        val nowWall = timeProvider.wallClockMs()
        val currentBoot = timeProvider.bootCount()

        val sameBoot = snapshot.bootCount >= 0 &&
            currentBoot >= 0 &&
            snapshot.bootCount == currentBoot
        val startElapsed = snapshot.activeSegmentStartElapsedMs
        val canUseElapsed = startElapsed != null &&
            nowElapsed >= startElapsed &&
            (sameBoot || (snapshot.bootCount < 0 && currentBoot < 0))

        if (canUseElapsed) {
            activeSegmentStartElapsedMs = startElapsed
            activeSegmentStartWallClockMs = snapshot.activeSegmentStartWallClockMs
            activeBootCount = currentBoot
        } else {
            val wallDelta = snapshot.activeSegmentStartWallClockMs
                ?.let { startWall -> (nowWall - startWall).coerceAtLeast(0L) }
                ?: 0L
            accumulatedActiveMs += wallDelta
            activeSegmentStartElapsedMs = nowElapsed
            activeSegmentStartWallClockMs = nowWall
            activeBootCount = currentBoot
            persistSnapshot()
        }

        return true
    }

    fun currentElapsedMs(): Long {
        if (!running) return accumulatedActiveMs
        if (paused) return accumulatedActiveMs
        val start = activeSegmentStartElapsedMs ?: return accumulatedActiveMs
        val delta = (timeProvider.elapsedRealtimeMs() - start).coerceAtLeast(0L)
        return accumulatedActiveMs + delta
    }

    fun currentElapsedSeconds(): Long = currentElapsedMs() / 1000L

    private fun persistSnapshot() {
        if (gameSessionId.isBlank()) return
        snapshotStore.save(
            TimerSnapshot(
                gameSessionId = gameSessionId,
                accumulatedActiveMs = accumulatedActiveMs,
                activeSegmentStartElapsedMs = activeSegmentStartElapsedMs,
                activeSegmentStartWallClockMs = activeSegmentStartWallClockMs,
                bootCount = activeBootCount,
                isRunning = running,
                isPaused = paused
            )
        )
    }
}
