package com.quoridor.ai.advanced;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Bonus {@link MctsAI}.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
class MctsAITest {

    @Test
    @Disabled("TODO(Ahmed): Enable after implementing MctsAI")
    @DisplayName("MctsAI returns a legal move within time budget")
    void returnsLegalMoveWithinBudget() {
        // TODO(Ahmed): Run MctsAI with 500ms budget -> assert legal move and nodesVisited > 0.
    }

    @Test
    @Disabled("TODO(Ahmed): Enable after implementing MctsAI")
    @DisplayName("MctsAI selects immediate winning move")
    void takesWinningMove() {
        // TODO(Ahmed): Place P1 1 step from row 0 -> assert MctsAI moves to row 0.
    }
}
