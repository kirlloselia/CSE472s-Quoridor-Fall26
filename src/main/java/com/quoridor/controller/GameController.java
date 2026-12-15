package com.quoridor.controller;

import com.quoridor.ai.AILevel;
import com.quoridor.ai.AIPlayer;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.PlayerId;
import com.quoridor.persistence.SaveLoadManager;
import com.quoridor.rules.MoveValidator;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Central orchestrator connecting the JavaFX UI, game rules, background AI threads,
 * Undo/Redo history, and JSON Save/Load persistence.
 * <p>
 * Assigned to: <b>Mark</b>
 */
public class GameController {

    private final MoveValidator moveValidator;
    private final UndoRedoManager undoRedoManager;
    private final SaveLoadManager saveLoadManager;
    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();
    private final Map<PlayerId, AIPlayer> aiPlayers = new EnumMap<>(PlayerId.class);
    private final ExecutorService aiExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "quoridor-ai-worker");
        t.setDaemon(true);
        return t;
    });

    private GameState currentState;
    private volatile boolean aiThinking = false;

    public GameController() {
        this(new MoveValidator(), new UndoRedoManager(), new SaveLoadManager());
    }

    public GameController(
            MoveValidator moveValidator,
            UndoRedoManager undoRedoManager,
            SaveLoadManager saveLoadManager) {
        this.moveValidator = Objects.requireNonNull(moveValidator);
        this.undoRedoManager = Objects.requireNonNull(undoRedoManager);
        this.saveLoadManager = Objects.requireNonNull(saveLoadManager);
    }

    public void addListener(GameEventListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void removeListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public MoveValidator getMoveValidator() {
        return moveValidator;
    }

    public boolean isAiThinking() {
        return aiThinking;
    }

    public boolean canUndo() {
        return !aiThinking && undoRedoManager.canUndo();
    }

    public boolean canRedo() {
        return !aiThinking && undoRedoManager.canRedo();
    }

    /**
     * Starts a new match with {@code config}, instantiating AI agents for non-human players.
     */
    public synchronized void startNewGame(GameConfig config) {
        // TODO(Mark):
        //  1. Create new GameState(config), clear undoRedoManager and aiPlayers.
        //  2. Populate aiPlayers map using createAI(level) for each AI entry in config.getAiLevels().
        //  3. Notify listeners: onStateChanged(currentState), onStatusMessage("New game started!").
        //  4. Call triggerAITurnIfNeeded() in case Player 1 is an AI.
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.startNewGame");
    }

    /**
     * Processes a move submitted by a human player via the GUI.
     */
    public synchronized void handleHumanMove(Move move) {
        // TODO(Mark):
        //  1. Ignore if currentState == null, aiThinking, currentState.isTerminal(), or !currentPlayer.isHuman().
        //  2. Check String reason = moveValidator.getInvalidMoveReason(currentState, move).
        //     If reason != null, notify onInvalidMove(reason) and return.
        //  3. Record state in undoRedoManager, applyMove(move), notify onStateChanged(currentState).
        //  4. If currentState.isTerminal(), notify onGameOver(winner) and return.
        //  5. Otherwise call triggerAITurnIfNeeded().
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.handleHumanMove");
    }

    /**
     * Dispatches background AI search on {@link #aiExecutor} if the active player is an AI.
     */
    protected void triggerAITurnIfNeeded() {
        // TODO(Mark):
        //  1. Check currentPlayer is not human and game is not terminal.
        //  2. Set aiThinking = true, notify onAIThinking(true, null).
        //  3. Take GameState snapshot = currentState.copy() and submit to aiExecutor:
        //     - Move aiMove = agent.chooseMove(snapshot);
        //     - Validate & apply move on synchronized(this), set aiThinking = false,
        //       notify onAIThinking(false, agent.getLastSearchStats()), onStateChanged,
        //       and either onGameOver or triggerAITurnIfNeeded() (for AI vs AI or 4P).
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.triggerAITurnIfNeeded");
    }

    /**
     * Undoes the last turn (in Human vs AI mode, undo back to the human's previous turn).
     */
    public synchronized void undo() {
        // TODO(Mark): Pop from undoRedoManager (twice if needed in HvAI so human plays again) and notify listeners.
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.undo");
    }

    public synchronized void redo() {
        // TODO(Mark): Redo via undoRedoManager and notify listeners.
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.redo");
    }

    /**
     * Resets the current game using the same {@link GameConfig} (Section 3.2).
     */
    public synchronized void resetGame() {
        // TODO(Mark): If currentState != null, call startNewGame(currentState.getConfig()).
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.resetGame");
    }

    public synchronized void saveGame(Path path) throws IOException {
        // TODO(Mark): Delegate to saveLoadManager.save(currentState, path) and notify onStatusMessage.
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.saveGame");
    }

    public synchronized void loadGame(Path path) throws IOException {
        // TODO(Mark): Load state via saveLoadManager.load(path), rebuild AI map from config,
        //  clear undoRedoManager, notify onStateChanged, and triggerAITurnIfNeeded().
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.loadGame");
    }

    protected AIPlayer createAI(AILevel level) {
        // TODO(Mark): Map AILevel -> RandomAI / GreedyAI / MinimaxAI / HardAI / MctsAI.
        throw new UnsupportedOperationException("TODO(Mark): Implement GameController.createAI");
    }

    public void shutdown() {
        aiExecutor.shutdownNow();
    }
}
