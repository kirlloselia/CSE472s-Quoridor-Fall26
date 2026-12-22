package com.quoridor.controller;

import com.quoridor.ai.AILevel;
import com.quoridor.ai.SearchStats;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link GameController}.
 * @author Ahmed
 */
class GameControllerTest {

    @Test
    @DisplayName("Human vs Human move updates state, fires listener, and reset restores initial state")
    void humanVsHumanAndReset() {
        GameController controller = new GameController();
        AtomicReference<String> lastInvalid = new AtomicReference<>();
        controller.addListener(new GameEventListener() {
            @Override public void onStateChanged(GameState newState) {}
            @Override public void onInvalidMove(String reason) { lastInvalid.set(reason); }
            @Override public void onStatusMessage(String message) {}
            @Override public void onAIThinking(boolean thinking, SearchStats lastStats) {}
            @Override public void onGameOver(PlayerId winner) {}
        });

        controller.startNewGame(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        controller.handleHumanMove(Move.pawnMove(new Position(7, 4)));
        assertEquals(1, controller.getCurrentState().getTurnCount());
        assertEquals(PlayerId.P2, controller.getCurrentState().getCurrentPlayer().getId());

        // Illegal diagonal move without jumping
        controller.handleHumanMove(Move.pawnMove(new Position(5, 5)));
        assertNotNull(lastInvalid.get());
        assertEquals(1, controller.getCurrentState().getTurnCount());

        controller.resetGame();
        assertEquals(0, controller.getCurrentState().getTurnCount());
        assertEquals(new Position(8, 4), controller.getCurrentState().getPlayer(PlayerId.P1).getPosition());
        controller.shutdown();
    }

    @Test
    @DisplayName("Human vs AI triggers background AI reply and undo returns turn to human")
    void humanVsAiAndUndo() throws InterruptedException {
        GameController controller = new GameController();
        CountDownLatch aiDoneLatch = new CountDownLatch(1);
        controller.addListener(new GameEventListener() {
            @Override public void onStateChanged(GameState newState) {
                if (newState.getTurnCount() == 2) {
                    aiDoneLatch.countDown();
                }
            }
            @Override public void onInvalidMove(String reason) {}
            @Override public void onStatusMessage(String message) {}
            @Override public void onAIThinking(boolean thinking, SearchStats lastStats) {}
            @Override public void onGameOver(PlayerId winner) {}
        });

        controller.startNewGame(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_AI, AILevel.EASY_RANDOM));
        controller.handleHumanMove(Move.pawnMove(new Position(7, 4)));

        assertTrue(aiDoneLatch.await(5, TimeUnit.SECONDS), "AI did not reply in time");
        assertEquals(2, controller.getCurrentState().getTurnCount());
        assertEquals(PlayerId.P1, controller.getCurrentState().getCurrentPlayer().getId());

        controller.undo();
        assertEquals(0, controller.getCurrentState().getTurnCount());
        assertTrue(controller.getCurrentState().getCurrentPlayer().isHuman());
        controller.shutdown();
    }

