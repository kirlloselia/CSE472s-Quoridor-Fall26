package com.quoridor.ui;

import com.quoridor.ai.AILevel;
import com.quoridor.ai.SearchStats;
import com.quoridor.controller.GameController;
import com.quoridor.controller.GameEventListener;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.PlayerId;
import javafx.application.Platform;
import javafx.scene.layout.BorderPane;

import java.util.Objects;

/**
 * Primary JavaFX container connecting {@link BoardCanvas}, {@link HudPanel},
 * {@link SetupDialog}, and {@link GameController}.
 * <p>
 * Assigned to: <b>Andro</b>
 */
public class MainWindow extends BorderPane implements GameEventListener {

    private final GameController controller;
    private final BoardCanvas boardCanvas;
    private final HudPanel hudPanel;

    public MainWindow(GameController controller) {
        this.controller = Objects.requireNonNull(controller);
        this.boardCanvas = new BoardCanvas(640);
        this.hudPanel = new HudPanel();

        setCenter(boardCanvas);
        setRight(hudPanel);
        getStyleClass().add("main-window");

        wireActions();
        controller.addListener(this);
    }

    private void wireActions() {
        // TODO(Andro):
        //  1. Wire boardCanvas.setOnMoveSelected(controller::handleHumanMove).
        //  2. Wire HUD buttons: Move/Wall mode toggles, Rotate, Undo, Redo, Reset,
        //     New Game (opens SetupDialog), Save / Load (opens FileChooser -> controller.saveGame/loadGame).
        //  3. Register Scene keyboard shortcuts (R -> rotate wall, Ctrl+Z -> undo, Ctrl+Y -> redo).
    }

    /**
     * Starts an initial default match after the stage is shown.
     */
    public void startDefaultMatch() {
        // TODO(Andro): Once Kirllos & Mark implement startNewGame, call:
        //  controller.startNewGame(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_AI, AILevel.MEDIUM));
    }

    @Override
    public void onStateChanged(GameState newState) {
        Platform.runLater(() -> {
            // TODO(Andro): Compute legalPawnMoves for human player (if human's turn),
            //  update boardCanvas.updateState(...) and hudPanel.updateFromState(...).
        });
    }

    @Override
    public void onInvalidMove(String reason) {
        Platform.runLater(() -> hudPanel.showStatusMessage(reason, true));
    }

    @Override
    public void onStatusMessage(String message) {
        Platform.runLater(() -> hudPanel.showStatusMessage(message, false));
    }

    @Override
    public void onAIThinking(boolean thinking, SearchStats lastStats) {
        Platform.runLater(() -> hudPanel.updateAIThinking(thinking, lastStats));
    }

    @Override
    public void onGameOver(PlayerId winner) {
        Platform.runLater(() -> {
            // TODO(Andro): Show clear winner announcement banner/alert with option to Reset or New Game.
            hudPanel.showStatusMessage("Winner: " + winner.getDisplayName() + "!", false);
        });
    }
}
