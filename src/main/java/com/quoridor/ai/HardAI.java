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
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * Hard AI: Minimax with Alpha-Beta Pruning, Iterative Deepening, and a strict 2-second time budget.
 * Also supports toggleable bonus optimizations ({@link MoveOrderer}, {@link TranspositionTable}, {@link OpeningBook}).
 * @author George
 */
public class HardAI implements AIPlayer {

    private static final int NO_WALLS_DEPTH_CAP = 8;
    private static final double ASPIRATION_WINDOW = 25.0;
    private static final double NULL_WINDOW_EPS = 1e-4;

    private final long timeLimitMs;
    private final int maxDepthCap;
    private final EvaluationFunction evaluator;
    private final MoveValidator moveValidator;

    private final boolean useMoveOrdering;
    private final boolean useTranspositionTable;
    private final boolean useOpeningBook;
    private final boolean diversifyTies;
    private final boolean useIterativeDeepening;
    private final MoveOrderer moveOrderer;
    private final TranspositionTable transpositionTable;
    private final ZobristHash zobristHash;
    private final OpeningBook openingBook;
    private final Random tieRng = new Random();

    private SearchStats lastStats = SearchStats.empty();
    private long nodesVisited;
    private long cutoffs;

    public HardAI() {
        this(TimeBudget.DEFAULT_HARD_AI_LIMIT_MS, 20, new HeuristicEvaluator(), new MoveValidator(),
                true, false, false, true, true);
    }

    public HardAI(
            long timeLimitMs,
            int maxDepthCap,
            EvaluationFunction evaluator,
            MoveValidator moveValidator,
            boolean useMoveOrdering,
            boolean useTranspositionTable,
            boolean useOpeningBook) {
        this(timeLimitMs, maxDepthCap, evaluator, moveValidator,
                useMoveOrdering, useTranspositionTable, useOpeningBook, true, true);
    }

    public HardAI(
            long timeLimitMs,
            int maxDepthCap,
            EvaluationFunction evaluator,
            MoveValidator moveValidator,
            boolean useMoveOrdering,
            boolean useTranspositionTable,
            boolean useOpeningBook,
            boolean diversifyTies) {
        this(timeLimitMs, maxDepthCap, evaluator, moveValidator,
                useMoveOrdering, useTranspositionTable, useOpeningBook, diversifyTies, true);
    }

    public HardAI(
            long timeLimitMs,
            int maxDepthCap,
            EvaluationFunction evaluator,
            MoveValidator moveValidator,
            boolean useMoveOrdering,
            boolean useTranspositionTable,
            boolean useOpeningBook,
            boolean diversifyTies,
            boolean useIterativeDeepening) {
        this.timeLimitMs = timeLimitMs;
        this.maxDepthCap = maxDepthCap;
        this.evaluator = Objects.requireNonNull(evaluator);
        this.moveValidator = Objects.requireNonNull(moveValidator);
        this.useMoveOrdering = useMoveOrdering;
        this.useTranspositionTable = useTranspositionTable;
        this.useOpeningBook = useOpeningBook;
        this.diversifyTies = diversifyTies;
        this.useIterativeDeepening = useIterativeDeepening;
        this.moveOrderer = new MoveOrderer();
        this.transpositionTable = new TranspositionTable();
        this.zobristHash = new ZobristHash();
        this.openingBook = new OpeningBook();
    }

    /**
     * Convenience factory enabling all bonus optimizations (TT + Move Ordering + Opening Book).
     */
    public static HardAI withBonusOptimizations() {
        return new HardAI(TimeBudget.DEFAULT_HARD_AI_LIMIT_MS, 20, new HeuristicEvaluator(),
                new MoveValidator(), true, true, true, true, true);
    }

    /**
     * Convenience factory for single-pass fixed-depth Alpha-Beta (used by {@code PruningBenchmark}
     * so it searches the exact same depth as {@link MinimaxAI} without iterative-deepening overhead).
     */
    public static HardAI fixedDepthAlphaBeta(int depth, EvaluationFunction evaluator) {
        return new HardAI(30_000L, depth, evaluator, new MoveValidator(), false, false, false, false, false);
    }

