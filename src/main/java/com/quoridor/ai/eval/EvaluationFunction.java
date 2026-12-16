package com.quoridor.ai.eval;

import com.quoridor.model.GameState;
import com.quoridor.model.PlayerId;

/**
 * Heuristic board evaluation contract for search-based AI agents.
 *
 * @author George
 */
public interface EvaluationFunction {

    /**
     * Scores {@code state} from {@code maximizingPlayer}'s perspective.
     * Higher scores are better for {@code maximizingPlayer}.
     */
    double evaluate(GameState state, PlayerId maximizingPlayer);
}
