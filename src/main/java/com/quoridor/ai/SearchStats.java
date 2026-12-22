package com.quoridor.ai;

/**
 * Immutable telemetry snapshot for a single AI move search.
 * Used by {@code HudPanel} and the experiment runner.
 *
 * @author George
 */
public record SearchStats(
        long nodesVisited,
        int depthReached,
        long timeElapsedMs,
        long alphaBetaCutoffs,
        long transpositionHits) {

    public static SearchStats empty() {
        return new SearchStats(0L, 0, 0L, 0L, 0L);
    }

    public static SearchStats simple(long nodesVisited, int depthReached, long timeElapsedMs) {
        return new SearchStats(nodesVisited, depthReached, timeElapsedMs, 0L, 0L);
    }
}
