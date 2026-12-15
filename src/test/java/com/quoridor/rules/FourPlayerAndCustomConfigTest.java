package com.quoridor.rules;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Bonus Section 5 features: 4-player mode and custom board sizes / wall counts.
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
class FourPlayerAndCustomConfigTest {

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing 4-player GameState and MoveValidator")
    @DisplayName("4-player mode initializes P1..P4 on four edges with 5 walls each and cycles turns")
    void fourPlayerSetupAndTurnOrder() {
        // TODO(Kirllos):
        //  1. Create GameConfig.standardFourPlayer(9, 5, Map.of()).
        //  2. Assert 4 players at (8,4), (0,4), (4,0), (4,8) each with 5 walls.
        //  3. Apply 4 moves and verify turn cycles P1 -> P2 -> P3 -> P4 -> P1.
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing custom board sizes")
    @DisplayName("Custom 5x5 and 7x7 boards compute valid wall bounds and goal lines")
    void customBoardSizes() {
        // TODO(Kirllos):
        //  1. Test 5x5 board: valid wall anchors are 0..3; P1 goal is row 0; shortest path = 4.
        //  2. Test invalid even board size (e.g., 6) throws IllegalArgumentException.
    }
}
