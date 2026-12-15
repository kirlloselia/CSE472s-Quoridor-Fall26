package com.quoridor.controller;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Integration tests for {@link GameController}.
 * <p>
 * Assigned to: <b>Mark</b>
 */
class GameControllerTest {

    @Test
    @Disabled("TODO(Mark): Enable after implementing GameController, GameState, and MoveValidator")
    @DisplayName("Human vs Human move updates state, fires listener, and reset restores initial state")
    void humanVsHumanAndReset() {
        // TODO(Mark):
        //  1. Attach mock/recording GameEventListener to GameController.
        //  2. startNewGame(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null)).
        //  3. handleHumanMove(Move.pawnMove(new Position(7, 4))) -> assert turnCount == 1 & P2's turn.
        //  4. Submit illegal move -> assert onInvalidMove called and turnCount unchanged.
        //  5. resetGame() -> assert turnCount == 0 & P1 back at (8, 4).
    }

    @Test
    @Disabled("TODO(Mark): Enable after implementing GameController async AI + Undo")
    @DisplayName("Human vs AI triggers background AI reply and undo returns turn to human")
    void humanVsAiAndUndo() {
        // TODO(Mark):
        //  1. Start HvAI with EASY_RANDOM, submit valid human move.
        //  2. Wait briefly (CountDownLatch on listener) for AI move completion -> assert turnCount == 2.
        //  3. Call controller.undo() -> assert turnCount == 0 and currentPlayer is P1 (human).
    }
}
