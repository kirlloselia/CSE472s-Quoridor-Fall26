package com.quoridor.rules;

import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Orientation;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PathFinder} (BFS reachability and shortest path).
 * @author Kirllos
 */
class PathFinderTest {

    private final PathFinder pathFinder = new PathFinder();

    @Test
    @DisplayName("Open 9x9 board has shortest path length 8 for P1 and P2")
    void openBoardShortestPath() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        assertEquals(8, pathFinder.shortestPathLength(state, PlayerId.P1));
        assertEquals(8, pathFinder.shortestPathLength(state, PlayerId.P2));

        List<Position> path = pathFinder.shortestPath(state, PlayerId.P1);
        assertEquals(8, path.size());
        assertTrue(PlayerId.P1.isGoal(path.get(path.size() - 1), 9));
    }

    @Test
    @DisplayName("Detours around horizontal wall increase shortest path length accurately")
    void detourAroundWall() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        state.getBoard().placeWall(new Wall(7, 4, Orientation.HORIZONTAL));

        int len = pathFinder.shortestPathLength(state, PlayerId.P1);
        assertEquals(9, len);
        List<Position> path = pathFinder.shortestPath(state, PlayerId.P1);
        assertEquals(9, path.size());
        Position prev = state.getPlayer(PlayerId.P1).getPosition();
        for (Position step : path) {
            assertFalse(state.getBoard().isBlockedBetween(prev, step));
            prev = step;
        }
    }

    @Test
    @DisplayName("Completely enclosed player returns unreachable and allPlayersHavePath returns false")
    void enclosedPlayerDetected() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        // Seal P2 at (0,4) inside a 1-row box using walls along row 0..1 and col 3..5
        state.getBoard().placeWall(new Wall(0, 3, Orientation.VERTICAL));
        state.getBoard().placeWall(new Wall(0, 4, Orientation.VERTICAL));
        state.getBoard().placeWall(new Wall(1, 3, Orientation.HORIZONTAL));

        assertFalse(pathFinder.hasPathToGoal(state, PlayerId.P2));
        assertEquals(-1, pathFinder.shortestPathLength(state, PlayerId.P2));
        assertTrue(pathFinder.hasPathToGoal(state, PlayerId.P1));
        assertFalse(pathFinder.allPlayersHavePath(state));
    }
}
