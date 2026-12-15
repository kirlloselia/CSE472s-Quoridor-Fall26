package com.quoridor.ai;

import com.quoridor.ai.eval.EvaluationFunction;
import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.rules.MoveValidator;

import java.util.Objects;

/**
 * Medium AI: fixed-depth Minimax WITHOUT alpha-beta pruning (Section 3.3 & Section 3.5 Pruning baseline).
 * <p>
 * Assigned to: <b>George</b>
 */
public class MinimaxAI implements AIPlayer {

    public static final int DEFAULT_DEPTH = 3;

    private final int maxDepth;
    private final EvaluationFunction evaluator;
    private final MoveValidator moveValidator;
    private SearchStats lastStats = SearchStats.empty();

    public MinimaxAI() {
        this(DEFAULT_DEPTH, new HeuristicEvaluator(), new MoveValidator());
    }

    public MinimaxAI(int maxDepth, EvaluationFunction evaluator, MoveValidator moveValidator) {
        if (maxDepth < 1) {
            throw new IllegalArgumentException("maxDepth must be >= 1, got: " + maxDepth);
        }
        this.maxDepth = maxDepth;
        this.evaluator = Objects.requireNonNull(evaluator);
        this.moveValidator = Objects.requireNonNull(moveValidator);
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    @Override
    public Move chooseMove(GameState state) {
        // TODO(George): Implement plain Minimax (NO alpha-beta pruning so PruningBenchmark can compare fairly):
        //  1. Record start time and reset node counter.
        //  2. Generate legalMoves = moveValidator.getLegalMoves(state).
        //  3. For each move: apply to state.copy(), call recursive minimax(child, maxDepth - 1, false, maximizingPlayer).
        //  4. Also support 4-player Paranoid/MaxN turn handling if state.getAllPlayers().size() > 2
        //     (treat all non-maximizing players as minimizing nodes).
        //  5. Record SearchStats (nodesVisited, maxDepth, elapsedMs) and return bestMove.
        throw new UnsupportedOperationException("TODO(George): Implement MinimaxAI.chooseMove");
    }

    @Override
    public SearchStats getLastSearchStats() {
        return lastStats;
    }

    @Override
    public String getName() {
        return "MinimaxAI(d=" + maxDepth + ")";
    }

    @Override
    public AILevel getLevel() {
        return AILevel.MEDIUM;
    }
}
