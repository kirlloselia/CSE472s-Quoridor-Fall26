package com.quoridor.ui;

import com.quoridor.model.Orientation;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;

import java.util.Optional;

/**
 * Pure geometric mapper between {@link BoardCanvas} pixels and board squares / wall slots.
 * Kept free of JavaFX Node dependencies for headless unit testing.
 * @author Andro
 */
public class BoardCoordinateMapper {

    private static final double PADDING = 24.0;
    private static final double GAP_RATIO = 0.22;

    private final double canvasSize;
    private final int boardSize;

    public BoardCoordinateMapper(double canvasSize, int boardSize) {
        this.canvasSize = canvasSize;
        this.boardSize = boardSize;
    }

    public double getPadding() { return PADDING; }
    public double getCellSize() { return (canvasSize - 2.0 * PADDING) / (boardSize + (boardSize - 1) * GAP_RATIO); }
    public double getGapSize() { return getCellSize() * GAP_RATIO; }
    public double cellX(int col) { return PADDING + col * (getCellSize() + getGapSize()); }
    public double cellY(int row) { return PADDING + row * (getCellSize() + getGapSize()); }
    public double cellCenterX(Position pos) { return cellX(pos.col()) + getCellSize() / 2.0; }
    public double cellCenterY(Position pos) { return cellY(pos.row()) + getCellSize() / 2.0; }

    /** Converts pixel coordinates into a board square, ignoring clicks in wall gaps. */
    public Optional<Position> pixelToCell(double pixelX, double pixelY) {
        double relX = pixelX - PADDING, relY = pixelY - PADDING;
        if (relX < 0 || relY < 0) return Optional.empty();
        double cell = getCellSize(), step = cell + getGapSize();
        int col = (int) (relX / step), row = (int) (relY / step);
        if (col < 0 || col >= boardSize || row < 0 || row >= boardSize) return Optional.empty();
        return (relX - col * step > cell || relY - row * step > cell)
                ? Optional.empty() : Optional.of(new Position(row, col));
    }

    /** Converts pixel coordinates and orientation into the nearest valid wall anchor. */
    public Optional<Wall> pixelToWall(double pixelX, double pixelY, Orientation orientation) {
        if (pixelX < PADDING / 2.0 || pixelX > canvasSize - PADDING / 2.0
                || pixelY < PADDING / 2.0 || pixelY > canvasSize - PADDING / 2.0) {
            return Optional.empty();
        }
        double cell = getCellSize(), gap = getGapSize(), step = cell + gap;
        int maxWallIdx = boardSize - 2;
        if (orientation == Orientation.HORIZONTAL) {
            int row = nearestGapIndex(pixelY, cell, gap, step, maxWallIdx);
            return row < 0 ? Optional.empty()
                    : Optional.of(new Wall(row, clamp((int) Math.floor((pixelX - PADDING) / step), maxWallIdx), Orientation.HORIZONTAL));
        }
        int col = nearestGapIndex(pixelX, cell, gap, step, maxWallIdx);
        return col < 0 ? Optional.empty()
                : Optional.of(new Wall(clamp((int) Math.floor((pixelY - PADDING) / step), maxWallIdx), col, Orientation.VERTICAL));
    }

    private int nearestGapIndex(double coord, double cell, double gap, double step, int maxWallIdx) {
        int bestIdx = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i <= maxWallIdx; i++) {
            double d = Math.abs(coord - (PADDING + i * step + cell + gap / 2.0));
            if (d < bestDist) { bestDist = d; bestIdx = i; }
        }
        return bestDist <= step * 0.65 ? bestIdx : -1;
    }

    private static int clamp(int value, int max) { return Math.max(0, Math.min(max, value)); }
}
