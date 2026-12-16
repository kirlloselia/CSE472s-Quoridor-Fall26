package com.quoridor.ai.eval;

/**
 * Tunable weights for {@link HeuristicEvaluator}.
 * Kept immutable so weight-sensitivity experiments can swap presets cleanly.
 *
 * @author George
 */
public record EvaluationWeights(
        double pathDiffWeight,
        double wallDiffWeight,
        double mobilityWeight,
        double progressWeight,
        double jumpBonusWeight) {

    /**
     * Tuned baseline weights that balance path tempo with wall conservation
     * so the AI advances steadily instead of spending all walls in the opening.
     */
    public static EvaluationWeights defaults() {
        return new EvaluationWeights(10.0, 6.0, 0.5, 2.0, 2.0);
    }

    public EvaluationWeights withPathDiffWeight(double newWeight) {
        return new EvaluationWeights(newWeight, wallDiffWeight, mobilityWeight, progressWeight, jumpBonusWeight);
    }

    public EvaluationWeights withWallDiffWeight(double newWeight) {
        return new EvaluationWeights(pathDiffWeight, newWeight, mobilityWeight, progressWeight, jumpBonusWeight);
    }
}
