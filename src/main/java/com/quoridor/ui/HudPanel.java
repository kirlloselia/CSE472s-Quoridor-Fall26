package com.quoridor.ui;

import com.quoridor.ai.AILevel;
import com.quoridor.ai.SearchStats;
import com.quoridor.model.GameState;
import com.quoridor.model.Orientation;
import com.quoridor.model.Player;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Side HUD displaying turn indicator, remaining wall counts, AI search telemetry,
 * game messages/errors, and action controls.
 * @author Andro
 */
public class HudPanel extends VBox {

    private final Label titleLabel = new Label("QUORIDOR AI");
    private final Label turnLabel = new Label("Turn: -");
    private final Label wallsLabel = new Label("Walls Remaining:\n-");
    private final Label statusLabel = new Label("Start a new game to play.");
    private final Label aiStatsLabel = new Label("AI Stats: -");

    private final ToggleGroup modeGroup = new ToggleGroup();
    private final ToggleButton moveModeButton = new ToggleButton("Move Pawn (1)");
    private final ToggleButton wallModeButton = new ToggleButton("Place Wall (2)");
    private final Button rotateWallButton = new Button("Rotate Wall: HORIZONTAL (R)");
    private final Button undoButton = new Button("Undo (Ctrl+Z)");
    private final Button redoButton = new Button("Redo (Ctrl+Y)");
    private final Button saveButton = new Button("Save (Ctrl+S)");
    private final Button loadButton = new Button("Load (Ctrl+O)");
    private final Button resetButton = new Button("Reset (Ctrl+R)");
    private final Button newGameButton = new Button("New Game (Ctrl+N)");

    public HudPanel() {
        super(10);
        setPadding(new Insets(16));
        getStyleClass().add("hud-panel");
        buildLayout();
    }

    private void buildLayout() {
        titleLabel.getStyleClass().add("hud-title");
        turnLabel.getStyleClass().add("turn-banner");
        turnLabel.setWrapText(true);
        wallsLabel.setWrapText(true);
        statusLabel.setWrapText(true);
        statusLabel.getStyleClass().add("status-info");
        aiStatsLabel.setWrapText(true);
        moveModeButton.setToggleGroup(modeGroup);
        wallModeButton.setToggleGroup(modeGroup);
        moveModeButton.setSelected(true);
        newGameButton.getStyleClass().add("primary-button");
        undoButton.setDisable(true);
        redoButton.setDisable(true);

        getChildren().addAll(
                titleLabel, new Separator(), turnLabel, wallsLabel, aiStatsLabel, new Separator(),
                new Label("Action Mode"), equalRow(moveModeButton, wallModeButton), rotateWallButton, new Separator(),
                equalRow(undoButton, redoButton), equalRow(saveButton, loadButton), resetButton, newGameButton,
                new Separator(), statusLabel);
    }

    private static HBox equalRow(ButtonBase... buttons) {
        for (ButtonBase b : buttons) HBox.setHgrow(b, Priority.ALWAYS);
        return new HBox(8, buttons);
    }

    public void updateFromState(GameState state, boolean canUndo, boolean canRedo) {
        if (state == null) return;
        if (state.isTerminal()) {
            turnLabel.setText("Winner: " + state.getWinner().getDisplayName() + "!");
        } else {
            Player curr = state.getCurrentPlayer();
            String ctrl = curr.isHuman() ? "Human" : (curr.getAiLevel() != null ? curr.getAiLevel().getDisplayName() : "AI");
            turnLabel.setText("Turn " + (state.getTurnCount() + 1) + ": " + curr.getId().getDisplayName() + " (" + ctrl + ")");
        }
        StringBuilder sb = new StringBuilder("Walls Remaining:\n");
        for (Player p : state.getAllPlayers()) {
            sb.append("  ").append(p.getId().name()).append(" (")
                    .append(p.isHuman() ? "Human" : shortAiLabel(p.getAiLevel())).append("): ")
                    .append(p.getWallsRemaining()).append('\n');
        }
        wallsLabel.setText(sb.toString().trim());
        undoButton.setDisable(!canUndo);
        redoButton.setDisable(!canRedo);
    }

    private static String shortAiLabel(AILevel level) {
        if (level == null) return "AI";
        return switch (level) {
            case EASY_RANDOM -> "Random";
            case EASY_GREEDY -> "Greedy";
            case MEDIUM -> "Medium";
            case HARD -> "Hard";
            case BONUS_MCTS -> "MCTS";
        };
    }

    public void showStatusMessage(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-error", "status-info");
        statusLabel.getStyleClass().add(isError ? "status-error" : "status-info");
    }

    public void updateAIThinking(boolean thinking, SearchStats lastStats) {
        if (thinking) {
            aiStatsLabel.setText("AI Status: Thinking...");
            undoButton.setDisable(true);
            redoButton.setDisable(true);
        } else if (lastStats != null) {
            aiStatsLabel.setText(String.format("Last AI Search: depth=%d | nodes=%d | time=%dms",
                    lastStats.depthReached(), lastStats.nodesVisited(), lastStats.timeElapsedMs()));
        }
    }

    public void updateWallOrientationLabel(Orientation o) { rotateWallButton.setText("Rotate Wall: " + o.name() + " (R)"); }
    public ToggleButton getMoveModeButton() { return moveModeButton; }
    public ToggleButton getWallModeButton() { return wallModeButton; }
    public Button getRotateWallButton() { return rotateWallButton; }
    public Button getUndoButton() { return undoButton; }
    public Button getRedoButton() { return redoButton; }
    public Button getSaveButton() { return saveButton; }
    public Button getLoadButton() { return loadButton; }
    public Button getResetButton() { return resetButton; }
    public Button getNewGameButton() { return newGameButton; }
}
