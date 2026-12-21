package com.quoridor.model;

import java.util.Objects;

/**
 * Immutable turn action: either a pawn move or a wall placement.
 * @author Kirllos
 */
public record Move(Type type, Position targetPosition, Wall wall) {

    public enum Type { PAWN_MOVE, WALL_PLACE }

    public Move { Objects.requireNonNull(type, "type must not be null"); }

    public static Move pawnMove(Position targetPosition) {
        return new Move(Type.PAWN_MOVE, Objects.requireNonNull(targetPosition, "targetPosition must not be null"), null);
    }

    public static Move wallPlacement(Wall wall) {
        return new Move(Type.WALL_PLACE, null, Objects.requireNonNull(wall, "wall must not be null"));
    }

    public Type getType() { return type; }
    public boolean isPawnMove() { return type == Type.PAWN_MOVE; }
    public boolean isWallPlacement() { return type == Type.WALL_PLACE; }
    public Position getTargetPosition() { return targetPosition; }
    public Wall getWall() { return wall; }

    @Override
    public String toString() {
        return isPawnMove()
                ? "MovePawn(" + targetPosition.row() + "," + targetPosition.col() + ")"
                : "PlaceWall(" + wall.row() + "," + wall.col() + "," + wall.orientation() + ")";
    }
}
