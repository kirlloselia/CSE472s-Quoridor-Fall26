package com.quoridor.ai;

import com.quoridor.ai.advanced.MoveOrderer;
import com.quoridor.ai.eval.EvaluationFunction;
import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.rules.MoveValidator;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Medium AI: fixed-depth Minimax WITHOUT alpha-beta pruning.
 * @author George
 */
public class MinimaxAI implements AIPlayer {

    public static final int DEFAULT_DEPTH = 3;

    private final int maxDepth;
    private final EvaluationFunction evaluator;
    private final MoveValidator moveValidator;
    private final MoveOrderer moveFilter = new MoveOrderer();
    private final Random tieRng = new Random();
    private SearchStats lastStats = SearchStats.empty();
    private long nodesVisited;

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
        long start = System.nanoTime();
        nodesVisited = 0L;
        GameState workingState = state.copy();
        PlayerId maximizingPlayer = workingState.getCurrentPlayer().getId();

        List<Move> candidateMoves = generateCandidateMoves(workingState);
        if (candidateMoves.isEmpty()) {
            throw new IllegalStateException("No legal moves available for " + maximizingPlayer);
        }

        Move bestMove = candidateMoves.get(0);
        double bestScore = Double.NEGATIVE_INFINITY;
        int tieCount = 0;
        int boardSize = workingState.getBoard().getSize();

        for (Move move : candidateMoves) {
            // Immediate 1-ply win shortcut
            if (move.isPawnMove() && maximizingPlayer.isGoal(move.getTargetPosition(), boardSize)) {
                long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
                lastStats = SearchStats.simple(Math.max(1L, nodesVisited), 1, elapsedMs);
                return move;
            }
            Player active = workingState.getCurrentPlayer();
            Position prevPos = active.getPosition();
            PlayerId prevWinner = workingState.getWinner();
            workingState.applyMove(move);
            double score;
            try {
                score = minimax(workingState, maxDepth - 1, maximizingPlayer);
            } finally {
                workingState.undoMove(move, prevPos, prevWinner);
            }

            if (score > bestScore + 1e-6) {
                bestScore = score;
                bestMove = move;
                tieCount = 1;
            } else if (Math.abs(score - bestScore) <= 1e-6) {
                // Reservoir sampling picks uniformly among tied optimal moves.
                tieCount++;
                if (tieRng.nextInt(tieCount) == 0) {
                    bestMove = move;
                }
            }
        }

        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        lastStats = SearchStats.simple(nodesVisited, maxDepth, elapsedMs);
        return bestMove;
    }

    private double minimax(GameState state, int depth, PlayerId maximizingPlayer) {
        nodesVisited++;
        if (depth == 0 || state.isTerminal()) {
            return evaluator.evaluate(state, maximizingPlayer);
        }
        List<Move> candidateMoves = generateCandidateMoves(state);
        if (candidateMoves.isEmpty()) {
            return evaluator.evaluate(state, maximizingPlayer);
        }

        // Uses a "paranoid" model in 4-player games: every opponent turn minimizes our score.
        Player active = state.getCurrentPlayer();
        boolean isMaximizing = (active.getId() == maximizingPlayer);
        double best = isMaximizing ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;

        for (Move move : candidateMoves) {
            Position prevPos = active.getPosition();
            PlayerId prevWinner = state.getWinner();
            state.applyMove(move);
            double val;
            try {
                val = minimax(state, depth - 1, maximizingPlayer);
            } finally {
                state.undoMove(move, prevPos, prevWinner);
            }
            if (isMaximizing) {
                if (val > best) {
                    best = val;
                }
            } else {
                if (val < best) {
                    best = val;
                }
            }
        }
        return best;
    }

    private List<Move> generateCandidateMoves(GameState state) {
        // Generate pawn moves + tactical nearby walls directly so fixed-depth Minimax runs fast
        // while still keeping apples-to-apples node counts with HardAI at the same depth.
        return moveFilter.generateCandidateMoves(state, moveValidator);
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
