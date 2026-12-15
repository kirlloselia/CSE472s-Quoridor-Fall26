package com.quoridor.ai.advanced;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link ZobristHash} and {@link TranspositionTable}.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
class TranspositionTableTest {

    @Test
    @Disabled("TODO(Ahmed): Enable after implementing ZobristHash")
    @DisplayName("ZobristHash is deterministic and distinguishes different states and turns")
    void zobristDeterminismAndSensitivity() {
        // TODO(Ahmed):
        //  1. Compute hash twice on identical GameState -> assert equal.
        //  2. Move a pawn or place a wall -> assert hash changes.
    }

    @Test
    @Disabled("TODO(Ahmed): Enable after implementing TranspositionTable")
    @DisplayName("TranspositionTable store, probe, depth-replacement, and hitCount")
    void storeAndProbe() {
        // TODO(Ahmed):
        //  1. Store entry at depth 2, probe same key -> assert present and hitCount == 1.
        //  2. Store shallower depth 1 -> assert depth-preferred replacement keeps depth 2.
        //  3. Store deeper depth 4 -> assert entry updates to depth 4.
    }
}
