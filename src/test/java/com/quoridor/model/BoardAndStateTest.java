package com.quoridor.model;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PlayerId}, {@link Position}, {@link Wall}, {@link Board}, and {@link GameState}.
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
class BoardAndStateTest {

    @Test
    @DisplayName("Canonical starting positions and goal lines on 9x9 board")
    void startingPositionsAndGoals() {
        assertEquals(new Position(8, 4), PlayerId.P1.startingPosition(9));
        assertEquals(new Position(0, 4), PlayerId.P2.startingPosition(9));
        assertEquals(new Position(4, 0), PlayerId.P3.startingPosition(9));
        assertEquals(new Position(4, 8), PlayerId.P4.startingPosition(9));

        assertTrue(PlayerId.P1.isGoal(new Position(0, 0), 9));
        assertFalse(PlayerId.P1.isGoal(new Position(1, 4), 9));
        assertTrue(PlayerId.P2.isGoal(new Position(8, 7), 9));
        assertTrue(PlayerId.P3.isGoal(new Position(3, 8), 9));
        assertTrue(PlayerId.P4.isGoal(new Position(5, 0), 9));
    }

    @Test
    @DisplayName("Move equality and factory methods")
    void moveValueSemantics() {
        Move pawn = Move.pawnMove(new Position(7, 4));
        assertTrue(pawn.isPawnMove());
        assertFalse(pawn.isWallPlacement());

        Move wall = Move.wallPlacement(new Wall(3, 4, Orientation.HORIZONTAL));
        assertTrue(wall.isWallPlacement());
        assertEquals(new Wall(3, 4, Orientation.HORIZONTAL), wall.getWall());
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing Wall.conflictsWith")
    @DisplayName("Wall conflict detection covers duplicate, crossing, and partial overlap")
    void wallConflicts() {
        // TODO(Kirllos):
        //  Wall base = new Wall(4, 4, Orientation.HORIZONTAL);
        //  assertTrue(base.conflictsWith(new Wall(4, 4, Orientation.HORIZONTAL))); // duplicate
        //  assertTrue(base.conflictsWith(new Wall(4, 4, Orientation.VERTICAL)));   // crossing '+'
        //  assertTrue(base.conflictsWith(new Wall(4, 3, Orientation.HORIZONTAL))); // overlap left
        //  assertTrue(base.conflictsWith(new Wall(4, 5, Orientation.HORIZONTAL))); // overlap right
        //  assertFalse(base.conflictsWith(new Wall(4, 6, Orientation.HORIZONTAL))); // touching end-to-end is valid!
        //  assertFalse(base.conflictsWith(new Wall(3, 4, Orientation.VERTICAL)));   // perpendicular T is valid!
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing Board and GameState")
    @DisplayName("GameState deep copy is independent of original mutations")
    void deepCopyIndependence() {
        // TODO(Kirllos):
        //  1. Create GameState with standardTwoPlayer(HUMAN_VS_HUMAN, null).
        //  2. GameState copy = state.copy();
        //  3. Apply a pawn move and/or wall placement to copy.
        //  4. Assert original state's turnCount, pawn positions, and placedWalls are unchanged.
    }
}
