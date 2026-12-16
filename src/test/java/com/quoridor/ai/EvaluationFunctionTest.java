package com.quoridor.ai;

import com.quoridor.ai.eval.EvaluationWeights;
import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link EvaluationWeights} and {@link HeuristicEvaluator}.
 * @author George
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
    @DisplayName("Shorter path and terminal win yield strictly higher heuristic score")
    void pathAndWallAdvantageScoredHigher() {
        HeuristicEvaluator evaluator = new HeuristicEvaluator();
        GameState initial = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        GameState closer = initial.copy().applyMove(Move.pawnMove(new Position(7, 4)));

        assertTrue(evaluator.evaluate(closer, PlayerId.P1) > evaluator.evaluate(initial, PlayerId.P1));

        GameState winState = initial.copy();
        winState.getPlayer(PlayerId.P1).moveTo(new Position(1, 4));
        winState.applyMove(Move.pawnMove(new Position(0, 4)));
        assertTrue(winState.isTerminal());
        assertTrue(evaluator.evaluate(winState, PlayerId.P1) > 90_000.0);
        assertTrue(evaluator.evaluate(winState, PlayerId.P2) < -90_000.0);
    }

    @Test
    @DisplayName("Zero-sum symmetry on initial 9x9 position")
    void symmetricPositionEvaluation() {
        HeuristicEvaluator evaluator = new HeuristicEvaluator();
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        assertEquals(0.0, evaluator.evaluate(state, PlayerId.P1), 1e-6);
        assertEquals(0.0, evaluator.evaluate(state, PlayerId.P2), 1e-6);
    }
}
