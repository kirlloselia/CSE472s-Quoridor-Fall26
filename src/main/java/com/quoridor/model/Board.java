package com.quoridor.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Represents the Quoridor grid and all placed walls.
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
public class Board {

    private final int size;
    private final Set<Wall> placedWalls;

    public Board(int size) {
        if (size < 5 || size % 2 == 0) {
            throw new IllegalArgumentException("Board size must be an odd integer >= 5, got: " + size);
        }
        this.size = size;
        this.placedWalls = new LinkedHashSet<>();
    }

    public int getSize() {
        return size;
    }

    /**
     * Returns {@code true} if {@code pos} is within {@code [0, size - 1]} for both row and col.
     */
    public boolean isWithinBounds(Position pos) {
        // TODO(Kirllos): Check 0 <= pos.row() < size && 0 <= pos.col() < size.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Board.isWithinBounds");
    }

    /**
     * Returns {@code true} if {@code wall} anchor is within {@code [0, size - 2]} for row and col.
     */
    public boolean isValidWallCoordinate(Wall wall) {
        // TODO(Kirllos): Check 0 <= wall.row() < size - 1 && 0 <= wall.col() < size - 1.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Board.isValidWallCoordinate");
    }

    /**
     * Returns {@code true} if any existing wall conflicts with {@code wall} (overlap or cross).
     */
    public boolean hasWallConflict(Wall wall) {
        // TODO(Kirllos): Iterate over placedWalls and check wall.conflictsWith(existing).
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Board.hasWallConflict");
    }

    /**
     * Places {@code wall} on the board.
     */
    public void placeWall(Wall wall) {
        // TODO(Kirllos): Validate coordinates and no conflict, then add wall to placedWalls.
        //  (Optional optimization: also maintain fast boolean edge-blocking arrays for O(1) BFS checks.)
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Board.placeWall");
    }

    /**
     * Removes {@code wall} from the board (useful for fast search make/unmake or tentative path-rule check).
     */
    public void removeWall(Wall wall) {
        // TODO(Kirllos): Remove wall from placedWalls (and update any edge-blocking arrays).
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Board.removeWall");
    }

    /**
     * Checks whether a wall directly blocks movement between two orthogonally adjacent squares {@code from} and {@code to}.
     */
    public boolean isBlockedBetween(Position from, Position to) {
        // TODO(Kirllos): Verify from and to are orthogonally adjacent (manhattanDistance == 1).
        //  Determine whether moving vertically (dr = +-1) is blocked by a HORIZONTAL wall
        //  at (minRow, col) or (minRow, col - 1), and moving horizontally (dc = +-1) is blocked
        //  by a VERTICAL wall at (row, minCol) or (row - 1, minCol).
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Board.isBlockedBetween");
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
        // TODO(Kirllos): Create a new Board(this.size) and copy all placed walls.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Board.copy");
    }
}
