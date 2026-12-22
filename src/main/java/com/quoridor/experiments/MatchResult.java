package com.quoridor.experiments;

import com.quoridor.model.PlayerId;

/**
 * Summary metrics for a single AI-vs-AI match.
 * @author Mark
 */
public record MatchResult(
        String p1Name, String p2Name, PlayerId winner, int totalPlies,
        double p1AvgDepth, double p2AvgDepth, long p1MaxTimeMs, long p2MaxTimeMs) {
    public boolean isDraw() {
        return winner == null;
    }
}
