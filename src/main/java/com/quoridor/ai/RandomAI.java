package com.quoridor.ai;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.rules.MoveValidator;

import java.util.Objects;
import java.util.Random;

/**
 * Easy AI (Option 1): selects a uniform random legal move (Section 3.3).
 * <p>
 * Assigned to: <b>George</b>
 */
public class RandomAI implements AIPlayer {

    private final MoveValidator moveValidator;
    private final Random random;
    private SearchStats lastStats = SearchStats.empty();

    public RandomAI() {
        this(new MoveValidator(), new Random());
    }

    public RandomAI(long seed) {
        this(new MoveValidator(), new Random(seed));
    }

    public RandomAI(MoveValidator moveValidator, Random random) {
        this.moveValidator = Objects.requireNonNull(moveValidator);
        this.random = Objects.requireNonNull(random);
    }

    @Override
    public Move chooseMove(GameState state) {
        // TODO(George):
        //  1. Record start time.
        //  2. Fetch legalMoves = moveValidator.getLegalMoves(state).
        //  3. Throw IllegalStateException if legalMoves is empty.
        //  4. Pick random move, update lastStats (nodesVisited = 1, depth = 0, elapsedMs), and return move.
        throw new UnsupportedOperationException("TODO(George): Implement RandomAI.chooseMove");
    }

    @Override
    public SearchStats getLastSearchStats() {
        return lastStats;
    }

    @Override
    public String getName() {
        return "RandomAI";
    }

    @Override
    public AILevel getLevel() {
        return AILevel.EASY_RANDOM;
    }
}
