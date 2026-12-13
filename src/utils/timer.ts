import { CookingTimerState } from '@/types';

export function createIdleTimerState(
  durationMinutes = 10,
  recipeId: string | null = null,
  stepIndex = 0
): CookingTimerState {
  const clampedSecs = Math.max(60, Math.min(180 * 60, Math.round(durationMinutes) * 60));
  return {
    status: 'idle',
    durationSeconds: clampedSecs,
    remainingSeconds: clampedSecs,
    endTimestampMs: null,
    recipeId,
    stepIndex,
    completionNotified: false,
  };
}

/**
 * Wall-clock remaining seconds calculation (drift-free across background/foreground transitions).
 * Never returns a negative value.
 */
export function computeRemainingSeconds(endTimestampMs: number, nowMs: number): number {
  const diffMs = endTimestampMs - nowMs;
  if (diffMs <= 0) return 0;
  return Math.ceil(diffMs / 1000);
}

export function startTimerFromState(
  prev: CookingTimerState,
  nowMs: number = Date.now()
): CookingTimerState {
  const baseSeconds = prev.remainingSeconds > 0 ? prev.remainingSeconds : prev.durationSeconds;
  return {
    ...prev,
    status: 'running',
    remainingSeconds: baseSeconds,
    endTimestampMs: nowMs + baseSeconds * 1000,
    completionNotified: false,
  };
}

export function pauseTimerFromState(
  prev: CookingTimerState,
  nowMs: number = Date.now()
): CookingTimerState {
  if (prev.status !== 'running') return prev;
  const remaining =
    prev.endTimestampMs !== null
      ? computeRemainingSeconds(prev.endTimestampMs, nowMs)
      : prev.remainingSeconds;
  if (remaining <= 0) {
    return {
      ...prev,
      status: 'complete',
      remainingSeconds: 0,
      endTimestampMs: null,
    };
  }
  return {
    ...prev,
    status: 'paused',
    remainingSeconds: remaining,
    endTimestampMs: null,
  };
}

export function resetTimerFromState(prev: CookingTimerState): CookingTimerState {
  return {
    ...prev,
    status: 'idle',
    remainingSeconds: prev.durationSeconds,
    endTimestampMs: null,
    completionNotified: false,
  };
}

/**
 * Reconciles a running timer against current wall-clock time (used on interval tick and
 * when the app resumes from background). Returns `justCompleted = true` strictly once.
 */
export function syncTimerWithClock(
  prev: CookingTimerState,
  nowMs: number = Date.now()
): { next: CookingTimerState; justCompleted: boolean } {
  if (prev.status !== 'running' || prev.endTimestampMs === null) {
    return { next: prev, justCompleted: false };
  }
  const remaining = computeRemainingSeconds(prev.endTimestampMs, nowMs);
  if (remaining <= 0) {
    const justCompleted = !prev.completionNotified;
    return {
      next: {
        ...prev,
        status: 'complete',
        remainingSeconds: 0,
        endTimestampMs: null,
        completionNotified: true,
      },
      justCompleted,
    };
  }
  if (remaining === prev.remainingSeconds) {
    return { next: prev, justCompleted: false };
  }
  return {
    next: {
      ...prev,
      remainingSeconds: remaining,
    },
    justCompleted: false,
  };
}
