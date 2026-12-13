package com.recipic.app.data.recipe

import java.util.Locale
import kotlin.math.ceil

enum class TimerPhase {
    IDLE,
    RUNNING,
    PAUSED,
    COMPLETED,
}

data class CookingTimerSnapshot(
    val recipeId: String = "",
    val recipeTitle: String = "",
    val stepIndex: Int = 0,
    val stepTitle: String = "",
    val totalDurationSec: Int = 600,
    val remainingSec: Int = 600,
    val phase: TimerPhase = TimerPhase.IDLE,
    val endTimestampMs: Long = 0L,
    val lastUpdatedMs: Long = 0L,
    val completionAlertShown: Boolean = false,
)

/**
 * Pure JVM-testable wall-clock timer engine.
 * Reconstructs exact remaining time from [endTimestampMs] so navigation, Activity recreation,
 * and application restarts never lose countdown accuracy and never falsely complete while paused.
 */
object CookingTimerEngine {

    fun createForStep(
        recipeId: String,
        recipeTitle: String,
        stepIndex: Int,
        stepTitle: String,
        durationMinutes: Int?,
        nowMs: Long = System.currentTimeMillis(),
    ): CookingTimerSnapshot {
        val totalSec = ((durationMinutes ?: 5).coerceIn(1, 360)) * 60
        return CookingTimerSnapshot(
            recipeId = recipeId,
            recipeTitle = recipeTitle,
            stepIndex = stepIndex,
            stepTitle = stepTitle,
            totalDurationSec = totalSec,
            remainingSec = totalSec,
            phase = TimerPhase.IDLE,
            endTimestampMs = 0L,
            lastUpdatedMs = nowMs,
            completionAlertShown = false,
        )
    }

    fun startOrResume(
        current: CookingTimerSnapshot,
        nowMs: Long = System.currentTimeMillis(),
    ): CookingTimerSnapshot {
        if (current.phase == TimerPhase.RUNNING) return syncWithClock(current, nowMs)
        val baseRemaining = when (current.phase) {
            TimerPhase.COMPLETED -> current.totalDurationSec.coerceAtLeast(1)
            else -> current.remainingSec.coerceAtLeast(1)
        }
        return current.copy(
            remainingSec = baseRemaining,
            phase = TimerPhase.RUNNING,
            endTimestampMs = nowMs + (baseRemaining * 1000L),
            lastUpdatedMs = nowMs,
            completionAlertShown = false,
        )
    }

    fun pause(
        current: CookingTimerSnapshot,
        nowMs: Long = System.currentTimeMillis(),
    ): CookingTimerSnapshot {
        if (current.phase != TimerPhase.RUNNING) return current
        val synced = syncWithClock(current, nowMs)
        if (synced.phase == TimerPhase.COMPLETED) return synced
        return synced.copy(
            phase = TimerPhase.PAUSED,
            endTimestampMs = 0L,
            lastUpdatedMs = nowMs,
        )
    }

    fun reset(
        current: CookingTimerSnapshot,
        nowMs: Long = System.currentTimeMillis(),
    ): CookingTimerSnapshot = current.copy(
        remainingSec = current.totalDurationSec.coerceAtLeast(60),
        phase = TimerPhase.IDLE,
        endTimestampMs = 0L,
        lastUpdatedMs = nowMs,
        completionAlertShown = false,
    )

    fun adjustDurationSeconds(
        current: CookingTimerSnapshot,
        deltaSec: Int,
        nowMs: Long = System.currentTimeMillis(),
    ): CookingTimerSnapshot {
        if (current.phase == TimerPhase.RUNNING) return current
        val newRemaining = (current.remainingSec + deltaSec).coerceIn(10, 360 * 60)
        val newTotal = if (current.phase == TimerPhase.IDLE || newRemaining > current.totalDurationSec) {
            newRemaining
        } else {
            current.totalDurationSec
        }
        return current.copy(
            totalDurationSec = newTotal,
            remainingSec = newRemaining,
            phase = if (current.phase == TimerPhase.COMPLETED) TimerPhase.IDLE else current.phase,
            endTimestampMs = 0L,
            lastUpdatedMs = nowMs,
            completionAlertShown = false,
        )
    }

    /**
     * Recomputes remaining seconds from [endTimestampMs] when RUNNING.
     * Paused and Idle timers NEVER decrease or falsely transition to COMPLETED.
     */
    fun syncWithClock(
        current: CookingTimerSnapshot,
        nowMs: Long = System.currentTimeMillis(),
    ): CookingTimerSnapshot {
        if (current.phase != TimerPhase.RUNNING || current.endTimestampMs <= 0L) {
            return current
        }
        val diffMs = current.endTimestampMs - nowMs
        return if (diffMs <= 0L) {
            current.copy(
                remainingSec = 0,
                phase = TimerPhase.COMPLETED,
                endTimestampMs = 0L,
                lastUpdatedMs = nowMs,
            )
        } else {
            val remaining = ceil(diffMs / 1000.0).toInt().coerceAtLeast(1)
            current.copy(
                remainingSec = remaining,
                lastUpdatedMs = nowMs,
            )
        }
    }

    fun formatMmSs(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }
}