    @Override
    public Move chooseMove(GameState state) {
        TimeBudget budget = new TimeBudget(timeLimitMs);
        budget.start();
        nodesVisited = 0L;
        cutoffs = 0L;
        if (useTranspositionTable) {
            transpositionTable.clear();
        }
        moveOrderer.clearKillers();

        // Search on a single working copy and mutate/unmake in place across all nodes.
        GameState workingState = state.copy();
        PlayerId maximizingPlayer = workingState.getCurrentPlayer().getId();

        if (useOpeningBook) {
            Optional<Move> bookMove = openingBook.lookup(workingState);
            if (bookMove.isPresent() && moveValidator.isValidMove(workingState, bookMove.get())) {
                lastStats = new SearchStats(1L, 0, budget.elapsedMs(), 0L, 0L);
                return bookMove.get();
            }
        }

        List<Move> candidateMoves = generateCandidateMoves(workingState);
        if (candidateMoves.isEmpty()) {
            throw new IllegalStateException("No legal moves available for " + maximizingPlayer);
        }

        // Fast return when only one legal move exists (no search needed).
        if (candidateMoves.size() == 1) {
            lastStats = new SearchStats(1L, 1, budget.elapsedMs(), 0L, 0L);
            return candidateMoves.get(0);
        }

        // Immediate 1-ply win check
        int boardSize = workingState.getBoard().getSize();
        for (Move move : candidateMoves) {
            if (move.isPawnMove() && maximizingPlayer.isGoal(move.getTargetPosition(), boardSize)) {
                lastStats = new SearchStats(1L, 1, budget.elapsedMs(), 0L, 0L);
                return move;
            }
        }

        // Lightly randomize candidate order at root so equal-scoring symmetric lines vary across matches.
        if (diversifyTies) {
            Collections.shuffle(candidateMoves, tieRng);
        }

        Move bestMove = candidateMoves.get(0);
        int completedDepth = 0;
        long rootHash = useTranspositionTable ? zobristHash.computeHash(workingState) : 0L;

        // Keep a safety margin inside the time limit (120ms for 2000ms, scaled for shorter budgets)
        // and subtract setup overhead so OS scheduling or GC pauses never push wall-clock time past 2s.
        long safetyMarginMs = Math.min(120L, Math.max(30L, timeLimitMs / 16L));
        long searchLimitMs = Math.max(10L, timeLimitMs - safetyMarginMs - budget.elapsedMs());
        TimeBudget searchBudget = new TimeBudget(searchLimitMs);
        searchBudget.start();

        if (!useIterativeDeepening) {
            // Fixed-depth mode: search once directly at maxDepthCap for fair comparison vs plain Minimax.
            try {
                RootResult result = searchRoot(workingState, rootHash, candidateMoves, maxDepthCap, bestMove,
                        Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, maximizingPlayer, searchBudget);
                bestMove = result.bestMove;
                completedDepth = maxDepthCap;
            } catch (SearchTimeoutException timeout) {
                // Keep fallback bestMove
            }
        } else {
            // Once all players are out of walls, the endgame is a pure pawn race;
            // capping depth at 8 solves it in milliseconds instead of burning the full 2s budget.
            int effectiveMaxDepth = allPlayersOutOfWalls(workingState)
                    ? Math.min(maxDepthCap, NO_WALLS_DEPTH_CAP)
                    : maxDepthCap;

            double prevScore = 0.0;
            boolean hasPrevScore = false;

            // Iterative deepening: keep the best move from the last fully finished depth,
            // and discard any partial iteration if the 2-second timer expires mid-search.
            for (int depth = 1; depth <= effectiveMaxDepth; depth++) {
                if (depth > 1 && searchBudget.isExpired()) {
                    break;
                }
                try {
                    RootResult result;
                    if (useMoveOrdering && hasPrevScore && depth >= 4
                            && Math.abs(prevScore) < HeuristicEvaluator.WIN_SCORE - 2000.0) {
                        double aspAlpha = prevScore - ASPIRATION_WINDOW;
                        double aspBeta = prevScore + ASPIRATION_WINDOW;
                        result = searchRoot(workingState, rootHash, candidateMoves, depth, bestMove,
                                aspAlpha, aspBeta, maximizingPlayer, searchBudget);
                        if (result.bestScore <= aspAlpha || result.bestScore >= aspBeta) {
                            result = searchRoot(workingState, rootHash, candidateMoves, depth, bestMove,
                                    Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY,
                                    maximizingPlayer, searchBudget);
                        }
                    } else {
                        result = searchRoot(workingState, rootHash, candidateMoves, depth, bestMove,
                                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY,
                                maximizingPlayer, searchBudget);
                    }
                    bestMove = result.bestMove;
                    prevScore = result.bestScore;
                    hasPrevScore = true;
                    completedDepth = depth;
                    // Stop early if a forced win or forced loss is already proven
                    if (Math.abs(result.bestScore) >= HeuristicEvaluator.WIN_SCORE - 500.0) {
                        break;
                    }
                } catch (SearchTimeoutException timeout) {
                    break;
                }
            }
        }

        long ttHits = useTranspositionTable ? transpositionTable.getHitCount() : 0L;
        lastStats = new SearchStats(nodesVisited, Math.max(1, completedDepth), budget.elapsedMs(), cutoffs, ttHits);
        return bestMove;
    }

