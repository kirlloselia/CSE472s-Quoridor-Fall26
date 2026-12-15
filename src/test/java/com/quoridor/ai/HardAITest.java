package com.quoridor.ai;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link HardAI} (Alpha-Beta + Iterative Deepening + 2s Time Budget).
 * <p>
 * Assigned to: <b>George</b>
 */
class HardAITest {

    @Test
    @Disabled("TODO(George): Enable after implementing HardAI")
    @DisplayName("HardAI always returns a legal move within the 2000ms budget")
    void respectsTwoSecondTimeLimit() {
        // TODO(George):
        //  1. Run HardAI on initial 9x9 state and a complex midgame state.
        //  2. Assert elapsed wall time <= 2150ms (2000ms budget + tiny overhead),
        //     moveValidator.isValidMove(state, move) == true, and depthReached >= 1.
    }

    @Test
    @Disabled("TODO(George): Enable after implementing HardAI and MinimaxAI")
    @DisplayName("Alpha-Beta visits strictly fewer nodes than plain Minimax at equal depth 3")
    void alphaBetaPrunesNodes() {
        // TODO(George):
        //  1. Run MinimaxAI(3) and HardAI.fixedDepthAlphaBeta(3, evaluator) on identical position.
        //  2. Assert hardStats.nodesVisited() < minimaxStats.nodesVisited().
    }

    @Test
    @Disabled("TODO(George): Enable after implementing HardAI")
    @DisplayName("HardAI blocks or wins obvious 1-ply / 2-ply tactical threats")
    void findsImmediateWinOrBlock() {
        // TODO(George): Place P1 1 step from goal -> assert HardAI moves to goal immediately.
    }
}
