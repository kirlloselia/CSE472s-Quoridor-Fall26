package com.quoridor.ai;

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
 * Unit tests for Easy ({@link RandomAI}, {@link GreedyAI}) and Medium ({@link MinimaxAI}) agents.
 * @author George
 */
class EasyAndMediumAITest {

    private final MoveValidator validator = new MoveValidator();

    @Test
    @DisplayName("RandomAI returns a legal move on standard board")
    void randomAiReturnsLegalMove() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        RandomAI ai = new RandomAI(42L);
        Move move = ai.chooseMove(state.copy());
        assertTrue(validator.isValidMove(state, move));
        assertEquals(1L, ai.getLastSearchStats().nodesVisited());
    }

    @Test
    @DisplayName("GreedyAI steps along shortest path toward goal")
    void greedyAiFollowsShortestPath() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        GreedyAI ai = new GreedyAI();
        Move move = ai.chooseMove(state.copy());
        assertEquals(Move.pawnMove(new Position(7, 4)), move);
    }

    @Test
    @DisplayName("MinimaxAI (depth >= 3) takes immediate winning move and reports nodesVisited > 0")
    void minimaxTakesImmediateWin() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        state.getPlayer(PlayerId.P1).moveTo(new Position(1, 4));
        state.getPlayer(PlayerId.P2).moveTo(new Position(4, 4));

        MinimaxAI ai = new MinimaxAI();
        assertTrue(ai.getMaxDepth() >= 3);
        Move move = ai.chooseMove(state.copy());
        assertEquals(Move.pawnMove(new Position(0, 4)), move);
        assertTrue(ai.getLastSearchStats().nodesVisited() > 0);
    }
}
