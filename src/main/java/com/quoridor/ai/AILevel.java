package com.quoridor.ai;

/**
 * Supported AI difficulty levels (Easy, Medium, Hard, and Bonus MCTS).
 *
 * @author George
 */
public enum AILevel {
    EASY_RANDOM("Easy (Random)"),
    EASY_GREEDY("Easy (Greedy Shortest Path)"),
    MEDIUM("Medium (Minimax)"),
    HARD("Hard (Alpha-Beta + Iterative Deepening)"),
    BONUS_MCTS("Bonus (MCTS)");

    private final String displayName;

    AILevel(String displayName) {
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
