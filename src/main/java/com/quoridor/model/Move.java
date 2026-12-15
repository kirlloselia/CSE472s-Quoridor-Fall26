package com.quoridor.model;

import java.util.Objects;

/**
 * Immutable representation of a single turn action: either a pawn move or a wall placement.
 * @author Kirllos
 */
public final class Move {

    public enum Type {
        PAWN_MOVE,
        WALL_PLACE
    }

    private final Type type;
    private final Position targetPosition;
    private final Wall wall;

    private Move(Type type, Position targetPosition, Wall wall) {
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.targetPosition = targetPosition;
        this.wall = wall;
    }

    /**
     * Creates a pawn movement action to {@code targetPosition}.
     */
    public static Move pawnMove(Position targetPosition) {
        Objects.requireNonNull(targetPosition, "targetPosition must not be null");
        return new Move(Type.PAWN_MOVE, targetPosition, null);
    }

    /**
     * Creates a wall placement action for {@code wall}.
     */
    public static Move wallPlacement(Wall wall) {
        Objects.requireNonNull(wall, "wall must not be null");
        return new Move(Type.WALL_PLACE, null, wall);
    }

    public Type getType() {
        return type;
    }

    public boolean isPawnMove() {
        return type == Type.PAWN_MOVE;
    }

    public boolean isWallPlacement() {
        return type == Type.WALL_PLACE;
    }

    public Position getTargetPosition() {
        return targetPosition;
    }

    public Wall getWall() {
        return wall;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Move other)) return false;
        return type == other.type
                && Objects.equals(targetPosition, other.targetPosition)
                && Objects.equals(wall, other.wall);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, targetPosition, wall);
    }

    @Override
    public String toString() {
        return isPawnMove()
                ? "MovePawn(" + targetPosition.row() + "," + targetPosition.col() + ")"
                : "PlaceWall(" + wall.row() + "," + wall.col() + "," + wall.orientation() + ")";
    }
}
