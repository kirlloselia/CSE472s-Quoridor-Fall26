package com.quoridor.ai;

import com.quoridor.ai.eval.EvaluationWeights;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link EvaluationWeights} and {@code HeuristicEvaluator}.
 * <p>
 * Assigned to: <b>George</b>
 */
class EvaluationFunctionTest {

    @Test
    @DisplayName("EvaluationWeights immutable withers update only target weight")
    void weightsWithers() {
        EvaluationWeights base = EvaluationWeights.defaults();
        EvaluationWeights updated = base.withWallDiffWeight(9.0);
        assertEquals(9.0, updated.wallDiffWeight());
        assertEquals(base.pathDiffWeight(), updated.pathDiffWeight());
    }

    @Test
    @Disabled("TODO(George): Enable after implementing HeuristicEvaluator")
    @DisplayName("Shorter path and more walls yield strictly higher heuristic score")
    void pathAndWallAdvantageScoredHigher() {
        // TODO(George):
        //  1. Compare initial symmetric state (score ~ 0) vs state where P1 stepped closer to goal.
        //  2. Assert evaluate(closerState, P1) > evaluate(initialState, P1).
        //  3. Assert terminal win state returns near +WIN_SCORE and loss returns near -WIN_SCORE.
    }

    @Test
    @Disabled("TODO(George): Enable after implementing HeuristicEvaluator")
    @DisplayName("Zero-sum symmetry: evaluate(s, P1) approx -evaluate(s, P2) on symmetric position")
    void symmetricPositionEvaluation() {
        // TODO(George): On initial 9x9 board, assert Math.abs(evaluator.evaluate(state, P1)) < 1e-6.
    }
}
