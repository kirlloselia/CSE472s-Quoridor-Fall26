package com.quoridor.model;

import com.quoridor.ai.AILevel;

import java.util.Objects;

/**
 * Represents a player's state in the game (position, walls remaining, and human/AI control).
 * <p>
 * Assigned to: <b>Kirllos</b>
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
        // TODO(Kirllos): Validate non-null newPosition and update this.position.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Player.moveTo");
    }

    /**
     * Decrements {@link #wallsRemaining} by 1 after placing a wall.
     */
    public void decrementWalls() {
        // TODO(Kirllos): Throw IllegalStateException if wallsRemaining <= 0, otherwise decrement wallsRemaining.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Player.decrementWalls");
    }

    /**
     * Creates an independent deep copy of this player for AI search snapshots and Undo/Redo.
     */
    public Player copy() {
        // TODO(Kirllos): Return a new Player with identical fields.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement Player.copy");
    }
}
