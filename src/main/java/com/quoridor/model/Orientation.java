package com.quoridor.model;

/**
 * Wall orientation on the Quoridor board.
 * <ul>
 *   <li>{@link #HORIZONTAL}: Lies between row {@code r} and {@code r + 1}, spanning cols {@code c} and {@code c + 1}.</li>
 *   <li>{@link #VERTICAL}: Lies between col {@code c} and {@code c + 1}, spanning rows {@code r} and {@code r + 1}.</li>
 * </ul>
 * @author Kirllos
 */
public enum Orientation {
    HORIZONTAL,
    VERTICAL;

    /**
     * Returns the perpendicular orientation.
     */
    public Orientation opposite() {
        return this == HORIZONTAL ? VERTICAL : HORIZONTAL;
    }
}
