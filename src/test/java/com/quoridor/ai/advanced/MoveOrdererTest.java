package com.quoridor.ai.advanced;

import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import com.quoridor.rules.MoveValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MoveOrderer} and {@link OpeningBook}.
 * @author Ahmed
 */
class MoveOrdererTest {

    private final MoveValidator validator = new MoveValidator();

    @Test
    @DisplayName("PV / TT move is ordered first and all input moves are preserved")
    void pvMovePlacedFirst() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        List<Move> legalMoves = validator.getLegalMoves(state);
        Move pvMove = Move.wallPlacement(new Wall(4, 4, Orientation.HORIZONTAL));

        MoveOrderer orderer = new MoveOrderer();
        List<Move> ordered = orderer.orderMoves(state, legalMoves, pvMove, 0);

        assertEquals(pvMove, ordered.get(0));
        assertEquals(legalMoves.size(), ordered.size());
    }

    @Test
    @DisplayName("filterRelevantWalls keeps all pawn moves and prunes distant corner walls")
    void relevantWallFiltering() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        List<Move> legalMoves = validator.getLegalMoves(state);

        MoveOrderer orderer = new MoveOrderer();
        List<Move> filtered = orderer.filterRelevantWalls(state, legalMoves);

        assertTrue(filtered.size() < legalMoves.size());
        assertTrue(filtered.contains(Move.pawnMove(new Position(7, 4))));
        assertTrue(filtered.contains(Move.pawnMove(new Position(8, 3))));
        assertTrue(filtered.contains(Move.pawnMove(new Position(8, 5))));
    }
}
