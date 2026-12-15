package com.quoridor.experiments;

import com.quoridor.model.GameState;

import java.util.List;

/**
 * Section 3.5 Pruning Experiment: compares average nodes searched per move with and without
 * Alpha-Beta pruning at the exact same fixed depth across {@code >= 20} board positions.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public class PruningBenchmark {

    public static final int MIN_POSITIONS = 20;

    /**
     * Generates {@code count} diverse opening/midgame/endgame 9x9 positions.
     */
    public List<GameState> generateSamplePositions(int count) {
        // TODO(Ahmed): Play seeded semi-random/greedy plies (e.g., 4, 10, 18, 26 plies)
        //  to capture diverse non-terminal positions across game phases.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement PruningBenchmark.generateSamplePositions");
    }

    /**
     * Runs {@code MinimaxAI(depth)} and {@code HardAI.fixedDepthAlphaBeta(depth, ...)}
     * on every position and exports node counts &amp; percentage reduction to CSV.
     */
    public void run(int depth, int positionCount, CsvExporter exporter) {
        // TODO(Ahmed): Compare nodesVisited per position, compute averages & % savings,
        //  print summary table, and export to experiments_output/pruning_comparison.csv.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement PruningBenchmark.run");
    }
}
