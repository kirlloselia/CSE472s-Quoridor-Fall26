package com.quoridor.experiments;

/**
 * Section 3.4 Evaluation Function Experiment: constructs a concrete board position
 * and demonstrates that changing a weight in {@code EvaluationWeights} changes the AI's chosen move.
 * <p>
 * Assigned to: <b>Ahmed</b> &amp; <b>George</b>
 */
public class WeightSensitivityExperiment {

    public void run(CsvExporter exporter) {
        // TODO(Ahmed):
        //  1. Build a mid-game GameState where wall placement vs pawn advance is a close trade-off.
        //  2. Evaluate with MinimaxAI / HardAI using Weight Set A (e.g., high wallDiffWeight)
        //     and Weight Set B (e.g., low wallDiffWeight, high pathDiffWeight).
        //  3. Print both chosen moves and HeuristicEvaluator.explainEvaluation(...) breakdowns,
        //     and export to experiments_output/weight_sensitivity.csv.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement WeightSensitivityExperiment.run");
    }
}
