package com.quoridor.rules;

import com.quoridor.model.Board;
import com.quoridor.model.GameState;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * Breadth-First Search (BFS) shortest-path and reachability solver enforcing
 * the Quoridor path rule and powering both {@link MoveValidator} and AI heuristics.
 * @author Kirllos
 */
public class PathFinder {

    private static final int[] D_ROW = {-1, 1, 0, 0};
    private static final int[] D_COL = {0, 0, -1, 1};

    /** Returns shortest orthogonal distance (walls only) to goal, or {@code -1} if unreachable. */
    public int shortestPathLength(GameState state, PlayerId playerId) {
        Board board = state.getBoard();
        int size = board.getSize();
        Position start = state.getPlayer(playerId).getPosition();
        if (playerId.isGoal(start, size)) return 0;

        boolean[] visited = new boolean[size * size];
        int[] dist = new int[size * size];
        Queue<Integer> queue = new ArrayDeque<>();
        int startIdx = start.row() * size + start.col();
        visited[startIdx] = true;
        queue.add(startIdx);

        while (!queue.isEmpty()) {
            int curr = queue.poll(), r = curr / size, c = curr % size, nextDist = dist[curr] + 1;
            for (int d = 0; d < 4; d++) {
                if (!canStep(board, r, c, d)) continue;
                int nr = r + D_ROW[d], nc = c + D_COL[d], next = nr * size + nc;
                if (visited[next]) continue;
                if (playerId.isGoal(new Position(nr, nc), size)) return nextDist;
                visited[next] = true;
                dist[next] = nextDist;
                queue.add(next);
            }
        }
        return -1;
    }

    /** Returns one shortest path (excluding current square), or empty if on goal or unreachable. */
    public List<Position> shortestPath(GameState state, PlayerId playerId) {
        Board board = state.getBoard();
        int size = board.getSize();
        Position start = state.getPlayer(playerId).getPosition();
        if (playerId.isGoal(start, size)) return Collections.emptyList();

        boolean[] visited = new boolean[size * size];
        int[] parent = new int[size * size];
        Queue<Integer> queue = new ArrayDeque<>();
        int startIdx = start.row() * size + start.col(), goalIdx = -1;
        visited[startIdx] = true;
        parent[startIdx] = -1;
        queue.add(startIdx);

        while (!queue.isEmpty() && goalIdx == -1) {
            int curr = queue.poll(), r = curr / size, c = curr % size;
            for (int d = 0; d < 4; d++) {
                if (!canStep(board, r, c, d)) continue;
                int nr = r + D_ROW[d], nc = c + D_COL[d], next = nr * size + nc;
                if (visited[next]) continue;
                visited[next] = true;
                parent[next] = curr;
                if (playerId.isGoal(new Position(nr, nc), size)) { goalIdx = next; break; }
                queue.add(next);
            }
        }
        if (goalIdx == -1) return Collections.emptyList();

        List<Position> path = new ArrayList<>();
        for (int curr = goalIdx; curr != startIdx && curr != -1; curr = parent[curr]) {
            path.add(new Position(curr / size, curr % size));
        }
        Collections.reverse(path);
        return path;
    }

    public boolean hasPathToGoal(GameState state, PlayerId playerId) {
        return shortestPathLength(state, playerId) >= 0;
    }

    public boolean allPlayersHavePath(GameState state) {
        for (Player p : state.getAllPlayers()) if (!hasPathToGoal(state, p.getId())) return false;
        return true;
    }

    static boolean canStep(Board board, int r, int c, int dir) {
        return switch (dir) {
            case 0 -> board.canMoveUp(r, c);
            case 1 -> board.canMoveDown(r, c);
            case 2 -> board.canMoveLeft(r, c);
            default -> board.canMoveRight(r, c);
        };
    }
}
