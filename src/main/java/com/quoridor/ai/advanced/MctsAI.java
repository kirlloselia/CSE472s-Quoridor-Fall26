package com.quoridor.ai.advanced;

import com.quoridor.ai.AILevel;
import com.quoridor.ai.AIPlayer;
import com.quoridor.ai.SearchStats;
import com.quoridor.ai.TimeBudget;
import com.quoridor.ai.eval.EvaluationFunction;
import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.rules.MoveValidator;

import java.util.Objects;

/**
 * Bonus AI Innovation: Monte Carlo Tree Search (MCTS) with UCT (Section 5).
 * Benchmarked against plain Alpha-Beta in {@code BonusAIBenchmark}.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public class MctsAI implements AIPlayer {

    public static final double DEFAULT_EXPLORATION_C = Math.sqrt(2.0);

    private final long timeLimitMs;
    private final double explorationConstant;
    private final MoveValidator moveValidator;
    private final EvaluationFunction evaluator;
    private SearchStats lastStats = SearchStats.empty();

    public MctsAI() {
        this(TimeBudget.DEFAULT_HARD_AI_LIMIT_MS, DEFAULT_EXPLORATION_C,
                new MoveValidator(), new HeuristicEvaluator());
    }

    public MctsAI(
            long timeLimitMs,
            double explorationConstant,
            MoveValidator moveValidator,
            EvaluationFunction evaluator) {
        this.timeLimitMs = timeLimitMs;
        this.explorationConstant = explorationConstant;
        this.moveValidator = Objects.requireNonNull(moveValidator);
        this.evaluator = Objects.requireNonNull(evaluator);
    }

    @Override
    public Move chooseMove(GameState state) {
        // TODO(Ahmed): Implement MCTS loop inside TimeBudget(timeLimitMs):
        //  1. Create root MctsNode for state.copy().
        //  2. While !budget.isExpired():
        //     a. Selection: walk down tree using UCT = winRate + C * sqrt(ln(parentVisits) / childVisits).
        //     b. Expansion: expand one untried legal move (optionally filtered with MoveOrderer).
        //     c. Simulation: run bounded random/epsilon-greedy rollout (or heuristic cutoff after N plies).
        //     d. Backpropagation: update visit counts and win scores back to root.
        //  3. Pick root child with highest visit count, update lastStats (simulations as nodesVisited), return move.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement MctsAI.chooseMove");
    }

    @Override
    public SearchStats getLastSearchStats() {
        return lastStats;
    }

    @Override
    public String getName() {
        return "MctsAI";
    }

    @Override
    public AILevel getLevel() {
        return AILevel.BONUS_MCTS;
    }
}
