package com.quoridor.rules;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link PathFinder} (BFS / A* reachability and shortest path).
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
class PathFinderTest {

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing PathFinder and GameState")
    @DisplayName("Open 9x9 board has shortest path length 8 for P1 and P2")
    void openBoardShortestPath() {
        // TODO(Kirllos):
        //  1. Initialize standard 9x9 GameState.
        //  2. Assert pathFinder.shortestPathLength(state, PlayerId.P1) == 8.
        //  3. Assert pathFinder.shortestPathLength(state, PlayerId.P2) == 8.
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing PathFinder")
    @DisplayName("Detours around horizontal wall increase shortest path length accurately")
    void detourAroundWall() {
        // TODO(Kirllos):
        //  1. Place a horizontal wall directly in front of P1 (e.g., row 7, col 4).
        //  2. Assert shortestPathLength(state, P1) > 8 and shortestPath(state, P1) never crosses the wall.
    }

    @Test
    @Disabled("TODO(Kirllos): Enable after implementing PathFinder")
    @DisplayName("Completely enclosed player returns unreachable and allPlayersHavePath returns false")
    void enclosedPlayerDetected() {
        // TODO(Kirllos):
        //  1. Place walls across the entire width of the board (e.g., blocking all columns between row 0 and 1, or boxing P2).
        //  2. Assert pathFinder.hasPathToGoal(state, P2) is false and allPlayersHavePath(state) is false.
    }
}
