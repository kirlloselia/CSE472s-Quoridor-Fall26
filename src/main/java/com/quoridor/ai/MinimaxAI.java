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

import java.util.Collections;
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

    public MinimaxAI() { this(DEFAULT_DEPTH, new HeuristicEvaluator(), new MoveValidator()); }

    public MinimaxAI(int maxDepth, EvaluationFunction evaluator, MoveValidator moveValidator) {
        if (maxDepth < 1) throw new IllegalArgumentException("maxDepth must be >= 1, got: " + maxDepth);
        this.maxDepth = maxDepth;
        this.evaluator = Objects.requireNonNull(evaluator);
        this.moveValidator = Objects.requireNonNull(moveValidator);
    }

    public int getMaxDepth() { return maxDepth; }

    @Override
    public Move chooseMove(GameState state) {
        long start = System.nanoTime();
        nodesVisited = 0L;
        GameState working = state.copy();
        PlayerId maxPlayer = working.getCurrentPlayer().getId();
        List<Move> candidates = moveFilter.generateCandidateMoves(working, moveValidator);
        if (candidates.isEmpty()) throw new IllegalStateException("No legal moves available for " + maxPlayer);

        int boardSize = working.getBoard().getSize();
        for (Move move : candidates) {
            if (move.isPawnMove() && maxPlayer.isGoal(move.getTargetPosition(), boardSize)) {
                lastStats = SearchStats.simple(1L, 1, (System.nanoTime() - start) / 1_000_000L);
                return move;
            }
        }

        Collections.shuffle(candidates, tieRng);
        Move bestMove = candidates.get(0);
        double bestScore = Double.NEGATIVE_INFINITY;
        for (Move move : candidates) {
            Player active = working.getCurrentPlayer();
            Position prevPos = active.getPosition();
            PlayerId prevWinner = working.getWinner();
            working.applyMove(move);
            double score = minimax(working, maxDepth - 1, maxPlayer);
            working.undoMove(move, prevPos, prevWinner);
            if (score > bestScore) { bestScore = score; bestMove = move; }
        }
        lastStats = SearchStats.simple(nodesVisited, maxDepth, (System.nanoTime() - start) / 1_000_000L);
        return bestMove;
    }

    private double minimax(GameState state, int depth, PlayerId maxPlayer) {
        nodesVisited++;
        if (depth == 0 || state.isTerminal()) return evaluator.evaluate(state, maxPlayer);
        List<Move> candidates = moveFilter.generateCandidateMoves(state, moveValidator);
        if (candidates.isEmpty()) return evaluator.evaluate(state, maxPlayer);

        // "Paranoid" model in 4-player mode: every opponent turn minimizes our score.
        Player active = state.getCurrentPlayer();
        boolean isMax = (active.getId() == maxPlayer);
        double best = isMax ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        for (Move move : candidates) {
            Position prevPos = active.getPosition();
            PlayerId prevWinner = state.getWinner();
            state.applyMove(move);
            double val = minimax(state, depth - 1, maxPlayer);
            state.undoMove(move, prevPos, prevWinner);
            best = isMax ? Math.max(best, val) : Math.min(best, val);
        }
        return best;
    }

    @Override public SearchStats getLastSearchStats() { return lastStats; }
    @Override public String getName() { return "MinimaxAI(d=" + maxDepth + ")"; }
    @Override public AILevel getLevel() { return AILevel.MEDIUM; }
}
