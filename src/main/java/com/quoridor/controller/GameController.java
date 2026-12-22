package com.quoridor.controller;

import com.quoridor.ai.AILevel;
import com.quoridor.ai.AIPlayer;
import com.quoridor.ai.GreedyAI;
import com.quoridor.ai.HardAI;
import com.quoridor.ai.MinimaxAI;
import com.quoridor.ai.RandomAI;
import com.quoridor.ai.SearchStats;
import com.quoridor.ai.TimeBudget;
import com.quoridor.ai.advanced.MctsAI;
import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Wall;
import com.quoridor.persistence.SaveLoadManager;
import com.quoridor.rules.MoveValidator;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Central orchestrator connecting the JavaFX UI, rules, background AI thread,
 * Undo/Redo history, and JSON Save/Load persistence.
 * @author Ahmed
 */
public class GameController {

    public static final long DEFAULT_MULTI_AI_STEP_MS = 350L;
    private static final long FOUR_PLAYER_AI_LIMIT_MS = 1000L;

    private final MoveValidator moveValidator = new MoveValidator();
    private final UndoRedoManager undoRedoManager = new UndoRedoManager();
    private final SaveLoadManager saveLoadManager = new SaveLoadManager();
    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();
    private final Map<PlayerId, AIPlayer> aiPlayers = new EnumMap<>(PlayerId.class);
    private final ExecutorService aiExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "quoridor-ai-worker");
        t.setDaemon(true);
        return t;
    });

    private GameState currentState;
    private volatile boolean aiThinking;
    private volatile long aiStepDelayMs = DEFAULT_MULTI_AI_STEP_MS;
    private long sessionId; // Bumped on new/reset/load/undo to discard stale background AI moves.

    public void addListener(GameEventListener listener) { listeners.add(Objects.requireNonNull(listener)); }
    public GameState getCurrentState() { return currentState; }
    public MoveValidator getMoveValidator() { return moveValidator; }
    public boolean isAiThinking() { return aiThinking; }
    public void setAiStepDelayMs(long ms) { this.aiStepDelayMs = Math.max(0L, ms); }
    public boolean canUndo() { return !aiThinking && undoRedoManager.canUndo(); }
    public boolean canRedo() { return !aiThinking && undoRedoManager.canRedo(); }
    public synchronized void undo() { applyHistoryStep(true); }
    public synchronized void redo() { applyHistoryStep(false); }
    public synchronized void shutdown() { sessionId++; aiExecutor.shutdownNow(); }

    /** Thread-safe wall preview check: validates on a copy only during an idle human turn. */
    public synchronized boolean isWallLegalForCurrentHuman(Wall wall) {
        if (wall == null || currentState == null || aiThinking || currentState.isTerminal()
                || !currentState.getCurrentPlayer().isHuman()) return false;
        return moveValidator.isValidMove(currentState.copy(), Move.wallPlacement(wall));
    }

    public synchronized void startNewGame(GameConfig config) {
        Objects.requireNonNull(config, "config must not be null");
        resetSession(config, new GameState(config));
        notifyStateChanged(currentState);
        status("New match started: " + config.getGameMode().getDisplayName() + " (" + config.getBoardSize() + "x" + config.getBoardSize() + ")");
        triggerAITurnIfNeeded();
    }

    public synchronized void handleHumanMove(Move move) {
        if (currentState == null || aiThinking || currentState.isTerminal() || !currentState.getCurrentPlayer().isHuman()) return;
        String reason = moveValidator.getInvalidMoveReason(currentState, move);
        if (reason != null) { notifyListeners(l -> l.onInvalidMove(reason)); return; }
        commitMove(move, null);
    }

    protected synchronized void triggerAITurnIfNeeded() {
        if (currentState == null || currentState.isTerminal() || currentState.getCurrentPlayer().isHuman()) return;
        Player active = currentState.getCurrentPlayer();
        AIPlayer agent = aiPlayers.computeIfAbsent(active.getId(), id -> createAI(active.getAiLevel(), currentState.getConfig()));
        long activeSession = sessionId;
        boolean multiAi = aiPlayers.size() > 1;
        GameState snapshot = currentState.copy(); // Isolate background AI from live UI state.
        aiThinking = true;
        aiStatus(true, null);
        aiExecutor.submit(() -> runAiTurn(agent, snapshot, activeSession, multiAi));
    }

    private void runAiTurn(AIPlayer agent, GameState snapshot, long activeSession, boolean multiAi) {
        long startMs = System.currentTimeMillis();
        Move aiMove;
        SearchStats stats;
        try {
            aiMove = agent.chooseMove(snapshot);
            stats = agent.getLastSearchStats();
        } catch (Exception ex) {
            synchronized (this) {
                if (activeSession == sessionId) { aiThinking = false; aiStatus(false, null); status("AI error: " + ex.getMessage()); }
            }
            return;
        }
        if (multiAi && !sleepStepDelay(startMs)) return;
        synchronized (this) {
            if (activeSession != sessionId || currentState == null || currentState.isTerminal()) return;
            String invalidReason = moveValidator.getInvalidMoveReason(currentState, aiMove);
            aiThinking = false;
            aiStatus(false, stats);
            if (invalidReason != null) { notifyListeners(l -> l.onInvalidMove("AI produced invalid move: " + invalidReason)); return; }
            commitMove(aiMove, agent.getName() + " played " + aiMove + ".");
        }
    }

    private void commitMove(Move move, String movePrefix) {
        undoRedoManager.recordState(currentState);
        currentState.applyMove(move);
        notifyStateChanged(currentState);
        if (currentState.isTerminal()) { PlayerId winner = currentState.getWinner(); notifyListeners(l -> l.onGameOver(winner)); return; }
        String next = currentState.getCurrentPlayer().getId().getDisplayName() + "'s turn.";
        status(movePrefix == null ? next : movePrefix + " " + next);
        triggerAITurnIfNeeded();
    }

    private boolean sleepStepDelay(long startMs) {
        long remaining = aiStepDelayMs - (System.currentTimeMillis() - startMs);
        if (remaining <= 0L) return true;
        try { Thread.sleep(remaining); return true; }
        catch (InterruptedException ie) { Thread.currentThread().interrupt(); return false; }
    }

    private void applyHistoryStep(boolean isUndo) {
        BooleanSupplier hasMore = isUndo ? undoRedoManager::canUndo : undoRedoManager::canRedo;
        if (currentState == null || aiThinking || !hasMore.getAsBoolean()) return;
        Function<GameState, Optional<GameState>> step = isUndo ? undoRedoManager::undo : undoRedoManager::redo;
        sessionId++;
        Optional<GameState> target = step.apply(currentState);
        while (target.isPresent() && !target.get().getCurrentPlayer().isHuman() && hasMore.getAsBoolean()) {
            target = step.apply(target.get());
        }
        if (target.isEmpty()) return;
        currentState = target.get();
        notifyStateChanged(currentState);
        if (!isUndo && currentState.isTerminal()) { PlayerId w = currentState.getWinner(); notifyListeners(l -> l.onGameOver(w)); return; }
        status(isUndo ? "Undo applied. " + currentState.getCurrentPlayer().getId().getDisplayName() + "'s turn." : "Redo applied.");
        if (!currentState.isTerminal() && !currentState.getCurrentPlayer().isHuman()) triggerAITurnIfNeeded();
    }

    public synchronized void resetGame() { if (currentState != null) startNewGame(currentState.getConfig()); }

    public synchronized void saveGame(Path path) throws IOException {
        if (currentState == null) throw new IllegalStateException("No active game to save");
        saveLoadManager.save(currentState, path);
        status("Game saved to " + path.getFileName());
    }

    public synchronized void loadGame(Path path) throws IOException {
        GameState loaded = saveLoadManager.load(path);
        resetSession(loaded.getConfig(), loaded);
        notifyStateChanged(currentState);
        status("Loaded game from " + path.getFileName());
        if (currentState.isTerminal()) { PlayerId w = currentState.getWinner(); notifyListeners(l -> l.onGameOver(w)); }
        else triggerAITurnIfNeeded();
    }

    /** Caps timed AIs to 1000ms in 4-player mode (~3s/round) and 2000ms in 2-player mode. */
    protected AIPlayer createAI(AILevel level, GameConfig config) {
        if (level == null) return new RandomAI();
        long limitMs = (config != null && config.getPlayerCount() > 2) ? FOUR_PLAYER_AI_LIMIT_MS : TimeBudget.DEFAULT_HARD_AI_LIMIT_MS;
        return switch (level) {
            case EASY_RANDOM -> new RandomAI();
            case EASY_GREEDY -> new GreedyAI();
            case MEDIUM -> new MinimaxAI();
            case HARD -> new HardAI(limitMs, 20, new HeuristicEvaluator(), new MoveValidator(), true, false, false, true);
            case BONUS_MCTS -> new MctsAI(limitMs, MctsAI.DEFAULT_EXPLORATION_C, new MoveValidator(), new HeuristicEvaluator());
        };
    }

    private void resetSession(GameConfig config, GameState state) {
        sessionId++;
        aiThinking = false;
        undoRedoManager.clear();
        aiPlayers.clear();
        config.getAiLevels().forEach((id, lvl) -> { if (lvl != null) aiPlayers.put(id, createAI(lvl, config)); });
        currentState = state;
    }

    private void notifyListeners(Consumer<GameEventListener> action) { listeners.forEach(action); }
    private void notifyStateChanged(GameState state) { GameState snap = state.copy(); notifyListeners(l -> l.onStateChanged(snap)); }
    private void status(String msg) { notifyListeners(l -> l.onStatusMessage(msg)); }
    private void aiStatus(boolean thinking, SearchStats stats) { notifyListeners(l -> l.onAIThinking(thinking, stats)); }
}
