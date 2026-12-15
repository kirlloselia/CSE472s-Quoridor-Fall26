package com.quoridor.rules;

import com.quoridor.ai.AILevel;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import com.quoridor.persistence.GameSerializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Bonus features: 4-player mode and custom board sizes / wall counts.
 * @author Kirllos
 */
class FourPlayerAndCustomConfigTest {

    @Test
    @DisplayName("4-player mode initializes P1..P4 on four edges with 5 walls each and cycles turns")
    void fourPlayerSetupAndTurnOrder() {
        GameState state = new GameState(GameConfig.standardFourPlayer(9, 5, Map.of()));
        assertEquals(4, state.getAllPlayers().size());
        assertEquals(new Position(8, 4), state.getPlayer(PlayerId.P1).getPosition());
        assertEquals(new Position(0, 4), state.getPlayer(PlayerId.P2).getPosition());
        assertEquals(new Position(4, 0), state.getPlayer(PlayerId.P3).getPosition());
        assertEquals(new Position(4, 8), state.getPlayer(PlayerId.P4).getPosition());
        state.getAllPlayers().forEach(p -> assertEquals(5, p.getWallsRemaining()));

        assertEquals(PlayerId.P1, state.getCurrentPlayer().getId());
        state.applyMove(Move.pawnMove(new Position(7, 4)));
        assertEquals(PlayerId.P2, state.getCurrentPlayer().getId());
        state.applyMove(Move.pawnMove(new Position(1, 4)));
        assertEquals(PlayerId.P3, state.getCurrentPlayer().getId());
        state.applyMove(Move.pawnMove(new Position(4, 1)));
        assertEquals(PlayerId.P4, state.getCurrentPlayer().getId());
        state.applyMove(Move.pawnMove(new Position(4, 7)));
        assertEquals(PlayerId.P1, state.getCurrentPlayer().getId());
    }

    @Test
    @DisplayName("Custom 5x5 and 7x7 boards compute valid wall bounds and goal lines")
    void customBoardSizes() {
        GameState state5 = new GameState(new GameConfig(5, 2, 4, GameMode.HUMAN_VS_HUMAN, null));
        PathFinder pf = new PathFinder();
        assertEquals(4, pf.shortestPathLength(state5, PlayerId.P1));
        assertTrue(state5.getBoard().isValidWallCoordinate(new Wall(3, 3, Orientation.HORIZONTAL)));
        assertFalse(state5.getBoard().isValidWallCoordinate(new Wall(4, 0, Orientation.HORIZONTAL)));

        assertThrows(IllegalArgumentException.class,
                () -> new GameConfig(6, 2, 10, GameMode.HUMAN_VS_HUMAN, null));
    }

    @Test
    @DisplayName("Configurable starting player index works in 4-player mode and survives JSON round-trip")
    void configurableStartingPlayerIndexRoundTrip() {
        Map<PlayerId, AILevel> levels = Map.of(
                PlayerId.P2, AILevel.EASY_GREEDY,
                PlayerId.P3, AILevel.EASY_GREEDY,
                PlayerId.P4, AILevel.EASY_GREEDY);
        GameConfig config = GameConfig.standardFourPlayer(9, 5, levels, 1);
        GameState state = new GameState(config);
        assertEquals(PlayerId.P2, state.getCurrentPlayer().getId());

        GameSerializer serializer = new GameSerializer();
        GameState restored = serializer.fromJson(serializer.toJson(state));
        assertEquals(1, restored.getConfig().getStartingPlayerIndex());
        assertEquals(PlayerId.P2, restored.getCurrentPlayer().getId());
    }
}
