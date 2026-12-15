package com.quoridor.ui;

import com.quoridor.ai.SearchStats;
import com.quoridor.model.GameState;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

/**
 * Side HUD displaying turn indicator, remaining wall counts, AI search telemetry,
 * game messages/errors, and action controls (Section 3.2 + Bonus controls).
 * <p>
 * Assigned to: <b>Andro</b>
 */
public class HudPanel extends VBox {

    private final Label turnLabel = new Label("Turn: -");
    private final Label wallsLabel = new Label("Walls Remaining: -");
    private final Label statusLabel = new Label("Start a new game to play.");
    private final Label aiStatsLabel = new Label("AI Stats: -");

    private final ToggleButton moveModeButton = new ToggleButton("Move Pawn");
    private final ToggleButton wallModeButton = new ToggleButton("Place Wall");
    private final Button rotateWallButton = new Button("Rotate Wall (R)");
    private final Button undoButton = new Button("Undo (Ctrl+Z)");
    private final Button redoButton = new Button("Redo (Ctrl+Y)");
    private final Button saveButton = new Button("Save Game");
    private final Button loadButton = new Button("Load Game");
    private final Button resetButton = new Button("Reset");
    private final Button newGameButton = new Button("New Game");

    public HudPanel() {
        super(10);
        setPadding(new Insets(16));
        getStyleClass().add("hud-panel");
        buildLayout();
    }

    private void buildLayout() {
        // TODO(Andro): Group buttons cleanly into ToggleGroup, HBoxes, titled sections
        //  ("Match Status", "Controls", "Game Actions"), and apply CSS style classes from theme.css.
        getChildren().addAll(
                turnLabel,
                wallsLabel,
                statusLabel,
                aiStatsLabel,
                moveModeButton,
                wallModeButton,
                rotateWallButton,
                undoButton,
                redoButton,
                saveButton,
                loadButton,
                resetButton,
                newGameButton
        );
    }

    public void updateFromState(GameState state, boolean canUndo, boolean canRedo) {
        // TODO(Andro): Update turnLabel, wallsLabel (for 2 or 4 players), and enable/disable Undo/Redo buttons.
    }

    public void showStatusMessage(String message, boolean isError) {
        // TODO(Andro): Update statusLabel text and toggle error CSS class.
    }

    public void updateAIThinking(boolean thinking, SearchStats lastStats) {
        // TODO(Andro): Show "AI thinking..." indicator or format nodesVisited/depth/timeElapsedMs.
    }

    public ToggleButton getMoveModeButton() {
        return moveModeButton;
    }

    public ToggleButton getWallModeButton() {
        return wallModeButton;
    }

    public Button getRotateWallButton() {
        return rotateWallButton;
    }

    public Button getUndoButton() {
        return undoButton;
    }

    public Button getRedoButton() {
        return redoButton;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getLoadButton() {
        return loadButton;
    }

    public Button getResetButton() {
        return resetButton;
    }

    public Button getNewGameButton() {
        return newGameButton;
    }
}
