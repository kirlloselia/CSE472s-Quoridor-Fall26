package com.quoridor.ai;

import com.quoridor.ai.advanced.MoveOrderer;
import com.quoridor.ai.advanced.OpeningBook;
import com.quoridor.ai.advanced.TranspositionTable;
import com.quoridor.ai.advanced.ZobristHash;
import com.quoridor.ai.eval.EvaluationFunction;
import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.rules.MoveValidator;

import java.util.Objects;

/**
 * Hard AI: Minimax with Alpha-Beta Pruning, Iterative Deepening, and a strict 2-second time budget (Section 3.3).
 * Also provides optional hooks for Ahmed's bonus modules ({@link MoveOrderer}, {@link TranspositionTable},
 * {@link OpeningBook}) so {@code BonusAIBenchmark} can compare plain Alpha-Beta vs Enhanced Alpha-Beta.
 * <p>
 * Assigned to: <b>George</b> (core Alpha-Beta + Iterative Deepening) &amp; <b>Ahmed</b> (bonus hooks)
 */
public class HardAI implements AIPlayer {

    private final long timeLimitMs;
    private final int maxDepthCap;
    private final EvaluationFunction evaluator;
    private final MoveValidator moveValidator;

    // Optional Bonus hooks (Ahmed)
    private final boolean useMoveOrdering;
    private final boolean useTranspositionTable;
    private final boolean useOpeningBook;
    private final MoveOrderer moveOrderer;
    private final TranspositionTable transpositionTable;
    private final ZobristHash zobristHash;
    private final OpeningBook openingBook;

    private SearchStats lastStats = SearchStats.empty();

    public HardAI() {
        this(TimeBudget.DEFAULT_HARD_AI_LIMIT_MS, 20, new HeuristicEvaluator(), new MoveValidator(),
                false, false, false);
    }

    public HardAI(
            long timeLimitMs,
            int maxDepthCap,
            EvaluationFunction evaluator,
            MoveValidator moveValidator,
            boolean useMoveOrdering,
            boolean useTranspositionTable,
            boolean useOpeningBook) {
        this.timeLimitMs = timeLimitMs;
        this.maxDepthCap = maxDepthCap;
        this.evaluator = Objects.requireNonNull(evaluator);
        this.moveValidator = Objects.requireNonNull(moveValidator);
        this.useMoveOrdering = useMoveOrdering;
        this.useTranspositionTable = useTranspositionTable;
        this.useOpeningBook = useOpeningBook;
        this.moveOrderer = new MoveOrderer();
        this.transpositionTable = new TranspositionTable();
        this.zobristHash = new ZobristHash();
        this.openingBook = new OpeningBook();
    }

    /**
     * Convenience factory enabling all Ahmed bonus optimizations.
     */
    public static HardAI withBonusOptimizations() {
        return new HardAI(TimeBudget.DEFAULT_HARD_AI_LIMIT_MS, 20, new HeuristicEvaluator(),
                new MoveValidator(), true, true, true);
    }

    /**
     * Convenience factory for fixed-depth Alpha-Beta (used by {@code PruningBenchmark} at equal depth vs {@link MinimaxAI}).
     */
    public static HardAI fixedDepthAlphaBeta(int depth, EvaluationFunction evaluator) {
        return new HardAI(30_000L, depth, evaluator, new MoveValidator(), false, false, false);
    }

    @Override
    public Move chooseMove(GameState state) {
        // TODO(George): Implement Alpha-Beta + Iterative Deepening inside TimeBudget:
        //  1. Create TimeBudget budget = new TimeBudget(timeLimitMs); budget.start();
        //  2. Optional [Ahmed]: If useOpeningBook, check openingBook.lookup(state); if present and legal, return it.
        //  3. Generate legalMoves = moveValidator.getLegalMoves(state); always keep a fallback bestMove = legalMoves.get(0).
        //  4. Iterative deepening loop: for depth = 1 .. maxDepthCap:
        //     - Check budget.isExpired() before starting & inside recursive alphaBeta(...)!
        //     - Throw an internal SearchTimeoutException (or return timeout flag) if budget expires mid-iteration
        //       so partial depth results NEVER overwrite the bestMove from the last COMPLETED depth.
        //     - Optional [Ahmed]: Use moveOrderer.orderMoves(...) (PV move first!) and transpositionTable.probe/store.
        //     - Update completedDepth = depth and bestMove = iterationBestMove.
        //  5. Update lastStats (nodesVisited, completedDepth, budget.elapsedMs(), cutoffs, ttHits) and return bestMove.
        throw new UnsupportedOperationException("TODO(George): Implement HardAI.chooseMove");
    }

    @Override
    public SearchStats getLastSearchStats() {
        return lastStats;
    }

    @Override
    public String getName() {
        return (useTranspositionTable || useMoveOrdering || useOpeningBook)
                ? "HardAI+Bonus"
                : "HardAI";
    }

    @Override
    public AILevel getLevel() {
        return AILevel.HARD;
    }
}
