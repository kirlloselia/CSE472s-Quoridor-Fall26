package com.quoridor.rules;

import com.quoridor.model.GameState;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;

import java.util.List;

/**
 * Shortest-path and reachability solver (BFS / A*) enforcing the Quoridor path rule
 * and powering both {@link MoveValidator} and AI heuristics.
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
public class PathFinder {

    /**
     * Computes the minimum number of orthogonal steps required for {@code playerId}
     * to reach any square on their goal line, ignoring opponent pawn blocking
     * (standard Quoridor path-rule definition: walls only).
     *
     * @param state    current game state
     * @param playerId player whose path length is requested
     * @return shortest distance in steps, or {@code -1} (or {@link Integer#MAX_VALUE}) if unreachable
     */
    public int shortestPathLength(GameState state, PlayerId playerId) {
        // TODO(Kirllos): Implement BFS (or A* with Manhattan/row-col goal heuristic) from player's position
        //  until PlayerId.isGoal(pos, boardSize) is satisfied.
        //  Remember: the Quoridor path rule checks reachability considering placed walls only.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement PathFinder.shortestPathLength");
    }

    /**
     * Reconstructs one shortest path from the player's current square to a goal square.
     * Used by {@code GreedyAI} and optionally for visualization.
     *
     * @return ordered list of positions starting after the current position and ending on the goal square,
     *         or an empty list if already on goal or unreachable
     */
    public List<Position> shortestPath(GameState state, PlayerId playerId) {
        // TODO(Kirllos): Run BFS/A* tracking parent pointers, then reconstruct path (excluding start, including goal).
        throw new UnsupportedOperationException("TODO(Kirllos): Implement PathFinder.shortestPath");
    }

    /**
     * Returns {@code true} if {@code playerId} currently has at least one valid path to their goal.
     */
    public boolean hasPathToGoal(GameState state, PlayerId playerId) {
        // TODO(Kirllos): Return shortestPathLength(state, playerId) >= 0.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement PathFinder.hasPathToGoal");
    }

    /**
     * Enforces the Quoridor path rule for all active players (2P or 4P).
     *
     * @return {@code true} iff every player in {@code state.getAllPlayers()} can still reach their goal
     */
    public boolean allPlayersHavePath(GameState state) {
        // TODO(Kirllos): Check hasPathToGoal(state, player.getId()) for every player in state.getAllPlayers().
        throw new UnsupportedOperationException("TODO(Kirllos): Implement PathFinder.allPlayersHavePath");
    }
}
