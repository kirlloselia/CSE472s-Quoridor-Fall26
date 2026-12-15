package com.quoridor.ui;

import com.quoridor.model.Position;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Headless unit tests for {@link BoardCoordinateMapper}.
 * <p>
 * Assigned to: <b>Andro</b>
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
    @Disabled("TODO(Andro): Enable after implementing BoardCoordinateMapper")
    @DisplayName("Round-trip cellCenter -> pixelToCell returns exact Position for all squares")
    void roundTripCellMapping() {
        // TODO(Andro):
        //  BoardCoordinateMapper mapper = new BoardCoordinateMapper(640, 9);
        //  for (int r = 0; r < 9; r++) {
        //      for (int c = 0; c < 9; c++) {
        //          Position p = new Position(r, c);
        //          assertEquals(Optional.of(p), mapper.pixelToCell(mapper.cellCenterX(p), mapper.cellCenterY(p)));
        //      }
        //  }
        //  assertTrue(mapper.pixelToCell(-10, -10).isEmpty());
    }

    @Test
    @Disabled("TODO(Andro): Enable after implementing BoardCoordinateMapper.pixelToWall")
    @DisplayName("Wall slot snapping maps gap coordinates to valid Wall anchors")
    void wallSlotMapping() {
        // TODO(Andro): Click inside gap between (0,0) and (1,0) -> assert Optional.of(new Wall(0, 0, HORIZONTAL)).
    }
}
