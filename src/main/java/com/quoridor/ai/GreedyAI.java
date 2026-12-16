package com.quoridor.ai;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.List;
import java.util.Objects;

/**
 * Easy AI (Option 2): greedy agent that follows its shortest path toward the goal.
 * @author George
 */
public class GreedyAI implements AIPlayer {

    private final PathFinder pathFinder;
    private final MoveValidator moveValidator;
    private SearchStats lastStats = SearchStats.empty();

    public GreedyAI() {
        this(new PathFinder(), new MoveValidator());
    }

    public GreedyAI(PathFinder pathFinder, MoveValidator moveValidator) {
        this.pathFinder = Objects.requireNonNull(pathFinder);
        this.moveValidator = Objects.requireNonNull(moveValidator);
    }

    @Override
    public Move chooseMove(GameState state) {
        long start = System.nanoTime();
        PlayerId currentId = state.getCurrentPlayer().getId();
        List<Position> legalPawnMoves = moveValidator.getLegalPawnMoves(state, currentId);
        if (legalPawnMoves.isEmpty()) {
            throw new IllegalStateException("No legal pawn moves available for " + currentId);
        }

        List<Position> shortestPath = pathFinder.shortestPath(state, currentId);
        if (!shortestPath.isEmpty() && legalPawnMoves.contains(shortestPath.get(0))) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
            lastStats = SearchStats.simple(1L, 1, elapsedMs);
            return Move.pawnMove(shortestPath.get(0));
        }

        // If the first shortest-path square is occupied by an opponent, pick the legal jump/detour
        // that minimizes shortest path distance to goal.
        Position bestPos = legalPawnMoves.get(0);
        int bestDist = Integer.MAX_VALUE;
        for (Position candidate : legalPawnMoves) {
            GameState next = state.copy().applyMove(Move.pawnMove(candidate));
            if (next.isTerminal() && next.getWinner() == currentId) {
                bestPos = candidate;
                break;
            }
            int dist = pathFinder.shortestPathLength(next, currentId);
            if (dist >= 0 && dist < bestDist) {
                bestDist = dist;
                bestPos = candidate;
            }
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        lastStats = SearchStats.simple(legalPawnMoves.size(), 1, elapsedMs);
        return Move.pawnMove(bestPos);
    }

    @Override
    public SearchStats getLastSearchStats() {
        return lastStats;
    }

    @Override
    public String getName() {
        return "GreedyAI";
    }

    @Override
    public AILevel getLevel() {
        return AILevel.EASY_GREEDY;
    }
}
