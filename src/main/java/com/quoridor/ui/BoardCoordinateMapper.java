package com.quoridor.ui;

import com.quoridor.model.Orientation;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;

import java.util.Optional;

/**
 * Pure geometric coordinate mapper between pixel coordinates on {@link BoardCanvas}
 * and Quoridor squares / wall slots.
 * Kept free of JavaFX Node dependencies so it can be unit-tested headlessly.
 * <p>
 * Assigned to: <b>Andro</b>
 */
public class BoardCoordinateMapper {

    private final double canvasSize;
    private final int boardSize;
    private final double padding;
    private final double gapRatio;

    public BoardCoordinateMapper(double canvasSize, int boardSize) {
        this(canvasSize, boardSize, 24.0, 0.22);
    }

    public BoardCoordinateMapper(double canvasSize, int boardSize, double padding, double gapRatio) {
        this.canvasSize = canvasSize;
        this.boardSize = boardSize;
        this.padding = padding;
        this.gapRatio = gapRatio;
    }

    public double getCellSize() {
        double usable = canvasSize - 2.0 * padding;
        return usable / (boardSize + (boardSize - 1) * gapRatio);
    }

    public double getGapSize() {
        return getCellSize() * gapRatio;
    }

    /**
     * Returns the top-left X pixel coordinate for column {@code col}.
     */
    public double cellX(int col) {
        // TODO(Andro): Return padding + col * (getCellSize() + getGapSize()).
        throw new UnsupportedOperationException("TODO(Andro): Implement BoardCoordinateMapper.cellX");
    }

    /**
     * Returns the top-left Y pixel coordinate for row {@code row}.
     */
    public double cellY(int row) {
        // TODO(Andro): Return padding + row * (getCellSize() + getGapSize()).
        throw new UnsupportedOperationException("TODO(Andro): Implement BoardCoordinateMapper.cellY");
    }

    /**
     * Returns the center X pixel coordinate of {@code pos}.
     */
    public double cellCenterX(Position pos) {
        return cellX(pos.col()) + getCellSize() / 2.0;
    }

    /**
     * Returns the center Y pixel coordinate of {@code pos}.
     */
    public double cellCenterY(Position pos) {
        return cellY(pos.row()) + getCellSize() / 2.0;
    }

    /**
     * Converts a mouse click {@code (pixelX, pixelY)} into a board square, if inside a square.
     */
    public Optional<Position> pixelToCell(double pixelX, double pixelY) {
        // TODO(Andro): Map (pixelX, pixelY) to (row, col), checking that the point lies inside
        //  the square itself (not inside the gap or outside padding), and return Optional.of(new Position(row, col)).
        throw new UnsupportedOperationException("TODO(Andro): Implement BoardCoordinateMapper.pixelToCell");
    }

    /**
     * Converts a mouse position {@code (pixelX, pixelY)} and active {@code orientation}
     * into the nearest valid wall anchor {@link Wall}, if near the board grid.
     */
    public Optional<Wall> pixelToWall(double pixelX, double pixelY, Orientation orientation) {
        // TODO(Andro): Find nearest gap intersection (0 <= row < boardSize - 1, 0 <= col < boardSize - 1)
        //  and return Optional.of(new Wall(row, col, orientation)) if within snapping tolerance.
        throw new UnsupportedOperationException("TODO(Andro): Implement BoardCoordinateMapper.pixelToWall");
    }
}
