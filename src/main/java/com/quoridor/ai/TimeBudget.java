package com.quoridor.ai;

/**
 * Deadline timer enforcing the Hard AI's 2-second per-move time limit.
 *
 * @author George
 */
public final class TimeBudget {

    public static final long DEFAULT_HARD_AI_LIMIT_MS = 2000L;

    private final long timeLimitMs;
    private long startNanos;
    private long deadlineNanos;
    private boolean started;

    public TimeBudget(long timeLimitMs) {
        if (timeLimitMs <= 0) {
            throw new IllegalArgumentException("timeLimitMs must be > 0");
        }
        this.timeLimitMs = timeLimitMs;
    }

    public static TimeBudget twoSeconds() {
        return new TimeBudget(DEFAULT_HARD_AI_LIMIT_MS);
    }

    public void start() {
        this.startNanos = System.nanoTime();
        this.deadlineNanos = this.startNanos + timeLimitMs * 1_000_000L;
        this.started = true;
    }

    public boolean isExpired() {
        return started && System.nanoTime() >= deadlineNanos;
    }

    public long elapsedMs() {
        if (!started) {
            return 0L;
        }
        return (System.nanoTime() - startNanos) / 1_000_000L;
    }

    public long remainingMs() {
        if (!started) {
            return timeLimitMs;
        }
        return Math.max(0L, (deadlineNanos - System.nanoTime()) / 1_000_000L);
    }

    public long getTimeLimitMs() {
        return timeLimitMs;
    }
}
