package com.quoridor.rules;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link MoveValidator} covering all Section 2 rules and edge cases.
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
class MoveValidatorTest {

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing MoveValidator")
    @DisplayName("Initial 9x9 pawn has 3 legal orthogonal moves (up, left, right)")
    void initialOrthogonalMoves() {
        // TODO(Kirllos): Assert P1 at (8,4) can move to (7,4), (8,3), and (8,5).
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing MoveValidator")
    @DisplayName("Straight jump over adjacent opponent pawn when no wall blocks behind")
    void straightJumpOverOpponent() {
        // TODO(Kirllos):
        //  1. Position P1 at (4,4) and P2 at (3,4) with no walls.
        //  2. Assert P1's legal pawn moves include (2,4) (straight jump) and do NOT include (3,4).
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing MoveValidator")
    @DisplayName("Diagonal jumps allowed when wall or board edge blocks straight jump")
    void diagonalJumpWhenStraightBlocked() {
        // TODO(Kirllos):
        //  Case A: P1 at (4,4), P2 at (3,4), horizontal wall behind P2 between row 2 and 3.
        //          Assert legal pawn moves include (3,3) and (3,5).
        //  Case B: P1 at (1,4), P2 at (0,4) (board edge behind P2).
        //          Assert legal pawn moves include (0,3) and (0,5).
        //  Case C: Add vertical wall blocking (3,4)->(3,5); assert (3,5) is excluded while (3,3) remains legal.
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing MoveValidator")
    @DisplayName("Wall blocking last remaining path is rejected with descriptive reason")
    void pathRuleRejectsBlockingWall() {
        // TODO(Kirllos):
        //  1. Construct near-sealed wall line leaving only 1 gap.
        //  2. Test placing the closing wall -> assert isValidMove == false and getInvalidMoveReason != null.
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing MoveValidator")
    @DisplayName("Player with zero walls remaining cannot place a wall")
    void zeroWallsRejected() {
        // TODO(Kirllos): Set player wallsRemaining = 0 and assert any WALL_PLACE move is invalid.
    }
}
