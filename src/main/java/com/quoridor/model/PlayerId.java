package com.quoridor.model;

/**
 * Player identifiers and canonical starts/goals in 2P (P1-P2) and bonus 4P (P1-P4) modes.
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

    public int index() { return index; }
    public String getDisplayName() { return displayName; }

    public static PlayerId forIndex(int index) {
        for (PlayerId id : values()) if (id.index == index) return id;
        throw new IllegalArgumentException("Invalid player index: " + index);
    }

    public Position startingPosition(int boardSize) {
        int mid = boardSize / 2;
        return switch (this) {
            case P1 -> new Position(boardSize - 1, mid);
            case P2 -> new Position(0, mid);
            case P3 -> new Position(mid, 0);
            case P4 -> new Position(mid, boardSize - 1);
        };
    }

    public boolean isGoal(Position pos, int boardSize) {
        return switch (this) {
            case P1 -> pos.row() == 0;
            case P2 -> pos.row() == boardSize - 1;
            case P3 -> pos.col() == boardSize - 1;
            case P4 -> pos.col() == 0;
        };
    }
}
