package com.quoridor.ui;

import com.quoridor.ai.SearchStats;
import com.quoridor.controller.GameController;
import com.quoridor.controller.GameEventListener;
import com.quoridor.model.GameState;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Primary JavaFX container connecting {@link BoardCanvas}, {@link HudPanel},
 * {@link SetupDialog}, and {@link GameController}.
 * @author Andro
 */
public class MainWindow extends BorderPane implements GameEventListener {

    private final GameController controller;
    private final BoardCanvas boardCanvas = new BoardCanvas(640);
    private final HudPanel hudPanel = new HudPanel();

    public MainWindow(GameController controller) {
        this.controller = Objects.requireNonNull(controller);
        setCenter(boardCanvas);
        setRight(hudPanel);
        getStyleClass().add("main-window");
        wireActions();
        controller.addListener(this);
        boardCanvas.redraw();
    }

    private void wireActions() {
        boardCanvas.setOnMoveSelected(controller::handleHumanMove);
        // Validate hover previews on a synchronized snapshot via GameController for thread safety.
        boardCanvas.setWallValidityChecker(controller::isWallLegalForCurrentHuman);
        boardCanvas.setOnOrientationChanged(hudPanel::updateWallOrientationLabel);
        hudPanel.getMoveModeButton().setOnAction(e -> setWallMode(false));
        hudPanel.getWallModeButton().setOnAction(e -> setWallMode(true));
        hudPanel.getRotateWallButton().setOnAction(e -> boardCanvas.toggleWallOrientation());
        hudPanel.getUndoButton().setOnAction(e -> controller.undo());
        hudPanel.getRedoButton().setOnAction(e -> controller.redo());
        hudPanel.getResetButton().setOnAction(e -> controller.resetGame());
        hudPanel.getNewGameButton().setOnAction(e -> openNewGameDialog());
        hudPanel.getSaveButton().setOnAction(e -> handleSave());
        hudPanel.getLoadButton().setOnAction(e -> handleLoad());
    }

    private void setWallMode(boolean wallMode) {
        (wallMode ? hudPanel.getWallModeButton() : hudPanel.getMoveModeButton()).setSelected(true);
        boardCanvas.setInteractionMode(wallMode
                ? BoardCanvas.InteractionMode.PLACE_WALL : BoardCanvas.InteractionMode.MOVE_PAWN);
    }

    private Window ownerWindow() { return getScene() != null ? getScene().getWindow() : null; }

    private void setOwner(Dialog<?> dialog) {
        Window owner = ownerWindow();
        if (owner != null) dialog.initOwner(owner);
    }

    private boolean openNewGameDialog() {
        SetupDialog dialog = new SetupDialog();
        setOwner(dialog);
        return dialog.showAndWait().map(config -> { controller.startNewGame(config); return true; }).orElse(false);
    }

    /** Registers basic action shortcuts (1/2 mode switch, R rotate, Ctrl+Z/Y/S/O/N/R). */
    public void registerShortcuts(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.isControlDown()) {
                switch (e.getCode()) {
                    case Z -> { controller.undo(); e.consume(); }
                    case Y -> { controller.redo(); e.consume(); }
                    case S -> { handleSave(); e.consume(); }
                    case O -> { handleLoad(); e.consume(); }
                    case N -> { openNewGameDialog(); e.consume(); }
                    case R -> { controller.resetGame(); e.consume(); }
                    default -> {}
                }
                return;
            }
            if (e.isAltDown() || e.isMetaDown()) return;
            switch (e.getCode()) {
                case R -> { boardCanvas.toggleWallOrientation(); e.consume(); }
                case DIGIT1, NUMPAD1 -> { setWallMode(false); e.consume(); }
                case DIGIT2, NUMPAD2 -> { setWallMode(true); e.consume(); }
                default -> {}
            }
        });
    }

    /** Prompts the user at startup to configure a new match or load an existing save file. */
    public void showStartupMenu() {
        while (controller.getCurrentState() == null) {
            Alert welcome = new Alert(Alert.AlertType.NONE);
            setOwner(welcome);
            welcome.setTitle("Quoridor AI — Start");
            welcome.setHeaderText("Welcome to Quoridor AI");
            welcome.setContentText("Choose New Game to configure players, difficulty, and board settings, or Load Game to resume a saved match.");
            welcome.setResizable(true);
            welcome.getDialogPane().setMinWidth(Region.USE_PREF_SIZE);
            welcome.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            ButtonType newGameBtn = new ButtonType("New Game", ButtonBar.ButtonData.OK_DONE);
            ButtonType loadGameBtn = new ButtonType("Load Game", ButtonBar.ButtonData.OTHER);
            ButtonType closeBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            welcome.getButtonTypes().setAll(newGameBtn, loadGameBtn, closeBtn);
            ButtonType choice = welcome.showAndWait().orElse(closeBtn);
            if (choice == closeBtn || (choice == newGameBtn && openNewGameDialog()) || (choice == loadGameBtn && handleLoad())) {
                return;
            }
        }
    }

    private FileChooser createJsonChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Quoridor Save (*.json)", "*.json"));
        return chooser;
    }

    private void handleSave() {
        if (controller.getCurrentState() == null) {
            hudPanel.showStatusMessage("Start or load a game before saving.", true);
            return;
        }
        FileChooser chooser = createJsonChooser("Save Quoridor Game");
        chooser.setInitialFileName("quoridor_save.json");
        File file = chooser.showSaveDialog(ownerWindow());
        if (file != null) {
            try { controller.saveGame(file.toPath()); }
            catch (IOException ex) { hudPanel.showStatusMessage("Save failed: " + ex.getMessage(), true); }
        }
    }

    private boolean handleLoad() {
        File file = createJsonChooser("Load Quoridor Game").showOpenDialog(ownerWindow());
        if (file != null) {
            try { controller.loadGame(file.toPath()); return true; }
            catch (IOException ex) { hudPanel.showStatusMessage("Load failed: " + ex.getMessage(), true); }
        }
        return false;
    }

    @Override
    public void onStateChanged(GameState newState) {
        Platform.runLater(() -> {
            List<Position> legal = (newState != null && !newState.isTerminal() && newState.getCurrentPlayer().isHuman())
                    ? controller.getMoveValidator().getLegalPawnMoves(newState, newState.getCurrentPlayer().getId())
                    : Collections.emptyList();
            boardCanvas.updateState(newState, legal);
            hudPanel.updateFromState(newState, controller.canUndo(), controller.canRedo());
        });
    }

    @Override public void onInvalidMove(String reason) { Platform.runLater(() -> hudPanel.showStatusMessage(reason, true)); }
    @Override public void onStatusMessage(String msg) { Platform.runLater(() -> hudPanel.showStatusMessage(msg, false)); }
    @Override public void onAIThinking(boolean thinking, SearchStats stats) { Platform.runLater(() -> hudPanel.updateAIThinking(thinking, stats)); }

    @Override
    public void onGameOver(PlayerId winner) {
        Platform.runLater(() -> {
            String msg = winner.getDisplayName() + " wins the match!";
            hudPanel.showStatusMessage(msg, false);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            setOwner(alert);
            alert.setTitle("Game Over");
            alert.setHeaderText(msg);
            alert.setContentText("Click Reset Match to play again or New Game to change settings.");
            ButtonType resetType = new ButtonType("Reset Match");
            alert.getButtonTypes().setAll(resetType, ButtonType.OK);
            alert.showAndWait().ifPresent(choice -> { if (choice == resetType) controller.resetGame(); });
        });
    }
}
