package com.quoridor.ai;

import com.quoridor.ai.advanced.MoveOrderer;
import com.quoridor.ai.advanced.OpeningBook;
import com.quoridor.ai.advanced.TranspositionTable;
import com.quoridor.ai.advanced.TranspositionTable.BoundType;
import com.quoridor.ai.advanced.TranspositionTable.Entry;
import com.quoridor.ai.advanced.ZobristHash;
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
import java.util.Optional;
import java.util.Random;

/**
 * Hard AI: Minimax with Alpha-Beta Pruning, Iterative Deepening, and a 2-second time budget.
 * Supports optional bonus hooks ({@link MoveOrderer}, {@link TranspositionTable}, {@link OpeningBook}).
 * @author George
 */
public class HardAI implements AIPlayer {

    private final long timeLimitMs;
    private final int maxDepthCap;
    private final EvaluationFunction evaluator;
    private final MoveValidator moveValidator;
    private final boolean useMoveOrdering, useTranspositionTable, useOpeningBook, useIterativeDeepening;

    private final MoveOrderer moveOrderer = new MoveOrderer();
    private final TranspositionTable transpositionTable = new TranspositionTable();
    private final ZobristHash zobristHash = new ZobristHash();
    private final OpeningBook openingBook = new OpeningBook();
    private final Random tieRng = new Random();

    private SearchStats lastStats = SearchStats.empty();
    private long nodesVisited, cutoffs;

    public HardAI() {
        this(TimeBudget.DEFAULT_HARD_AI_LIMIT_MS, 20, new HeuristicEvaluator(), new MoveValidator(),
                true, false, false, true);
    }

    public HardAI(long timeLimitMs, int maxDepthCap, EvaluationFunction evaluator, MoveValidator moveValidator,
                  boolean useMoveOrdering, boolean useTranspositionTable, boolean useOpeningBook, boolean useIterativeDeepening) {
        this.timeLimitMs = timeLimitMs;
        this.maxDepthCap = maxDepthCap;
        this.evaluator = Objects.requireNonNull(evaluator);
        this.moveValidator = Objects.requireNonNull(moveValidator);
        this.useMoveOrdering = useMoveOrdering;
        this.useTranspositionTable = useTranspositionTable;
        this.useOpeningBook = useOpeningBook;
        this.useIterativeDeepening = useIterativeDeepening;
    }

    public static HardAI withBonusOptimizations() { return withBonusOptimizations(TimeBudget.DEFAULT_HARD_AI_LIMIT_MS); }

    public static HardAI withBonusOptimizations(long timeLimitMs) {
        return new HardAI(timeLimitMs, 20, new HeuristicEvaluator(), new MoveValidator(), true, true, true, true);
    }

    /** Single-pass fixed-depth Alpha-Beta used by {@code Benchmarks} for equal-depth pruning comparison. */
    public static HardAI fixedDepthAlphaBeta(int depth, EvaluationFunction evaluator) {
        return new HardAI(30_000L, depth, evaluator, new MoveValidator(), false, false, false, false);
    }

    @Override
    public Move chooseMove(GameState state) {
        TimeBudget budget = new TimeBudget(timeLimitMs);
        budget.start();
        nodesVisited = 0L;
        cutoffs = 0L;
        if (useTranspositionTable) transpositionTable.clear();
        moveOrderer.clearKillers();

        GameState working = state.copy();
        PlayerId maxPlayer = working.getCurrentPlayer().getId();
        if (useOpeningBook) {
            Optional<Move> bookMove = openingBook.lookup(working);
            if (bookMove.isPresent() && moveValidator.isValidMove(working, bookMove.get())) {
                lastStats = new SearchStats(1L, 0, budget.elapsedMs(), 0L, 0L);
                return bookMove.get();
            }
        }

        List<Move> candidates = moveOrderer.generateCandidateMoves(working, moveValidator);
        if (candidates.isEmpty()) throw new IllegalStateException("No legal moves available for " + maxPlayer);
        if (candidates.size() == 1) {
            lastStats = new SearchStats(1L, 1, budget.elapsedMs(), 0L, 0L);
            return candidates.get(0);
        }
        int boardSize = working.getBoard().getSize();
        for (Move m : candidates) {
            if (m.isPawnMove() && maxPlayer.isGoal(m.getTargetPosition(), boardSize)) {
                lastStats = new SearchStats(1L, 1, budget.elapsedMs(), 0L, 0L);
                return m;
            }
        }
        if (useIterativeDeepening) Collections.shuffle(candidates, tieRng);

        Move bestMove = candidates.get(0);
        int completedDepth = 0;
        // Leave a 120ms safety buffer (scaled for short budgets) so wall-clock time stays <= 2000ms.
        long safetyMs = Math.min(120L, Math.max(30L, timeLimitMs / 16L));
        TimeBudget searchBudget = new TimeBudget(Math.max(10L, timeLimitMs - safetyMs - budget.elapsedMs()));
        searchBudget.start();

        if (!useIterativeDeepening) {
            try {
                bestMove = searchRoot(working, candidates, maxDepthCap, bestMove, maxPlayer, searchBudget).bestMove();
                completedDepth = maxDepthCap;
            } catch (SearchTimeoutException ignored) {}
        } else {
            // Pure pawn races with no walls left do not need deep 20-ply searches.
            int effMax = allPlayersOutOfWalls(working) ? Math.min(maxDepthCap, 6) : maxDepthCap;
            for (int depth = 1; depth <= effMax; depth++) {
                if (depth > 1 && searchBudget.isExpired()) break;
                long iterStartMs = searchBudget.elapsedMs();
                try {
                    RootResult res = searchRoot(working, candidates, depth, bestMove, maxPlayer, searchBudget);
                    bestMove = res.bestMove();
                    completedDepth = depth;
                    if (Math.abs(res.bestScore()) >= HeuristicEvaluator.WIN_SCORE - 500.0) break;
                    long iterMs = searchBudget.elapsedMs() - iterStartMs;
                    // Each extra ply costs several times more; stop early if the next depth cannot finish.
                    if (depth >= 2 && iterMs > 0L && searchBudget.remainingMs() < iterMs * 3L) break;
                } catch (SearchTimeoutException ignored) {
                    break;
                }
            }
        }
        long ttHits = useTranspositionTable ? transpositionTable.getHitCount() : 0L;
        lastStats = new SearchStats(nodesVisited, Math.max(1, completedDepth), budget.elapsedMs(), cutoffs, ttHits);
        return bestMove;
    }

