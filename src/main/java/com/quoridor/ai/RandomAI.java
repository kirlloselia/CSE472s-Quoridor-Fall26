package com.quoridor.ai;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.rules.MoveValidator;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Easy AI (Option 1): selects a uniform random legal move.
 * @author George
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
        long start = System.nanoTime();
        List<Move> legalMoves = moveValidator.getLegalMoves(state);
        if (legalMoves.isEmpty()) {
            throw new IllegalStateException("No legal moves available for " + state.getCurrentPlayer().getId());
        }
        Move chosen = legalMoves.get(random.nextInt(legalMoves.size()));
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        lastStats = SearchStats.simple(1L, 0, elapsedMs);
        return chosen;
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
