package com.quoridor.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Quoridor grid and placed walls, backed by O(1) edge-blocking matrices for fast BFS and search.
 * @author Kirllos
 */
public class Board {

    private final int size;
    private final Set<Wall> placedWalls;
    private final boolean[][] horizontalWalls, verticalWalls;

    public Board(int size) {
        if (size < 5 || size % 2 == 0) throw new IllegalArgumentException("Board size must be an odd integer >= 5, got: " + size);
        this.size = size;
        this.placedWalls = new LinkedHashSet<>();
        this.horizontalWalls = new boolean[size - 1][size - 1];
        this.verticalWalls = new boolean[size - 1][size - 1];
    }

    private Board(Board source) {
        this.size = source.size;
        this.placedWalls = new LinkedHashSet<>(source.placedWalls);
        this.horizontalWalls = new boolean[size - 1][size - 1];
        this.verticalWalls = new boolean[size - 1][size - 1];
        for (int r = 0; r < size - 1; r++) {
            System.arraycopy(source.horizontalWalls[r], 0, this.horizontalWalls[r], 0, size - 1);
            System.arraycopy(source.verticalWalls[r], 0, this.verticalWalls[r], 0, size - 1);
        }
    }

    public int getSize() { return size; }
    public Set<Wall> getPlacedWalls() { return Collections.unmodifiableSet(placedWalls); }
    public Board copy() { return new Board(this); }

    public boolean isWithinBounds(Position p) {
        return p != null && p.row() >= 0 && p.row() < size && p.col() >= 0 && p.col() < size;
    }

    public boolean isValidWallCoordinate(Wall w) {
        return w != null && w.row() >= 0 && w.row() < size - 1 && w.col() >= 0 && w.col() < size - 1;
    }

    public boolean hasWallConflict(Wall w) { return w == null || hasWallConflict(w.row(), w.col(), w.orientation()); }

    /** O(1) conflict check: duplicate/crossing at same anchor, or adjacent same-orientation overlap. */
    public boolean hasWallConflict(int r, int c, Orientation o) {
        if (o == null || r < 0 || r >= size - 1 || c < 0 || c >= size - 1) return true;
        if (horizontalWalls[r][c] || verticalWalls[r][c]) return true;
        return o == Orientation.HORIZONTAL
                ? (c > 0 && horizontalWalls[r][c - 1]) || (c + 1 < size - 1 && horizontalWalls[r][c + 1])
                : (r > 0 && verticalWalls[r - 1][c]) || (r + 1 < size - 1 && verticalWalls[r + 1][c]);
    }

    public void placeWall(Wall wall) {
        if (!isValidWallCoordinate(wall)) throw new IllegalArgumentException("Wall out of bounds: " + wall);
        if (hasWallConflict(wall)) throw new IllegalArgumentException("Wall conflicts with existing wall: " + wall);
        placedWalls.add(wall);
        (wall.orientation() == Orientation.HORIZONTAL ? horizontalWalls : verticalWalls)[wall.row()][wall.col()] = true;
    }

    public void removeWall(Wall wall) {
        if (wall == null || !placedWalls.remove(wall)) return;
        (wall.orientation() == Orientation.HORIZONTAL ? horizontalWalls : verticalWalls)[wall.row()][wall.col()] = false;
    }

    public boolean isBlockedBetween(Position from, Position to) {
        if (!isWithinBounds(from) || !isWithinBounds(to) || from.manhattanDistance(to) != 1) return true;
        int dr = to.row() - from.row(), dc = to.col() - from.col();
        if (dr == -1) return !canMoveUp(from.row(), from.col());
        if (dr == 1) return !canMoveDown(from.row(), from.col());
        return dc == -1 ? !canMoveLeft(from.row(), from.col()) : !canMoveRight(from.row(), from.col());
    }

    public boolean canMoveUp(int r, int c) {
        return r > 0 && !(c < size - 1 && horizontalWalls[r - 1][c]) && !(c > 0 && horizontalWalls[r - 1][c - 1]);
    }

    public boolean canMoveDown(int r, int c) {
        return r < size - 1 && !(c < size - 1 && horizontalWalls[r][c]) && !(c > 0 && horizontalWalls[r][c - 1]);
    }

    public boolean canMoveLeft(int r, int c) {
        return c > 0 && !(r < size - 1 && verticalWalls[r][c - 1]) && !(r > 0 && verticalWalls[r - 1][c - 1]);
    }

    public boolean canMoveRight(int r, int c) {
        return c < size - 1 && !(r < size - 1 && verticalWalls[r][c]) && !(r > 0 && verticalWalls[r - 1][c]);
    }
}