    private RootResult searchRoot(GameState state, List<Move> candidates, int depth, Move prevBest,
                                  PlayerId maxPlayer, TimeBudget budget) {
        List<Move> ordered = useMoveOrdering ? moveOrderer.orderMoves(state, candidates, prevBest, 0) : candidates;
        double alpha = Double.NEGATIVE_INFINITY, bestScore = Double.NEGATIVE_INFINITY;
        Move bestMove = ordered.get(0);
        for (Move move : ordered) {
            if (depth > 1 && budget.isExpired()) throw SearchTimeoutException.INSTANCE;
            Player active = state.getCurrentPlayer();
            Position prevPos = active.getPosition();
            PlayerId prevWinner = state.getWinner();
            state.applyMove(move);
            double score;
            try {
                score = alphaBeta(state, depth - 1, 1, alpha, Double.POSITIVE_INFINITY, maxPlayer, budget);
            } finally {
                state.undoMove(move, prevPos, prevWinner);
            }
            if (score > bestScore) { bestScore = score; bestMove = move; }
            alpha = Math.max(alpha, bestScore);
        }
        return new RootResult(bestMove, bestScore);
    }

    private double alphaBeta(GameState state, int depth, int ply, double alpha, double beta,
                             PlayerId maxPlayer, TimeBudget budget) {
        if ((nodesVisited & 127L) == 0L && budget.isExpired()) throw SearchTimeoutException.INSTANCE;
        nodesVisited++;
        if (depth == 0 || state.isTerminal()) return evaluator.evaluate(state, maxPlayer);

        double origAlpha = alpha, origBeta = beta;
        long key = useTranspositionTable ? zobristHash.computeHash(state) : 0L;
        Move ttMove = null;
        if (useTranspositionTable) {
            Optional<Entry> cached = transpositionTable.probe(key);
            if (cached.isPresent()) {
                Entry entry = cached.get();
                ttMove = entry.bestMove();
                if (entry.depth() >= depth) {
                    if (entry.bound() == BoundType.EXACT) return entry.score();
                    if (entry.bound() == BoundType.LOWER_BOUND) alpha = Math.max(alpha, entry.score());
                    else if (entry.bound() == BoundType.UPPER_BOUND) beta = Math.min(beta, entry.score());
                    if (alpha >= beta) { cutoffs++; return entry.score(); }
                }
            }
        }

        List<Move> moves = moveOrderer.generateCandidateMoves(state, moveValidator);
        if (moves.isEmpty()) return evaluator.evaluate(state, maxPlayer);
        if (useMoveOrdering) moves = moveOrderer.orderMoves(state, moves, ttMove, ply);

        Player active = state.getCurrentPlayer();
        boolean isMax = (active.getId() == maxPlayer);
        Move bestMove = moves.get(0);
        double bestScore = isMax ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;

        for (Move move : moves) {
            Position prevPos = active.getPosition();
            PlayerId prevWinner = state.getWinner();
            state.applyMove(move);
            double score;
            try {
                score = alphaBeta(state, depth - 1, ply + 1, alpha, beta, maxPlayer, budget);
            } finally {
                state.undoMove(move, prevPos, prevWinner);
            }
            if (isMax) {
                if (score > bestScore) { bestScore = score; bestMove = move; }
                alpha = Math.max(alpha, bestScore);
            } else {
                if (score < bestScore) { bestScore = score; bestMove = move; }
                beta = Math.min(beta, bestScore);
            }
            if (alpha >= beta) {
                cutoffs++;
                if (useMoveOrdering) moveOrderer.recordKillerMove(ply, move);
                break;
            }
        }

        if (useTranspositionTable && Math.abs(bestScore) < HeuristicEvaluator.WIN_SCORE - 1000.0) {
            BoundType bound = (bestScore <= origAlpha) ? BoundType.UPPER_BOUND
                    : (bestScore >= origBeta) ? BoundType.LOWER_BOUND : BoundType.EXACT;
            transpositionTable.store(key, depth, bestScore, bound, bestMove);
        }
        return bestScore;
    }

    @Override public SearchStats getLastSearchStats() { return lastStats; }
    @Override public String getName() { return (useTranspositionTable || useOpeningBook) ? "HardAI+Bonus" : "HardAI"; }
    @Override public AILevel getLevel() { return AILevel.HARD; }

    private static boolean allPlayersOutOfWalls(GameState state) {
        for (Player p : state.getAllPlayers()) if (p.getWallsRemaining() > 0) return false;
        return true;
    }

    private record RootResult(Move bestMove, double bestScore) {}

    private static final class SearchTimeoutException extends RuntimeException {
        static final SearchTimeoutException INSTANCE = new SearchTimeoutException();
        @Override public Throwable fillInStackTrace() { return this; }
    }
}
