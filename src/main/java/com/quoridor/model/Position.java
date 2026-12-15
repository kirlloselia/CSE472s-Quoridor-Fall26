package com.quoridor.model;

/**
 * Immutable 0-indexed board coordinate {@code (row, col)}.
 * Row 0 is top (North), col 0 is left (West).
 * @author Kirllos
 */
public record Position(int row, int col) {

    /**
     * Returns a new {@link Position} offset by {@code (dRow, dCol)}.
     */
    public Position offset(int dRow, int dCol) {
        return new Position(this.row + dRow, this.col + dCol);
    }

    /**
     * Returns the Manhattan distance between this square and {@code other}.
     */
    public int manhattanDistance(Position other) {
        return Math.abs(this.row - other.row) + Math.abs(this.col - other.col);
    }
}
