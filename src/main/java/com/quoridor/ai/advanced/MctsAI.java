package com.quoridor.ai.advanced;

import com.quoridor.ai.AILevel;
import com.quoridor.ai.AIPlayer;
import com.quoridor.ai.SearchStats;
import com.quoridor.ai.TimeBudget;
import com.quoridor.ai.eval.EvaluationFunction;
import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Bonus AI Innovation: Monte Carlo Tree Search (MCTS) with UCT selection
 * and heuristic-guided bounded rollouts.
 * @author Ahmed
 */
public class MctsAI implements AIPlayer {

    public static final double DEFAULT_EXPLORATION_C = Math.sqrt(2.0);
    private static final int ROLLOUT_PLY_CAP = 16;

    private final long timeLimitMs;
    private final double explorationConstant;
    private final MoveValidator moveValidator;
    private final EvaluationFunction evaluator;
    private final MoveOrderer moveOrderer = new MoveOrderer();
    private final PathFinder pathFinder = new PathFinder();
    private final Random random = new Random(0xC0FFEEL);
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
        // Keep a safety margin inside the budget (120ms for 2000ms) so the final rollout finishes under the limit.
        long safetyMarginMs = Math.min(120L, Math.max(30L, timeLimitMs / 16L));
        TimeBudget budget = new TimeBudget(Math.max(20L, timeLimitMs - safetyMarginMs));
        budget.start();

        PlayerId rootPlayer = state.getCurrentPlayer().getId();
        List<Move> rootMoves = candidateMoves(state);
        if (rootMoves.isEmpty()) {
            throw new IllegalStateException("No legal moves available for " + rootPlayer);
        }
        // Immediate 1-ply win shortcut
        for (Move move : rootMoves) {
            if (move.isPawnMove() && rootPlayer.isGoal(move.getTargetPosition(), state.getBoard().getSize())) {
                lastStats = SearchStats.simple(1L, 1, budget.elapsedMs());
                return move;
            }
        }

        MctsNode root = new MctsNode(null, null, rootPlayer, orderForExpansion(state, rootMoves));
        long simulations = 0L;

        while (!budget.isExpired()) {
            MctsNode node = root;
            GameState simState = state.copy();

            // 1. Selection
            while (node.untriedMoves.isEmpty() && !node.children.isEmpty() && !simState.isTerminal()) {
                node = selectBestUctChild(node);
                simState.applyMove(node.moveFromParent);
            }

            // 2. Expansion
            if (!simState.isTerminal() && !node.untriedMoves.isEmpty()) {
                Move move = node.untriedMoves.remove(node.untriedMoves.size() - 1);
                PlayerId actor = simState.getCurrentPlayer().getId();
                simState.applyMove(move);
                List<Move> childMoves = simState.isTerminal()
                        ? List.of()
                        : orderForExpansion(simState, candidateMoves(simState));
                MctsNode child = new MctsNode(node, move, actor, childMoves);
                node.children.add(child);
                node = child;
            }

            // 3. Guided Rollout + Heuristic Evaluation at cutoff
            rolloutToCap(simState);

            // 4. Backpropagation (independent per-player rewards in 4P, zero-sum in 2P)
            int playerCount = simState.getAllPlayers().size();
            if (playerCount <= 2) {
                double reward = evaluatePlayerReward(simState, rootPlayer);
                MctsNode curr = node;
                while (curr != null) {
                    curr.visits++;
                    curr.totalReward += (curr.actingPlayer == rootPlayer) ? reward : (1.0 - reward);
                    curr = curr.parent;
                }
            } else {
                double[] rewards = new double[4];
                for (Player p : simState.getAllPlayers()) {
                    rewards[p.getId().index()] = evaluatePlayerReward(simState, p.getId());
                }
                MctsNode curr = node;
                while (curr != null) {
                    curr.visits++;
                    curr.totalReward += rewards[curr.actingPlayer.index()];
                    curr = curr.parent;
                }
            }
            simulations++;
        }

