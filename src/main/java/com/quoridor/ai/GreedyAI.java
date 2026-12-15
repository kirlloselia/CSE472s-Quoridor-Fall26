package com.quoridor.ai;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.Objects;

/**
 * Easy AI (Option 2): greedy agent that follows its shortest path toward the goal (Section 3.3).
 * <p>
 * Assigned to: <b>George</b>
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
        // TODO(George):
        //  1. Get legalPawnMoves = moveValidator.getLegalPawnMoves(state, currentPlayer.getId()).
        //  2. Compute shortestPath = pathFinder.shortestPath(state, currentPlayer.getId()).
        //  3. If the first step of shortestPath is a legal pawn move (not occupied by opponent), return Move.pawnMove(firstStep).
        //  4. Otherwise (e.g., opponent stands on the first step of shortestPath), evaluate all legal pawn moves
        //     and pick the one that minimizes shortestPathLength after moving (handling jumps cleanly!).
        //  5. Update lastStats and return the chosen move.
        throw new UnsupportedOperationException("TODO(George): Implement GreedyAI.chooseMove");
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
