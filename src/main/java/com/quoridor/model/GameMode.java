package com.quoridor.model;

/**
 * Supported match modes.
 * @author Kirllos
 */
public enum GameMode {
    HUMAN_VS_HUMAN("Human vs Human"),
    HUMAN_VS_AI("Human vs Computer"),
    AI_VS_AI("Computer vs Computer"),
    FOUR_PLAYER("4-Player Mode (Bonus)");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
