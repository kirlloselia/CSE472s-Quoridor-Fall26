package com.quoridor.controller;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Bonus {@link UndoRedoManager}.
 * <p>
 * Assigned to: <b>Mark</b>
 */
class UndoRedoManagerTest {

    @Test
    @DisplayName("New UndoRedoManager starts with empty undo and redo stacks")
    void initiallyEmpty() {
        UndoRedoManager manager = new UndoRedoManager();
        assertFalse(manager.canUndo());
        assertFalse(manager.canRedo());
    }

    @Test
    @Disabled("TODO(Mark): Enable after implementing UndoRedoManager and GameState.copy")
    @DisplayName("Push, undo, redo ordering and clearing redo stack on new move")
    void undoRedoLifecycle() {
        // TODO(Mark):
        //  1. Record state S0, move to S1, record S1, move to S2.
        //  2. Undo from S2 -> restores S1, canRedo() == true.
        //  3. Redo from S1 -> restores S2.
        //  4. Undo from S2 -> restores S1, then recordState(S1) for a branching move -> assert !canRedo().
    }
}
