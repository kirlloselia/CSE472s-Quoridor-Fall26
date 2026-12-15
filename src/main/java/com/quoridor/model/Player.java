package com.quoridor.model;

import com.quoridor.ai.AILevel;

import java.util.Objects;

/**
 * Represents a player's state in the game (position, walls remaining, and human/AI control).
 * @author Kirllos
 */
public class Player {

    private final PlayerId id;
    private Position position;
    private int wallsRemaining;
    private final boolean human;
    private final AILevel aiLevel;

    public Player(PlayerId id, Position position, int wallsRemaining, boolean human, AILevel aiLevel) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.position = Objects.requireNonNull(position, "position must not be null");
        if (wallsRemaining < 0) {
            throw new IllegalArgumentException("wallsRemaining must be >= 0, got: " + wallsRemaining);
        }
        this.wallsRemaining = wallsRemaining;
        this.human = human;
        this.aiLevel = aiLevel;
    }

    public PlayerId getId() {
        return id;
    }

    public Position getPosition() {
        return position;
    }

    public int getWallsRemaining() {
        return wallsRemaining;
    }

    public boolean isHuman() {
        return human;
    }

    public AILevel getAiLevel() {
        return aiLevel;
    }

    /**
     * Updates this player's pawn position.
     */
    public void moveTo(Position newPosition) {
        this.position = Objects.requireNonNull(newPosition, "newPosition must not be null");
    }

    /**
     * Decrements {@link #wallsRemaining} by 1 after placing a wall.
     */
    public void decrementWalls() {
        if (wallsRemaining <= 0) {
            throw new IllegalStateException("Player " + id + " has no walls remaining");
        }
        wallsRemaining--;
    }

    /**
     * Restores 1 wall during in-place search unmake after removing a tentative wall.
     */
    public void incrementWalls() {
        wallsRemaining++;
    }

    /**
     * Creates an independent deep copy of this player for AI search snapshots and Undo/Redo.
     */
    public Player copy() {
        return new Player(id, position, wallsRemaining, human, aiLevel);
    }
}
