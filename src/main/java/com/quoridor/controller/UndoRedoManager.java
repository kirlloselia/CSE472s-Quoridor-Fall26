package com.quoridor.controller;

import com.quoridor.model.GameState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Bonus Undo/Redo Manager using deep-copied {@link GameState} snapshots (Section 5).
 * <p>
 * Assigned to: <b>Mark</b>
 */
public class UndoRedoManager {

    private final Deque<GameState> undoStack = new ArrayDeque<>();
    private final Deque<GameState> redoStack = new ArrayDeque<>();

    /**
     * Saves a snapshot before applying a new move and clears the redo history.
     */
    public void recordState(GameState stateBeforeMove) {
        // TODO(Mark): Push stateBeforeMove.copy() onto undoStack and clear redoStack.
        throw new UnsupportedOperationException("TODO(Mark): Implement UndoRedoManager.recordState");
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * Restores the most recent previous state, pushing {@code currentState} onto the redo stack.
     */
    public Optional<GameState> undo(GameState currentState) {
        // TODO(Mark): If !canUndo() return Optional.empty().
        //  Push currentState.copy() onto redoStack and return Optional.of(undoStack.pop()).
        throw new UnsupportedOperationException("TODO(Mark): Implement UndoRedoManager.undo");
    }

    /**
     * Re-applies the most recently undone state, pushing {@code currentState} onto the undo stack.
     */
    public Optional<GameState> redo(GameState currentState) {
        // TODO(Mark): If !canRedo() return Optional.empty().
        //  Push currentState.copy() onto undoStack and return Optional.of(redoStack.pop()).
        throw new UnsupportedOperationException("TODO(Mark): Implement UndoRedoManager.redo");
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
