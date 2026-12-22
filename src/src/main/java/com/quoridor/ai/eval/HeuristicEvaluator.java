package com.quoridor.ai.eval;

import com.quoridor.model.GameState;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.Objects;

/**
 * Simple 5-feature linear heuristic evaluation function:
 * shortest-path difference, remaining wall difference, pawn mobility,
 * goal progress, and adjacent-pawn jump opportunity.
 * @author Andro
 */
public class HeuristicEvaluator implements EvaluationFunction {

    public static final double WIN_SCORE = 100_000.0;

    private final EvaluationWeights weights;
    private final PathFinder pathFinder;
    private final MoveValidator moveValidator;

    public HeuristicEvaluator() { this(EvaluationWeights.defaults(), new PathFinder(), new MoveValidator()); }

    public HeuristicEvaluator(EvaluationWeights weights, PathFinder pathFinder, MoveValidator moveValidator) {
        this.weights = Objects.requireNonNull(weights, "weights must not be null");
        this.pathFinder = Objects.requireNonNull(pathFinder, "pathFinder must not be null");
        this.moveValidator = Objects.requireNonNull(moveValidator, "moveValidator must not be null");
    }

    public EvaluationWeights getWeights() { return weights; }

    @Override
    public double evaluate(GameState state, PlayerId maximizingPlayer) {
        if (state.isTerminal()) {
            return state.getWinner() == maximizingPlayer ? WIN_SCORE - state.getTurnCount() : -WIN_SCORE + state.getTurnCount();
        }
        return scoreFeatures(extractFeatures(state, maximizingPlayer));
    }

    /** Returns a readable breakdown of every feature contribution for analysis and reports. */
    public String explainEvaluation(GameState state, PlayerId maximizingPlayer) {
        if (state.isTerminal()) {
            return String.format("Terminal(winner=%s, score=%.2f)", state.getWinner(), evaluate(state, maximizingPlayer));
        }
        Features f = extractFeatures(state, maximizingPlayer);
        return String.format(
                "Total=%.2f | pathDiff=%.1f*%.2f=%.2f | wallDiff=%.1f*%.2f=%.2f | "
                        + "mobilityDiff=%.1f*%.2f=%.2f | progressDiff=%.1f*%.2f=%.2f | jumpBonus=%.1f*%.2f=%.2f",
                scoreFeatures(f),
                f.pathDiff, weights.pathDiffWeight(), f.pathDiff * weights.pathDiffWeight(),
                f.wallDiff, weights.wallDiffWeight(), f.wallDiff * weights.wallDiffWeight(),
                f.mobilityDiff, weights.mobilityWeight(), f.mobilityDiff * weights.mobilityWeight(),
                f.progressDiff, weights.progressWeight(), f.progressDiff * weights.progressWeight(),
                f.jumpBonus, weights.jumpBonusWeight(), f.jumpBonus * weights.jumpBonusWeight());
    }

    private double scoreFeatures(Features f) {
        return f.pathDiff * weights.pathDiffWeight() + f.wallDiff * weights.wallDiffWeight()
                + f.mobilityDiff * weights.mobilityWeight() + f.progressDiff * weights.progressWeight()
                + f.jumpBonus * weights.jumpBonusWeight();
    }

    private Features extractFeatures(GameState state, PlayerId maxId) {
        int size = state.getBoard().getSize();
        Player me = state.getPlayer(maxId);
        int myPath = pathOrMax(state, maxId, size);
        int myMobility = moveValidator.countLegalPawnMoves(state, maxId);
        int myProgress = goalProgress(maxId, me.getPosition(), size);

        // Compare against the closest opponent (works identically for 2-player and 4-player).
        int minOppPath = Integer.MAX_VALUE, oppWalls = 0, oppMobility = 0, oppProgress = 0;
        double jumpBonus = 0.0;
        for (Player other : state.getAllPlayers()) {
            if (other.getId() == maxId) continue;
            int oppPath = pathOrMax(state, other.getId(), size);
            if (oppPath < minOppPath) {
                minOppPath = oppPath;
                oppWalls = other.getWallsRemaining();
                oppMobility = moveValidator.countLegalPawnMoves(state, other.getId());
                oppProgress = goalProgress(other.getId(), other.getPosition(), size);
            }
            if (me.getPosition().manhattanDistance(other.getPosition()) == 1) {
                jumpBonus += (state.getCurrentPlayer().getId() == maxId) ? 1.0 : -1.0;
            }
        }
        return new Features(minOppPath - myPath, me.getWallsRemaining() - oppWalls,
                myMobility - oppMobility, myProgress - oppProgress, jumpBonus);
    }

    private int pathOrMax(GameState state, PlayerId id, int size) {
        int dist = pathFinder.shortestPathLength(state, id);
        return dist < 0 ? size * size : dist;
    }

    private static int goalProgress(PlayerId id, Position pos, int size) {
        return switch (id) {
            case P1 -> (size - 1) - pos.row();
            case P2 -> pos.row();
            case P3 -> pos.col();
            case P4 -> (size - 1) - pos.col();
        };
    }

    private record Features(double pathDiff, double wallDiff, double mobilityDiff, double progressDiff, double jumpBonus) {}
}
