package com.quoridor.model;

/**
 * Identifies players in 2-player (P1, P2) and bonus 4-player (P1, P2, P3, P4) modes.
 * <p>
 * Canonical coordinate system:
 * <ul>
 *   <li>{@link #P1}: Starts bottom-center {@code (boardSize - 1, mid)}, goal {@code row == 0}.</li>
 *   <li>{@link #P2}: Starts top-center {@code (0, mid)}, goal {@code row == boardSize - 1}.</li>
 *   <li>{@link #P3}: Starts left-center {@code (mid, 0)}, goal {@code col == boardSize - 1}.</li>
 *   <li>{@link #P4}: Starts right-center {@code (mid, boardSize - 1)}, goal {@code col == 0}.</li>
 * </ul>
 * @author Kirllos
 */
public enum PlayerId {
    P1(0, "Player 1"),
    P2(1, "Player 2"),
    P3(2, "Player 3"),
    P4(3, "Player 4");

    private final int index;
    private final String displayName;

    PlayerId(int index, String displayName) {
        this.index = index;
        this.displayName = displayName;
    }

    public int index() {
        return index;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Maps a 0-based player index (0..3) to its {@link PlayerId}.
     */
    public static PlayerId forIndex(int index) {
        for (PlayerId id : values()) {
            if (id.index == index) {
                return id;
            }
        }
        throw new IllegalArgumentException("Invalid player index: " + index);
    }

    /**
     * Returns the canonical starting square for this player on an odd-sized board.
     */
    public Position startingPosition(int boardSize) {
        int mid = boardSize / 2;
        return switch (this) {
            case P1 -> new Position(boardSize - 1, mid);
            case P2 -> new Position(0, mid);
            case P3 -> new Position(mid, 0);
            case P4 -> new Position(mid, boardSize - 1);
        };
    }

    /**
     * Returns {@code true} if {@code pos} lies on this player's opposite goal baseline.
     */
    public boolean isGoal(Position pos, int boardSize) {
        return switch (this) {
            case P1 -> pos.row() == 0;
            case P2 -> pos.row() == boardSize - 1;
            case P3 -> pos.col() == boardSize - 1;
            case P4 -> pos.col() == 0;
        };
    }
}
