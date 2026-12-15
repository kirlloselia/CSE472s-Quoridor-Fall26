package com.quoridor.experiments;

import com.quoridor.model.PlayerId;

/**
 * Summary metrics for a single AI-vs-AI match.
 */
public record MatchResult(
        String p1Name,
        String p2Name,
        PlayerId winner,
        int totalPlies,
        double p1AvgTimeMs,
        double p2AvgTimeMs,
        double p1AvgDepth,
        double p2AvgDepth,
        double p1AvgNodes,
        double p2AvgNodes) {

    public boolean isDraw() {
        return winner == null;
    }
}
