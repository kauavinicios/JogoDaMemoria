package com.kaua.jogodamemoria.domain.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeTimeProvider(
    var elapsedMs: Long = 10_000L,
    var wallMs: Long = 1_700_000_000_000L,
    var boot: Int = 1
) : TimeProvider {
    override fun elapsedRealtimeMs(): Long = elapsedMs
    override fun wallClockMs(): Long = wallMs
    override fun bootCount(): Int = boot
}

private class FakeSnapshotStore : TimerSnapshotStore {
    var snapshot: TimerSnapshot? = null

    override fun save(snapshot: TimerSnapshot) {
        this.snapshot = snapshot
    }

    override fun load(): TimerSnapshot? = snapshot

    override fun clear() {
        snapshot = null
    }
}

class GameTimerTest {

    @Test
    fun `timer continues counting across background time and pauses only on manual pause`() {
        val time = FakeTimeProvider()
        val store = FakeSnapshotStore()
        val timer = GameTimer(time, store)

        timer.start("session-1")
        // 15 seconds pass (including while app is minimized / screen locked)
        time.elapsedMs += 15_000L
        time.wallMs += 15_000L
        assertEquals(15L, timer.currentElapsedSeconds())

        // Manual pause stops counting
        timer.pause()
        assertTrue(timer.isPaused)
        time.elapsedMs += 30_000L
        time.wallMs += 30_000L
        assertEquals(15L, timer.currentElapsedSeconds())

        // Resume continues from frozen elapsed time
        timer.resume()
        assertFalse(timer.isPaused)
        time.elapsedMs += 5_000L
        time.wallMs += 5_000L
        assertEquals(20L, timer.currentElapsedSeconds())
    }

    @Test
    fun `timer reconciles after process recreation in same boot`() {
        val time = FakeTimeProvider(elapsedMs = 50_000L, wallMs = 1_700_000_000_000L, boot = 3)
        val store = FakeSnapshotStore()

        val originalTimer = GameTimer(time, store)
        originalTimer.start("session-2")
        time.elapsedMs += 12_000L
        time.wallMs += 12_000L

        // App process is killed and recreated 2 hours later (clock changed backward should not break elapsedRealtime)
        time.elapsedMs += 7_200_000L
        time.wallMs -= 3_600_000L

        val restoredTimer = GameTimer(time, store)
        assertTrue(restoredTimer.reconcile("session-2"))
        assertEquals(7_212L, restoredTimer.currentElapsedSeconds())
    }

    @Test
    fun `timer reconciles after device reboot using protected wall clock delta`() {
        val time = FakeTimeProvider(elapsedMs = 100_000L, wallMs = 1_700_000_000_000L, boot = 3)
        val store = FakeSnapshotStore()

        val originalTimer = GameTimer(time, store)
        originalTimer.start("session-3")
        time.elapsedMs += 10_000L
        time.wallMs += 10_000L
        originalTimer.pause()
        originalTimer.resume()

        // Device reboots: bootCount increments, elapsedRealtime resets, 60s passed on wall clock
        time.boot = 4
        time.elapsedMs = 5_000L
        time.wallMs += 60_000L

        val restoredTimer = GameTimer(time, store)
        assertTrue(restoredTimer.reconcile("session-3"))
        assertEquals(70L, restoredTimer.currentElapsedSeconds())

        // If wall clock moved backwards across reboot, delta is clamped to 0 (no negative time)
        time.boot = 5
        time.elapsedMs = 2_000L
        time.wallMs -= 500_000L
        val afterClockTamper = GameTimer(time, store)
        assertTrue(afterClockTamper.reconcile("session-3"))
        assertEquals(70L, afterClockTamper.currentElapsedSeconds())
    }

    @Test
    fun `stop clears snapshot and freezes final elapsed time`() {
        val time = FakeTimeProvider()
        val store = FakeSnapshotStore()
        val timer = GameTimer(time, store)

        timer.start("session-4")
        time.elapsedMs += 18_500L

        val finalMs = timer.stop()
        assertEquals(18_500L, finalMs)
        assertFalse(timer.isRunning)
        assertEquals(null, store.load())
    }
}
