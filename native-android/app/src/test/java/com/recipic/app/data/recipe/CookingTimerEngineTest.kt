package com.recipic.app.data.recipe

import org.junit.Assert.assertEquals
import org.junit.Test

class CookingTimerEngineTest {

    @Test
    fun startPauseResumeResetAndWallClockSyncAcrossRestart() {
        val t0 = 1_700_000_000_000L
        val created = CookingTimerEngine.createForStep(
            recipeId = "recipe-1",
            recipeTitle = "Chicken Adobo",
            stepIndex = 0,
            stepTitle = "Marinate",
            durationMinutes = 10,
            nowMs = t0,
        )
        assertEquals(600, created.remainingSec)
        assertEquals(TimerPhase.IDLE, created.phase)

        val running = CookingTimerEngine.startOrResume(created, nowMs = t0)
        assertEquals(TimerPhase.RUNNING, running.phase)
        assertEquals(t0 + 600_000L, running.endTimestampMs)

        // Simulate 45 seconds passing in background / app restart
        val syncedAfter45s = CookingTimerEngine.syncWithClock(running, nowMs = t0 + 45_000L)
        assertEquals(TimerPhase.RUNNING, syncedAfter45s.phase)
        assertEquals(555, syncedAfter45s.remainingSec)

        // Pause at t0 + 45s
        val paused = CookingTimerEngine.pause(syncedAfter45s, nowMs = t0 + 45_000L)
        assertEquals(TimerPhase.PAUSED, paused.phase)
        assertEquals(555, paused.remainingSec)
        assertEquals(0L, paused.endTimestampMs)

        // Verify a paused timer NEVER ticks down or falsely completes even hours later
        val pausedHoursLater = CookingTimerEngine.syncWithClock(paused, nowMs = t0 + 7_200_000L)
        assertEquals(TimerPhase.PAUSED, pausedHoursLater.phase)
        assertEquals(555, pausedHoursLater.remainingSec)

        // Resume at t1 and let it expire
        val t1 = t0 + 100_000L
        val resumed = CookingTimerEngine.startOrResume(paused, nowMs = t1)
        assertEquals(TimerPhase.RUNNING, resumed.phase)
        assertEquals(t1 + 555_000L, resumed.endTimestampMs)

        val completed = CookingTimerEngine.syncWithClock(resumed, nowMs = t1 + 556_000L)
        assertEquals(TimerPhase.COMPLETED, completed.phase)
        assertEquals(0, completed.remainingSec)

        // Reset restores original total duration
        val reset = CookingTimerEngine.reset(completed, nowMs = t1 + 560_000L)
        assertEquals(TimerPhase.IDLE, reset.phase)
        assertEquals(600, reset.remainingSec)
    }

    @Test
    fun manualAdjustmentAndFormattingWorkCorrectly() {
        val base = CookingTimerEngine.createForStep("r1", "Adobo", 0, "Simmer", 2, nowMs = 1000L)
        val plus = CookingTimerEngine.adjustDurationSeconds(base, 60, nowMs = 2000L)
        assertEquals(180, plus.remainingSec)
        assertEquals("03:00", CookingTimerEngine.formatMmSs(plus.remainingSec))

        val minus = CookingTimerEngine.adjustDurationSeconds(plus, -170, nowMs = 3000L)
        assertEquals(10, minus.remainingSec) // Clamped safely at minimum 10s
        assertEquals("00:10", CookingTimerEngine.formatMmSs(minus.remainingSec))
        assertEquals("1:05:00", CookingTimerEngine.formatMmSs(3900))
    }
}
