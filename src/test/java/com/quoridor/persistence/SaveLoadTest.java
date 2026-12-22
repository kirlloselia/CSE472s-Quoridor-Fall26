package com.quoridor.persistence;

import com.quoridor.ai.AILevel;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Bonus {@link GameSerializer} and {@link SaveLoadManager}.
 * @author George
 */
class SaveLoadTest {

    @Test
    @DisplayName("Save and Load round-trip preserves board size, walls, players, and turn state")
    void saveAndLoadRoundTrip(@TempDir Path tempDir) throws IOException {
        GameConfig config = new GameConfig(7, 2, 6, GameMode.HUMAN_VS_AI,
                java.util.Map.of(PlayerId.P2, AILevel.HARD));
        GameState state = new GameState(config);
        state.applyMove(Move.pawnMove(new Position(5, 3)));
        state.applyMove(Move.wallPlacement(new Wall(4, 2, Orientation.HORIZONTAL)));

        Path saveFile = tempDir.resolve("match.json");
        SaveLoadManager manager = new SaveLoadManager();
        manager.save(state, saveFile);

        GameState loaded = manager.load(saveFile);
        assertEquals(7, loaded.getBoard().getSize());
        assertEquals(2, loaded.getTurnCount());
        assertEquals(PlayerId.P1, loaded.getCurrentPlayer().getId());
        assertEquals(new Position(5, 3), loaded.getPlayer(PlayerId.P1).getPosition());
        assertEquals(5, loaded.getPlayer(PlayerId.P2).getWallsRemaining());
        assertTrue(loaded.getBoard().getPlacedWalls().contains(new Wall(4, 2, Orientation.HORIZONTAL)));
    }

    @Test
    @DisplayName("Loading malformed JSON throws IOException cleanly")
    void corruptFileThrowsIOException(@TempDir Path tempDir) throws IOException {
        Path badFile = tempDir.resolve("corrupt.json");
        Files.writeString(badFile, "{ invalid json");
        SaveLoadManager manager = new SaveLoadManager();
        assertThrows(IOException.class, () -> manager.load(badFile));
    }
}
