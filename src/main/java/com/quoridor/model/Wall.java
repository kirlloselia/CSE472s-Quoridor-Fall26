package com.quoridor.model;

import java.util.Objects;

/**
 * Immutable representation of a 2-square wall anchored at {@code (row, col)}
 * with {@code 0 <= row < boardSize - 1} and {@code 0 <= col < boardSize - 1}.
 * @author Kirllos
 */
public record Wall(int row, int col, Orientation orientation) {

    public Wall {
        Objects.requireNonNull(orientation, "orientation must not be null");
    }

    /**
     * Checks whether placing this wall overlaps, duplicates, or crosses {@code other}.
     *
     * @param other an existing placed wall
     * @return {@code true} if the two walls conflict and cannot both exist on the board
     */
    public boolean conflictsWith(Wall other) {
        if (other == null) {
            return false;
        }
        // Same anchor slot: either exact duplicate or perpendicular '+' crossing
        if (this.row == other.row && this.col == other.col) {
            return true;
        }
        if (this.orientation != other.orientation) {
            return false;
        }
        if (this.orientation == Orientation.HORIZONTAL) {
            return this.row == other.row && Math.abs(this.col - other.col) == 1;
        }
        return this.col == other.col && Math.abs(this.row - other.row) == 1;
    }
}
