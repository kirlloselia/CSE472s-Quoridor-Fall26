package com.quoridor.model;

/**
 * Immutable representation of a 2-square wall anchored at {@code (row, col)}
 * with {@code 0 <= row < boardSize - 1} and {@code 0 <= col < boardSize - 1}.
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
public record Wall(int row, int col, Orientation orientation) {

    /**
     * Checks whether placing this wall overlaps, duplicates, or crosses {@code other}.
     *
     * @param other an existing placed wall
     * @return {@code true} if the two walls conflict and cannot both exist on the board
     */
    public boolean conflictsWith(Wall other) {
        // TODO(Kirllos): Implement wall conflict detection per docs/ARCHITECTURE.md Section 2.4:
        //  1. Return true if this.row == other.row && this.col == other.col (same slot or crossing '+'!).
        //  2. If both orientations are HORIZONTAL: return true if same row and |this.col - other.col| == 1.
        //  3. If both orientations are VERTICAL: return true if same col and |this.row - other.row| == 1.
        //  4. Otherwise return false.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Wall.conflictsWith");
    }
}
