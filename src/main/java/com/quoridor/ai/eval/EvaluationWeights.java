package com.quoridor.ai.eval;

/**
 * Tunable weights for {@link HeuristicEvaluator}.
 * Kept immutable so Section 3.4 weight-sensitivity experiments can swap presets cleanly.
 * <p>
 * Assigned to: <b>George</b>
 */
public record EvaluationWeights(
        double pathDiffWeight,
        double wallDiffWeight,
        double mobilityWeight,
        double progressWeight,
        double jumpBonusWeight) {

    /**
     * Baseline weights (George should tune and justify final values in Report Section 3.4).
     */
    public static EvaluationWeights defaults() {
        return new EvaluationWeights(10.0, 2.5, 0.5, 1.0, 1.5);
    }

    public EvaluationWeights withPathDiffWeight(double newWeight) {
        return new EvaluationWeights(newWeight, wallDiffWeight, mobilityWeight, progressWeight, jumpBonusWeight);
    }

    public EvaluationWeights withWallDiffWeight(double newWeight) {
        return new EvaluationWeights(pathDiffWeight, newWeight, mobilityWeight, progressWeight, jumpBonusWeight);
    }
}
