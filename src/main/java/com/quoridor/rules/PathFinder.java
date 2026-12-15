package com.quoridor.rules;

import com.quoridor.model.Board;
import com.quoridor.model.GameState;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Fast BFS shortest-path and reachability solver enforcing the Quoridor path rule
 * and powering both {@link MoveValidator} and AI heuristics.
 * @author Kirllos
 */
public class PathFinder {

    private static final int[] D_ROW = {-1, 1, 0, 0};
    private static final int[] D_COL = {0, 0, -1, 1};

    // Pre-built Position objects for standard board sizes (up to 11x11) so BFS and validator loops
    // do not allocate new Position instances on every visited square.
    private static final int CACHE_SIZE = 11;
    private static final Position[][] POS_CACHE = new Position[CACHE_SIZE][CACHE_SIZE];

    // Direction orders biased toward each player's goal line (still exact BFS shortest distance).
    private static final int[][] DIR_ORDER = {
            {0, 2, 3, 1}, // P1 (goal row 0): up first
            {1, 2, 3, 0}, // P2 (goal row size-1): down first
            {3, 0, 1, 2}, // P3 (goal col size-1): right first
            {2, 0, 1, 3}  // P4 (goal col 0): left first
    };

    private static final ThreadLocal<BfsScratch> SCRATCH = ThreadLocal.withInitial(BfsScratch::new);

    static {
        for (int r = 0; r < CACHE_SIZE; r++) {
            for (int c = 0; c < CACHE_SIZE; c++) {
                POS_CACHE[r][c] = new Position(r, c);
            }
        }
    }

    public static Position positionOf(int r, int c) {
        if (r >= 0 && r < CACHE_SIZE && c >= 0 && c < CACHE_SIZE) {
            return POS_CACHE[r][c];
        }
        return new Position(r, c);
    }

    /**
     * Computes the minimum number of orthogonal steps required for {@code playerId}
     * to reach any square on their goal line, ignoring opponent pawn blocking (walls only).
     *
     * @return shortest distance in steps, or {@code -1} if unreachable
     */
    public int shortestPathLength(GameState state, PlayerId playerId) {
        Board board = state.getBoard();
        int size = board.getSize();
        Position start = state.getPlayer(playerId).getPosition();
        if (isGoalCell(playerId, start.row(), start.col(), size)) {
            return 0;
        }

        BfsScratch s = SCRATCH.get();
        int totalCells = size * size;
        int stamp = s.nextStamp(totalCells);
        int[] visited = s.visitedStamp;
        int[] dist = s.dist;
        int[] queue = s.queue;
        int[] order = DIR_ORDER[playerId.index()];

        int head = 0;
        int tail = 0;
        int startIdx = start.row() * size + start.col();
        visited[startIdx] = stamp;
        dist[startIdx] = 0;
        queue[tail++] = startIdx;

        while (head < tail) {
            int currIdx = queue[head++];
            int r = currIdx / size;
            int c = currIdx % size;
            int nextDist = dist[currIdx] + 1;

            for (int k = 0; k < 4; k++) {
                int d = order[k];
                if (!canStepDir(board, r, c, d)) {
                    continue;
                }
                int nr = r + D_ROW[d];
                int nc = c + D_COL[d];
                int nextIdx = nr * size + nc;
                if (visited[nextIdx] == stamp) {
                    continue;
                }
                if (isGoalCell(playerId, nr, nc, size)) {
                    return nextDist;
                }
                visited[nextIdx] = stamp;
                dist[nextIdx] = nextDist;
                queue[tail++] = nextIdx;
            }
        }
        return -1;
    }

    /**
     * Reconstructs one shortest path from the player's current square to a goal square.
     *
     * @return ordered list of positions starting after the current position and ending on the goal square,
     *         or an empty list if already on goal or unreachable
     */
    public List<Position> shortestPath(GameState state, PlayerId playerId) {
        Board board = state.getBoard();
        int size = board.getSize();
        Position start = state.getPlayer(playerId).getPosition();
        if (isGoalCell(playerId, start.row(), start.col(), size)) {
            return Collections.emptyList();
        }

        BfsScratch s = SCRATCH.get();
        int totalCells = size * size;
        int stamp = s.nextStamp(totalCells);
        int[] visited = s.visitedStamp;
        int[] parent = s.parent;
        int[] queue = s.queue;
        int[] order = DIR_ORDER[playerId.index()];

        int head = 0;
        int tail = 0;
        int startIdx = start.row() * size + start.col();
        visited[startIdx] = stamp;
        parent[startIdx] = -1;
        queue[tail++] = startIdx;

        int goalIdx = -1;
        while (head < tail && goalIdx == -1) {
            int currIdx = queue[head++];
            int r = currIdx / size;
            int c = currIdx % size;

            for (int k = 0; k < 4; k++) {
                int d = order[k];
                if (!canStepDir(board, r, c, d)) {
                    continue;
                }
                int nr = r + D_ROW[d];
                int nc = c + D_COL[d];
                int nextIdx = nr * size + nc;
                if (visited[nextIdx] == stamp) {
                    continue;
                }
                visited[nextIdx] = stamp;
                parent[nextIdx] = currIdx;
                if (isGoalCell(playerId, nr, nc, size)) {
                    goalIdx = nextIdx;
                    break;
                }
                queue[tail++] = nextIdx;
            }
        }

        if (goalIdx == -1) {
            return Collections.emptyList();
        }

        List<Position> path = new ArrayList<>();
        int curr = goalIdx;
        while (curr != startIdx && curr != -1) {
            path.add(positionOf(curr / size, curr % size));
            curr = parent[curr];
        }
        Collections.reverse(path);
        return path;
    }

    private static boolean canStepDir(Board board, int r, int c, int dir) {
        return switch (dir) {
            case 0 -> board.canMoveUp(r, c);
            case 1 -> board.canMoveDown(r, c);
            case 2 -> board.canMoveLeft(r, c);
            default -> board.canMoveRight(r, c);
        };
    }

    private static boolean isGoalCell(PlayerId id, int row, int col, int size) {
        return switch (id) {
            case P1 -> row == 0;
            case P2 -> row == size - 1;
            case P3 -> col == size - 1;
            case P4 -> col == 0;
        };
    }

    private static final class BfsScratch {
        int[] visitedStamp = new int[121];
        int[] dist = new int[121];
        int[] parent = new int[121];
        int[] queue = new int[121];
        int stamp = 1;

        int nextStamp(int requiredSize) {
            if (requiredSize > visitedStamp.length) {
                visitedStamp = new int[requiredSize];
                dist = new int[requiredSize];
                parent = new int[requiredSize];
                queue = new int[requiredSize];
                stamp = 1;
            }
            if (stamp == Integer.MAX_VALUE) {
                Arrays.fill(visitedStamp, 0);
                stamp = 1;
            }
            return ++stamp;
        }
    }

    /**
     * Returns {@code true} if {@code playerId} currently has at least one valid path to their goal.
     */
    public boolean hasPathToGoal(GameState state, PlayerId playerId) {
        return shortestPathLength(state, playerId) >= 0;
    }

    /**
     * Enforces the Quoridor path rule for all active players (2P or 4P).
     */
    public boolean allPlayersHavePath(GameState state) {
        for (Player player : state.getAllPlayers()) {
            if (!hasPathToGoal(state, player.getId())) {
                return false;
            }
        }
        return true;
    }
}
