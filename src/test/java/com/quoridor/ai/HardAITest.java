package com.quoridor.ai;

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
 * Unit tests for {@link HardAI} (Alpha-Beta + Iterative Deepening + 2s Time Budget).
 * @author George
 */
class HardAITest {

    private final MoveValidator validator = new MoveValidator();

    @Test
    @DisplayName("HardAI always returns a legal move within the 2000ms budget")
    void respectsTwoSecondTimeLimit() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        HardAI hardAI = new HardAI();

        long startMs = System.currentTimeMillis();
        Move move = hardAI.chooseMove(state.copy());
        long elapsedMs = System.currentTimeMillis() - startMs;

        assertTrue(validator.isValidMove(state, move));
        assertTrue(elapsedMs <= 2200L, "HardAI exceeded 2s budget: " + elapsedMs + "ms");
        assertTrue(hardAI.getLastSearchStats().depthReached() >= 1);
    }

    @Test
    @DisplayName("Alpha-Beta visits strictly fewer nodes than plain Minimax at equal depth 2")
    void alphaBetaPrunesNodes() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        state.getPlayer(PlayerId.P1).moveTo(new Position(5, 4));
        state.getPlayer(PlayerId.P2).moveTo(new Position(3, 4));

        HeuristicEvaluator eval = new HeuristicEvaluator();
        MinimaxAI minimax = new MinimaxAI(2, eval, validator);
        HardAI alphaBeta = HardAI.fixedDepthAlphaBeta(2, eval);

        minimax.chooseMove(state.copy());
        alphaBeta.chooseMove(state.copy());

        long mmNodes = minimax.getLastSearchStats().nodesVisited();
        long abNodes = alphaBeta.getLastSearchStats().nodesVisited();
        assertTrue(abNodes < mmNodes, "Expected AB nodes (" + abNodes + ") < Minimax nodes (" + mmNodes + ")");
    }

    @Test
    @DisplayName("HardAI takes immediate 1-ply winning move")
    void findsImmediateWinOrBlock() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        state.getPlayer(PlayerId.P1).moveTo(new Position(1, 4));
        state.getPlayer(PlayerId.P2).moveTo(new Position(4, 4));
        HardAI hardAI = new HardAI();

        Move move = hardAI.chooseMove(state.copy());
        assertEquals(Move.pawnMove(new Position(0, 4)), move);
    }
}