    private boolean allPlayersOutOfWalls(GameState state) {
        for (Player p : state.getAllPlayers()) {
            if (p.getWallsRemaining() > 0) {
                return false;
            }
        }
        return true;
    }

    private RootResult searchRoot(
            GameState state,
            long rootHash,
            List<Move> candidateMoves,
            int depth,
            Move previousBest,
            double alpha,
            double beta,
            PlayerId maximizingPlayer,
            TimeBudget budget) {
        List<Move> ordered = useMoveOrdering
                ? moveOrderer.orderMoves(state, candidateMoves, previousBest, 0)
                : candidateMoves;

        Set<Long> pathHashes = new HashSet<>();
        if (useTranspositionTable) {
            pathHashes.add(rootHash);
        }

        double origAlpha = alpha;
        double origBeta = beta;
        Move bestMove = ordered.get(0);
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int i = 0; i < ordered.size(); i++) {
            if (depth > 1 && budget.isExpired()) {
                throw SearchTimeoutException.INSTANCE;
            }
            Move move = ordered.get(i);
            Player active = state.getCurrentPlayer();
            Position prevPos = active.getPosition();
            int prevWalls = active.getWallsRemaining();
            int prevTurnIdx = state.getCurrentPlayerIndex();
            PlayerId prevWinner = state.getWinner();

            state.applyMove(move);
            long childHash = useTranspositionTable
                    ? nextHash(rootHash, active.getId(), move, prevPos, prevWalls, prevTurnIdx, state.getCurrentPlayerIndex())
                    : 0L;

            double score;
            try {
                if (useMoveOrdering && i > 0 && Double.isFinite(alpha)) {
                    score = alphaBeta(state, childHash, depth - 1, 1,
                            alpha, alpha + NULL_WINDOW_EPS, maximizingPlayer, budget, pathHashes);
                    if (score > alpha && score < beta) {
                        score = alphaBeta(state, childHash, depth - 1, 1,
                                alpha, beta, maximizingPlayer, budget, pathHashes);
                    }
                } else {
                    score = alphaBeta(state, childHash, depth - 1, 1,
                            alpha, beta, maximizingPlayer, budget, pathHashes);
                }
            } finally {
                state.undoMove(move, prevPos, prevWinner);
            }

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
            if (bestScore > alpha) {
                alpha = bestScore;
            }
            if (alpha >= beta) {
                break;
            }
        }

