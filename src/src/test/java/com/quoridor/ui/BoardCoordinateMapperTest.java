package com.quoridor.ui;

import com.quoridor.model.Orientation;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Headless unit tests for {@link BoardCoordinateMapper}.
 * @author Andro
 */
class BoardCoordinateMapperTest {

    @Test
    @DisplayName("Cell and gap geometry scales positively for 9x9 and 5x5 boards")
    void cellAndGapDimensions() {
        BoardCoordinateMapper mapper9 = new BoardCoordinateMapper(640, 9);
        assertTrue(mapper9.getCellSize() > 0);
        assertTrue(mapper9.getGapSize() > 0);

        BoardCoordinateMapper mapper5 = new BoardCoordinateMapper(640, 5);
        assertTrue(mapper5.getCellSize() > mapper9.getCellSize());
    }

    @Test
    @DisplayName("Round-trip cellCenter -> pixelToCell returns exact Position for all squares")
    void roundTripCellMapping() {
        BoardCoordinateMapper mapper = new BoardCoordinateMapper(640, 9);
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                Position p = new Position(r, c);
                assertEquals(Optional.of(p), mapper.pixelToCell(mapper.cellCenterX(p), mapper.cellCenterY(p)));
            }
        }
        assertTrue(mapper.pixelToCell(-10, -10).isEmpty());
        assertTrue(mapper.pixelToCell(700, 700).isEmpty());
    }

    @Test
    @DisplayName("Wall slot snapping maps gap coordinates to valid Wall anchors")
    void wallSlotMapping() {
        BoardCoordinateMapper mapper = new BoardCoordinateMapper(640, 9);
        double px = mapper.cellCenterX(new Position(0, 0));
        double py = mapper.cellY(0) + mapper.getCellSize() + mapper.getGapSize() / 2.0;

        assertEquals(Optional.of(new Wall(0, 0, Orientation.HORIZONTAL)),
                mapper.pixelToWall(px, py, Orientation.HORIZONTAL));

        double vx = mapper.cellX(2) + mapper.getCellSize() + mapper.getGapSize() / 2.0;
        double vy = mapper.cellCenterY(new Position(3, 2));
        assertEquals(Optional.of(new Wall(3, 2, Orientation.VERTICAL)),
                mapper.pixelToWall(vx, vy, Orientation.VERTICAL));
    }
}
