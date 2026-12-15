package com.quoridor.ai.advanced;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link MoveOrderer} and {@link OpeningBook}.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
class MoveOrdererTest {

    @Test
    @Disabled("TODO(Ahmed): Enable after implementing MoveOrderer")
    @DisplayName("PV / TT move is ordered first and all input moves are preserved")
    void pvMovePlacedFirst() {
        // TODO(Ahmed):
        //  1. Pass legalMoves + a specific pvMove.
        //  2. Assert ordered.get(0).equals(pvMove) and ordered.size() == legalMoves.size().
    }

    @Test
    @Disabled("TODO(Ahmed): Enable after implementing MoveOrderer.filterRelevantWalls")
    @DisplayName("filterRelevantWalls keeps all pawn moves and prunes distant corner walls")
    void relevantWallFiltering() {
        // TODO(Ahmed): Assert all PAWN_MOVE items remain and total move count shrinks on open 9x9 board.
    }
}
