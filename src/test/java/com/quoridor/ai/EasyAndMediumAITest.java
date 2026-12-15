package com.quoridor.ai;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Easy ({@link RandomAI}, {@link GreedyAI}) and Medium ({@link MinimaxAI}) agents.
 * <p>
 * Assigned to: <b>George</b>
 */
class EasyAndMediumAITest {

    @Test
    @Disabled("TODO(George): Enable after implementing RandomAI")
    @DisplayName("RandomAI returns a legal move on standard board")
    void randomAiReturnsLegalMove() {
        // TODO(George): Assert moveValidator.isValidMove(state, randomAI.chooseMove(state.copy())).
    }

    @Test
    @Disabled("TODO(George): Enable after implementing GreedyAI")
    @DisplayName("GreedyAI steps along shortest path toward goal")
    void greedyAiFollowsShortestPath() {
        // TODO(George): On initial 9x9 state, assert GreedyAI for P1 moves from (8,4) to (7,4).
    }

    @Test
    @Disabled("TODO(George): Enable after implementing MinimaxAI")
    @DisplayName("MinimaxAI (depth >= 3) takes immediate winning move and reports nodesVisited > 0")
    void minimaxTakesImmediateWin() {
        // TODO(George):
        //  1. Place P1 at (1,4) (1 step from row 0) and P2 at (4,4).
        //  2. Run MinimaxAI(3) for P1; assert chosen move is Move.pawnMove(new Position(0,4)).
        //  3. Assert ai.getLastSearchStats().nodesVisited() > 0.
    }
}
