package com.quoridor.ai.eval;

import com.quoridor.model.GameState;
import com.quoridor.model.PlayerId;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.Objects;

/**
 * Hand-designed heuristic evaluation function (Section 3.4).
 * <p>
 * Assigned to: <b>George</b>
 */
public class HeuristicEvaluator implements EvaluationFunction {

    public static final double WIN_SCORE = 100_000.0;

    private final EvaluationWeights weights;
    private final PathFinder pathFinder;
    private final MoveValidator moveValidator;

    public HeuristicEvaluator() {
        this(EvaluationWeights.defaults(), new PathFinder(), new MoveValidator());
    }

    public HeuristicEvaluator(EvaluationWeights weights, PathFinder pathFinder, MoveValidator moveValidator) {
        this.weights = Objects.requireNonNull(weights, "weights must not be null");
        this.pathFinder = Objects.requireNonNull(pathFinder, "pathFinder must not be null");
        this.moveValidator = Objects.requireNonNull(moveValidator, "moveValidator must not be null");
    }

    public EvaluationWeights getWeights() {
        return weights;
    }

    @Override
    public double evaluate(GameState state, PlayerId maximizingPlayer) {
        // TODO(George): Implement heuristic evaluation from maximizingPlayer's perspective:
        //  1. Terminal check: if state.isTerminal(), return +WIN_SCORE - state.getTurnCount() if winner == maximizingPlayer,
        //     else -WIN_SCORE + state.getTurnCount() (prefer faster wins and slower losses).
        //  2. Shortest path difference (for 2P: oppPath - myPath; for 4P: minOpponentPath - myPath).
        //  3. Remaining wall difference (myWalls - oppWalls).
        //  4. Optional justified features:
        //     - Mobility difference (number of legal pawn moves via moveValidator.getLegalPawnMoves).
        //     - Progress toward goal / jump advantage when pawns are adjacent.
        //  5. Combine linearly using this.weights and return the total score.
        throw new UnsupportedOperationException("TODO(George): Implement HeuristicEvaluator.evaluate");
    }

    /**
     * Returns a human-readable breakdown of every feature contribution for Report Section 3.4.
     */
    public String explainEvaluation(GameState state, PlayerId maximizingPlayer) {
        // TODO(George): Format each individual feature value, its weight, and weighted sum for report analysis.
        throw new UnsupportedOperationException("TODO(George): Implement HeuristicEvaluator.explainEvaluation");
    }
}
