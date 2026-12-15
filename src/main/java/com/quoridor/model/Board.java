package com.quoridor.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Represents the Quoridor grid and all placed walls, backed by O(1) edge-blocking matrices
 * for fast BFS and AI tree search.
 * @author Kirllos
 */
public class Board {

    private final int size;
    private final Set<Wall> placedWalls;
    private final boolean[][] horizontalWalls;
    private final boolean[][] verticalWalls;

    public Board(int size) {
        if (size < 5 || size % 2 == 0) {
            throw new IllegalArgumentException("Board size must be an odd integer >= 5, got: " + size);
        }
        this.size = size;
        this.placedWalls = new LinkedHashSet<>();
        this.horizontalWalls = new boolean[size - 1][size - 1];
        this.verticalWalls = new boolean[size - 1][size - 1];
    }

    private Board(Board source) {
        this.size = source.size;
        this.placedWalls = new LinkedHashSet<>(source.placedWalls);
        this.horizontalWalls = new boolean[size - 1][size - 1];
        this.verticalWalls = new boolean[size - 1][size - 1];
        for (int r = 0; r < size - 1; r++) {
            System.arraycopy(source.horizontalWalls[r], 0, this.horizontalWalls[r], 0, size - 1);
            System.arraycopy(source.verticalWalls[r], 0, this.verticalWalls[r], 0, size - 1);
        }
    }

    public int getSize() {
        return size;
    }

    /**
     * Returns {@code true} if {@code pos} is within {@code [0, size - 1]} for both row and col.
     */
    public boolean isWithinBounds(Position pos) {
        return pos != null
                && pos.row() >= 0 && pos.row() < size
                && pos.col() >= 0 && pos.col() < size;
    }

    /**
     * Returns {@code true} if {@code wall} anchor is within {@code [0, size - 2]} for row and col.
     */
    public boolean isValidWallCoordinate(Wall wall) {
        return wall != null
                && wall.row() >= 0 && wall.row() < size - 1
                && wall.col() >= 0 && wall.col() < size - 1;
    }

    /**
     * Returns {@code true} if any existing wall conflicts with {@code wall} (overlap or cross).
     */
    public boolean hasWallConflict(Wall wall) {
        if (!isValidWallCoordinate(wall)) {
            return true;
        }
        int r = wall.row();
        int c = wall.col();
        // Same anchor slot (duplicate or crossing '+')
        if (horizontalWalls[r][c] || verticalWalls[r][c]) {
            return true;
        }
        // Each wall occupies 2 adjacent edges, so checking both possible anchors
        // (left/right for horizontal, above/below for vertical) gives O(1) conflict lookup.
        if (wall.orientation() == Orientation.HORIZONTAL) {
            if (c - 1 >= 0 && horizontalWalls[r][c - 1]) {
                return true;
            }
            return c + 1 < size - 1 && horizontalWalls[r][c + 1];
        } else {
            if (r - 1 >= 0 && verticalWalls[r - 1][c]) {
                return true;
            }
            return r + 1 < size - 1 && verticalWalls[r + 1][c];
        }
    }

    /**
     * Places {@code wall} on the board.
     */
    public void placeWall(Wall wall) {
        if (!isValidWallCoordinate(wall)) {
            throw new IllegalArgumentException("Wall out of bounds: " + wall);
        }
        if (hasWallConflict(wall)) {
            throw new IllegalArgumentException("Wall conflicts with existing wall: " + wall);
        }
        placedWalls.add(wall);
        // Each wall occupies 2 adjacent edges, so checking both possible anchors
        // (left/right for horizontal, above/below for vertical) gives O(1) conflict lookup.
        if (wall.orientation() == Orientation.HORIZONTAL) {
            horizontalWalls[wall.row()][wall.col()] = true;
        } else {
            verticalWalls[wall.row()][wall.col()] = true;
        }
    }

    /**
     * Removes {@code wall} from the board (useful for fast search make/unmake or tentative path-rule check).
     */
    public void removeWall(Wall wall) {
        if (wall == null || !placedWalls.remove(wall)) {
            return;
        }
        // Each wall occupies 2 adjacent edges, so checking both possible anchors
        // (left/right for horizontal, above/below for vertical) gives O(1) conflict lookup.
        if (wall.orientation() == Orientation.HORIZONTAL) {
            horizontalWalls[wall.row()][wall.col()] = false;
        } else {
            verticalWalls[wall.row()][wall.col()] = false;
        }
    }

    /**
     * Checks whether a wall directly blocks movement between two orthogonally adjacent squares {@code from} and {@code to}.
     */
    public boolean isBlockedBetween(Position from, Position to) {
        if (!isWithinBounds(from) || !isWithinBounds(to) || from.manhattanDistance(to) != 1) {
            return true;
        }
        int dr = to.row() - from.row();
        int dc = to.col() - from.col();
        if (dr != 0) {
            // Moving vertically: blocked by a horizontal wall anchored at this col or one col left
            int minRow = Math.min(from.row(), to.row());
            int col = from.col();
            return (col < size - 1 && horizontalWalls[minRow][col])
                    || (col - 1 >= 0 && horizontalWalls[minRow][col - 1]);
        } else {
            // Moving horizontally: blocked by a vertical wall anchored at this row or one row up
            int row = from.row();
            int minCol = Math.min(from.col(), to.col());
            return (row < size - 1 && verticalWalls[row][minCol])
                    || (row - 1 >= 0 && verticalWalls[row - 1][minCol]);
        }
    }

    /**
     * Returns an unmodifiable view of all placed walls.
     */
    public Set<Wall> getPlacedWalls() {
        return Collections.unmodifiableSet(placedWalls);
    }

    /**
     * Returns an independent deep copy of this board.
     */
    public Board copy() {
        return new Board(this);
    }
}