        if (useTranspositionTable && Math.abs(bestScore) < HeuristicEvaluator.WIN_SCORE - 1000.0) {
            BoundType bound;
            if (bestScore <= origAlpha) {
                bound = BoundType.UPPER_BOUND;
            } else if (bestScore >= origBeta) {
                bound = BoundType.LOWER_BOUND;
            } else {
                bound = BoundType.EXACT;
            }
            transpositionTable.store(rootHash, depth, bestScore, bound, bestMove);
        }
        return new RootResult(bestMove, bestScore);
    }

    private double alphaBeta(
            GameState state,
            long hashKey,
            int depth,
            int ply,
            double alpha,
            double beta,
            PlayerId maximizingPlayer,
            TimeBudget budget,
            Set<Long> pathHashes) {
        // Poll the clock every 128 nodes to keep System.nanoTime() overhead tiny.
        if ((nodesVisited & 127L) == 0L && budget.isExpired()) {
            throw SearchTimeoutException.INSTANCE;
        }
        nodesVisited++;

        if (depth == 0 || state.isTerminal()) {
            return evaluator.evaluate(state, maximizingPlayer);
        }

        boolean onActivePath = false;
        boolean addedToPath = false;
        if (useTranspositionTable) {
            if (pathHashes.add(hashKey)) {
                addedToPath = true;
            } else {
                // Position already appeared on the active branch: skip TT probe/store so stale
                // ancestor bounds cannot distort search, without inventing a fake 0.0 draw score.
                onActivePath = true;
            }
        }

        try {
            Move ttMove = null;
            double origAlpha = alpha;
            double origBeta = beta;

            if (useTranspositionTable && !onActivePath) {
                Entry entry = transpositionTable.probeEntry(hashKey);
                if (entry != null) {
                    ttMove = entry.bestMove();
                    if (entry.depth() >= depth) {
                        if (entry.bound() == BoundType.EXACT) {
                            return entry.score();
                        } else if (entry.bound() == BoundType.LOWER_BOUND) {
                            alpha = Math.max(alpha, entry.score());
                        } else if (entry.bound() == BoundType.UPPER_BOUND) {
                            beta = Math.min(beta, entry.score());
                        }
                        if (alpha >= beta) {
                            cutoffs++;
                            return entry.score();
                        }
                    }
                }
            }

            List<Move> candidateMoves = generateCandidateMoves(state);
            if (candidateMoves.isEmpty()) {
                return evaluator.evaluate(state, maximizingPlayer);
            }
            Player active = state.getCurrentPlayer();
            PlayerId activeId = active.getId();
            boolean isMaximizing = (activeId == maximizingPlayer);
            if (useMoveOrdering) {
                candidateMoves = moveOrderer.orderMoves(state, candidateMoves, ttMove, ply);
                if (state.getAllPlayers().size() > 2 && !isMaximizing) {
                    candidateMoves = moveOrderer.filterFourPlayerOpponentMoves(
                            state, candidateMoves, maximizingPlayer, ply);
                }
            }

            Move bestMove = candidateMoves.get(0);
            double bestScore = isMaximizing ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;

            for (int i = 0; i < candidateMoves.size(); i++) {
                Move move = candidateMoves.get(i);
                Position prevPos = active.getPosition();
                int prevWalls = active.getWallsRemaining();
                int prevTurnIdx = state.getCurrentPlayerIndex();
                PlayerId prevWinner = state.getWinner();

                state.applyMove(move);
                long childHash = useTranspositionTable
                        ? nextHash(hashKey, activeId, move, prevPos, prevWalls, prevTurnIdx, state.getCurrentPlayerIndex())
                        : 0L;

                double score;
                try {
                    boolean canNullWindow = useMoveOrdering && i > 0
                            && (isMaximizing ? Double.isFinite(alpha) : Double.isFinite(beta));
                    if (canNullWindow) {
                        double nullAlpha = isMaximizing ? alpha : beta - NULL_WINDOW_EPS;
                        double nullBeta = isMaximizing ? alpha + NULL_WINDOW_EPS : beta;
                        boolean reduceWall = ply >= 2 && depth >= 4 && i >= 8 && move.isWallPlacement()
                                && !moveOrderer.isKillerMove(ply, move);

                        if (reduceWall) {
                            // Late Move Reduction: probe late wall moves 1 ply shallower first.
                            score = alphaBeta(state, childHash, depth - 2, ply + 1,
                                    nullAlpha, nullBeta, maximizingPlayer, budget, pathHashes);
                            boolean improved = isMaximizing ? (score > alpha) : (score < beta);
                            if (improved) {
                                score = alphaBeta(state, childHash, depth - 1, ply + 1,
                                        alpha, beta, maximizingPlayer, budget, pathHashes);
                            }
                        } else {
                            // Principal Variation Search: quick null-window probe before full re-search.
                            score = alphaBeta(state, childHash, depth - 1, ply + 1,
                                    nullAlpha, nullBeta, maximizingPlayer, budget, pathHashes);
                            boolean needsResearch = isMaximizing
                                    ? (score > alpha && score < beta)
                                    : (score < beta && score > alpha);
                            if (needsResearch) {
                                score = alphaBeta(state, childHash, depth - 1, ply + 1,
                                        alpha, beta, maximizingPlayer, budget, pathHashes);
                            }
                        }
                    } else {
                        score = alphaBeta(state, childHash, depth - 1, ply + 1,
                                alpha, beta, maximizingPlayer, budget, pathHashes);
                    }
                } finally {
                    state.undoMove(move, prevPos, prevWinner);
                }

                if (isMaximizing) {
                    if (score > bestScore) {
                        bestScore = score;
                        bestMove = move;
                    }
                    alpha = Math.max(alpha, bestScore);
                } else {
                    if (score < bestScore) {
                        bestScore = score;
                        bestMove = move;
                    }
                    beta = Math.min(beta, bestScore);
                }
                if (alpha >= beta) {
                    cutoffs++;
                    if (useMoveOrdering) {
                        moveOrderer.recordCutoff(activeId, ply, depth, move);
                    }
                    break;
                }
            }

            if (useTranspositionTable && !onActivePath && Math.abs(bestScore) < HeuristicEvaluator.WIN_SCORE - 1000.0) {
                // Store whether the score is exact or a fail-high/fail-low bound for future probes.
                BoundType bound;
                if (bestScore <= origAlpha) {
                    bound = BoundType.UPPER_BOUND;
                } else if (bestScore >= origBeta) {
                    bound = BoundType.LOWER_BOUND;
                } else {
                    bound = BoundType.EXACT;
                }
                transpositionTable.store(hashKey, depth, bestScore, bound, bestMove);
            }
            return bestScore;
        } finally {
            if (addedToPath) {
                pathHashes.remove(hashKey);
            }
        }
    }

    private long nextHash(
            long currentHash,
            PlayerId activeId,
            Move move,
            Position prevPos,
            int prevWalls,
            int prevTurnIdx,
            int nextTurnIdx) {
        if (move.isPawnMove()) {
            return zobristHash.updateForPawnMove(
                    currentHash, activeId.index(), prevPos, move.getTargetPosition(), prevTurnIdx, nextTurnIdx);
        }
        return zobristHash.updateForWallPlacement(
                currentHash, activeId.index(), move.getWall(), prevWalls, prevTurnIdx, nextTurnIdx);
    }

    private List<Move> generateCandidateMoves(GameState state) {
        return moveOrderer.generateCandidateMoves(state, moveValidator);
    }

    @Override
    public SearchStats getLastSearchStats() {
        return lastStats;
    }

    @Override
    public String getName() {
        return (useTranspositionTable || useOpeningBook) ? "HardAI+Bonus" : "HardAI";
    }

    @Override
    public AILevel getLevel() {
        return AILevel.HARD;
    }

    private record RootResult(Move bestMove, double bestScore) {
    }

    private static final class SearchTimeoutException extends RuntimeException {
        static final SearchTimeoutException INSTANCE = new SearchTimeoutException();

        @Override
        public Throwable fillInStackTrace() {
            return this;
        }
    }
}
