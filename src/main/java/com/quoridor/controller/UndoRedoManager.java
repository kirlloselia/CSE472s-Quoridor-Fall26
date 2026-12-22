package com.quoridor.controller;

import com.quoridor.model.GameState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Bonus Undo/Redo Manager using deep-copied {@link GameState} snapshots.
 * @author Ahmed
 */
public class UndoRedoManager {

    private final Deque<GameState> undoStack = new ArrayDeque<>();
    private final Deque<GameState> redoStack = new ArrayDeque<>();

    public void recordState(GameState stateBeforeMove) {
        if (stateBeforeMove == null) throw new IllegalArgumentException("stateBeforeMove must not be null");
        undoStack.push(stateBeforeMove.copy());
        redoStack.clear();
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }
    public void clear() { undoStack.clear(); redoStack.clear(); }

    public Optional<GameState> undo(GameState currentState) {
        if (!canUndo()) return Optional.empty();
        redoStack.push(currentState.copy());
        return Optional.of(undoStack.pop());
    }

    public Optional<GameState> redo(GameState currentState) {
        if (!canRedo()) return Optional.empty();
        undoStack.push(currentState.copy());
        return Optional.of(redoStack.pop());
    }
}
