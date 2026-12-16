package com.quoridor.ai.advanced;

import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.rules.MoveValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Bonus {@link MctsAI}.
 * @author Ahmed
 */
class MctsAITest {

    private final MoveValidator validator = new MoveValidator();

    @Test
    @DisplayName("MctsAI returns a legal move within time budget")
    void returnsLegalMoveWithinBudget() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        MctsAI mcts = new MctsAI(300L, MctsAI.DEFAULT_EXPLORATION_C, validator, new HeuristicEvaluator());

        Move move = mcts.chooseMove(state.copy());
        assertTrue(validator.isValidMove(state, move));
        assertTrue(mcts.getLastSearchStats().nodesVisited() > 0);
    }

    @Test
    @DisplayName("MctsAI selects immediate winning move")
    void takesWinningMove() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        state.getPlayer(PlayerId.P1).moveTo(new Position(1, 4));
        state.getPlayer(PlayerId.P2).moveTo(new Position(4, 4));
        MctsAI mcts = new MctsAI(300L, MctsAI.DEFAULT_EXPLORATION_C, validator, new HeuristicEvaluator());

        Move move = mcts.chooseMove(state.copy());
        assertEquals(Move.pawnMove(new Position(0, 4)), move);
    }
}
