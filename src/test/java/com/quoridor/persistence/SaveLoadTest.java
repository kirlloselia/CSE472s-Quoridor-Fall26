package com.quoridor.persistence;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

/**
 * Unit tests for Bonus {@link GameSerializer} and {@link SaveLoadManager}.
 * <p>
 * Assigned to: <b>Mark</b>
 */
class SaveLoadTest {

    @Test
    @Disabled("TODO(Mark): Enable after implementing GameSerializer and SaveLoadManager")
    @DisplayName("Save and Load round-trip preserves board size, walls, players, and turn state")
    void saveAndLoadRoundTrip(@TempDir Path tempDir) {
        // TODO(Mark):
        //  1. Build a mid-game 2P or 4P GameState with placed walls and moved pawns.
        //  2. Save to tempDir.resolve("match.json") via SaveLoadManager.
        //  3. Load back and assert boardSize, placedWalls, player positions, wallsRemaining, turnCount match.
    }

    @Test
    @Disabled("TODO(Mark): Enable after implementing SaveLoadManager")
    @DisplayName("Loading malformed JSON throws IOException cleanly")
    void corruptFileThrowsIOException(@TempDir Path tempDir) {
        // TODO(Mark): Write "{ invalid json" to file and assertThrows(IOException.class, ...).
    }
}