    @Test
    @DisplayName("Human vs AI supports AI starting first (startingPlayerIndex = 1)")
    void aiStartsFirstInHumanVsAi() throws InterruptedException {
        GameController controller = new GameController();
        CountDownLatch aiFirstMoveLatch = new CountDownLatch(1);
        controller.addListener(new GameEventListener() {
            @Override public void onStateChanged(GameState newState) {
                if (newState.getTurnCount() == 1) {
                    aiFirstMoveLatch.countDown();
                }
            }
            @Override public void onInvalidMove(String reason) {}
            @Override public void onStatusMessage(String message) {}
            @Override public void onAIThinking(boolean thinking, SearchStats lastStats) {}
            @Override public void onGameOver(PlayerId winner) {}
        });

        controller.startNewGame(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_AI, AILevel.EASY_GREEDY, 1));
        assertTrue(aiFirstMoveLatch.await(5, TimeUnit.SECONDS), "AI did not make the opening move");
        assertEquals(1, controller.getCurrentState().getTurnCount());
        assertEquals(PlayerId.P1, controller.getCurrentState().getCurrentPlayer().getId());
        assertTrue(controller.getCurrentState().getCurrentPlayer().isHuman());
        controller.shutdown();
    }

    @Test
    @DisplayName("4-Player 2 Human vs 2 AI lets P1 and P2 humans play before triggering P3 and P4 AIs")
    void fourPlayerTwoHumanTwoAiTurnFlow() throws InterruptedException {
        GameController controller = new GameController();
        controller.setAiStepDelayMs(0L);
        CountDownLatch roundDoneLatch = new CountDownLatch(1);
        controller.addListener(new GameEventListener() {
            @Override public void onStateChanged(GameState newState) {
                if (newState.getTurnCount() == 4) {
                    roundDoneLatch.countDown();
                }
            }
            @Override public void onInvalidMove(String reason) {}
            @Override public void onStatusMessage(String message) {}
            @Override public void onAIThinking(boolean thinking, SearchStats lastStats) {}
            @Override public void onGameOver(PlayerId winner) {}
        });

        controller.startNewGame(GameConfig.standardFourPlayer(
                9, 5, Map.of(PlayerId.P3, AILevel.EASY_GREEDY, PlayerId.P4, AILevel.EASY_GREEDY), 0));

        controller.handleHumanMove(Move.pawnMove(new Position(7, 4)));
        assertEquals(1, controller.getCurrentState().getTurnCount());
        assertEquals(PlayerId.P2, controller.getCurrentState().getCurrentPlayer().getId());
        assertTrue(controller.getCurrentState().getCurrentPlayer().isHuman());

        controller.handleHumanMove(Move.pawnMove(new Position(1, 4)));
        assertTrue(roundDoneLatch.await(5, TimeUnit.SECONDS), "P3/P4 AIs did not complete their turns in time");
        assertEquals(4, controller.getCurrentState().getTurnCount());
        assertEquals(PlayerId.P1, controller.getCurrentState().getCurrentPlayer().getId());
        assertTrue(controller.getCurrentState().getCurrentPlayer().isHuman());
        controller.shutdown();
    }

    @Test
    @DisplayName("AI vs AI paces consecutive turns and finishes cleanly without errors")
    void aiVsAiCompletesWithPacing() throws InterruptedException {
        GameController controller = new GameController();
        controller.setAiStepDelayMs(10L);
        CountDownLatch gameOverLatch = new CountDownLatch(1);
        AtomicReference<PlayerId> winnerRef = new AtomicReference<>();
        controller.addListener(new GameEventListener() {
            @Override public void onStateChanged(GameState newState) {}
            @Override public void onInvalidMove(String reason) {}
            @Override public void onStatusMessage(String message) {}
            @Override public void onAIThinking(boolean thinking, SearchStats lastStats) {}
            @Override public void onGameOver(PlayerId winner) {
                winnerRef.set(winner);
                gameOverLatch.countDown();
            }
        });

        controller.startNewGame(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, AILevel.EASY_GREEDY));
        assertTrue(gameOverLatch.await(5, TimeUnit.SECONDS), "AI vs AI did not finish in time");
        assertNotNull(winnerRef.get());
        assertEquals(14, controller.getCurrentState().getTurnCount());
        controller.shutdown();
    }

    @Test
    @DisplayName("AI vs AI supports asymmetric P1/P2 difficulties and P2 starting first")
    void asymmetricAiVsAiSupportsDifferentDifficultiesAndP2Start() throws InterruptedException {
        GameController controller = new GameController();
        controller.setAiStepDelayMs(0L);
        CountDownLatch twoMovesLatch = new CountDownLatch(1);
        controller.addListener(new GameEventListener() {
            @Override public void onStateChanged(GameState newState) {
                if (newState.getTurnCount() >= 2) {
                    twoMovesLatch.countDown();
                }
            }
            @Override public void onInvalidMove(String reason) {}
            @Override public void onStatusMessage(String message) {}
            @Override public void onAIThinking(boolean thinking, SearchStats lastStats) {}
            @Override public void onGameOver(PlayerId winner) {}
        });

        GameConfig config = new GameConfig(
                9, 2, 10, GameMode.AI_VS_AI,
                Map.of(PlayerId.P1, AILevel.EASY_GREEDY, PlayerId.P2, AILevel.EASY_RANDOM), 1);
        controller.startNewGame(config);
        assertTrue(twoMovesLatch.await(5, TimeUnit.SECONDS), "Asymmetric AI vs AI did not advance");
        assertEquals(AILevel.EASY_GREEDY, controller.getCurrentState().getPlayer(PlayerId.P1).getAiLevel());
        assertEquals(AILevel.EASY_RANDOM, controller.getCurrentState().getPlayer(PlayerId.P2).getAiLevel());
        controller.shutdown();
    }
}
