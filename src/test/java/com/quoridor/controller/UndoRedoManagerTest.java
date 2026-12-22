package com.quoridor.controller;

import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Bonus {@link UndoRedoManager}.
 * @author Ahmed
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
    @DisplayName("Push, undo, redo ordering and clearing redo stack on new move")
    void undoRedoLifecycle() {
        UndoRedoManager manager = new UndoRedoManager();
        GameState s0 = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));

        manager.recordState(s0);
        GameState s1 = s0.copy().applyMove(Move.pawnMove(new Position(7, 4)));

        manager.recordState(s1);
        GameState s2 = s1.copy().applyMove(Move.pawnMove(new Position(1, 4)));

        GameState undoneTo1 = manager.undo(s2).orElseThrow();
        assertEquals(1, undoneTo1.getTurnCount());
        assertTrue(manager.canRedo());

        GameState redoneTo2 = manager.redo(undoneTo1).orElseThrow();
        assertEquals(2, redoneTo2.getTurnCount());

        GameState undoneAgain = manager.undo(redoneTo2).orElseThrow();
        manager.recordState(undoneAgain); // branching move clears redo stack
        assertFalse(manager.canRedo());
    }
}