        // Pick the most-visited root child (more stable than highest raw win average).
        Move bestMove = rootMoves.get(0);
        int maxVisits = -1;
        for (MctsNode child : root.children) {
            if (child.visits > maxVisits) {
                maxVisits = child.visits;
                bestMove = child.moveFromParent;
            }
        }
        lastStats = SearchStats.simple(simulations, estimateMaxDepth(root), budget.elapsedMs());
        return bestMove;
    }

    private MctsNode selectBestUctChild(MctsNode parent) {
        MctsNode best = null;
        double bestUct = Double.NEGATIVE_INFINITY;
        double logParent = Math.log(Math.max(1, parent.visits));

        for (MctsNode child : parent.children) {
            if (child.visits == 0) {
                return child;
            }
            double exploitation = child.totalReward / child.visits;
            double exploration = explorationConstant * Math.sqrt(logParent / child.visits);
            double uct = exploitation + exploration;
            if (uct > bestUct) {
                bestUct = uct;
                best = child;
            }
        }
        return best;
    }

    private List<Move> orderForExpansion(GameState state, List<Move> moves) {
        if (moves.size() <= 1) {
            return moves;
        }
        // Reverse sorted list so popping from the tail expands the highest-priority move first.
        List<Move> ordered = moveOrderer.orderMoves(state, moves, null, 0);
        Collections.reverse(ordered);
        return ordered;
    }

    private void rolloutToCap(GameState simState) {
        int plies = 0;
        while (!simState.isTerminal() && plies < ROLLOUT_PLY_CAP) {
            Player active = simState.getCurrentPlayer();
            PlayerId activeId = active.getId();
            List<Position> pawnMoves = moveValidator.getLegalPawnMoves(simState, activeId);
            Move nextMove;
            if (!pawnMoves.isEmpty() && (active.getWallsRemaining() <= 0 || random.nextDouble() < 0.92)) {
                // Shortest-path biased pawn rollout keeps rollouts fast and tactical.
                List<Position> sp = pathFinder.shortestPath(simState, activeId);
                if (!sp.isEmpty() && pawnMoves.contains(sp.get(0)) && random.nextDouble() < 0.85) {
                    nextMove = Move.pawnMove(sp.get(0));
                } else {
                    nextMove = Move.pawnMove(pawnMoves.get(random.nextInt(pawnMoves.size())));
                }
            } else {
                List<Move> all = candidateMoves(simState);
                if (all.isEmpty()) {
                    break;
                }
                nextMove = all.get(random.nextInt(all.size()));
            }
            simState.applyMove(nextMove);
            plies++;
        }
    }

    private double evaluatePlayerReward(GameState simState, PlayerId playerId) {
        if (simState.isTerminal()) {
            return simState.getWinner() == playerId ? 1.0 : 0.0;
        }
        double score = evaluator.evaluate(simState, playerId);
        return 1.0 / (1.0 + Math.exp(-score / 25.0));
    }

    private List<Move> candidateMoves(GameState state) {
        return moveOrderer.generateCandidateMoves(state, moveValidator);
    }

    private int estimateMaxDepth(MctsNode node) {
        int max = 0;
        for (MctsNode child : node.children) {
            max = Math.max(max, 1 + estimateMaxDepth(child));
        }
        return max;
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

    private static final class MctsNode {
        final MctsNode parent;
        final Move moveFromParent;
        final PlayerId actingPlayer;
        final List<Move> untriedMoves;
        final List<MctsNode> children = new ArrayList<>();
        int visits;
        double totalReward;

        MctsNode(MctsNode parent, Move moveFromParent, PlayerId actingPlayer, List<Move> moves) {
            this.parent = parent;
            this.moveFromParent = moveFromParent;
            this.actingPlayer = actingPlayer;
            this.untriedMoves = new ArrayList<>(moves);
        }
    }
}
