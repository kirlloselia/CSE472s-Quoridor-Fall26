package com.quoridor.rules;

import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MoveValidator} covering movement, jumping, wall collision, and path rules.
 * @author Kirllos
 */
class MoveValidatorTest {

    private final MoveValidator validator = new MoveValidator();

    @Test
    @DisplayName("Initial 9x9 pawn has 3 legal orthogonal moves (up, left, right)")
    void initialOrthogonalMoves() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        List<Position> moves = validator.getLegalPawnMoves(state, PlayerId.P1);
        assertEquals(3, moves.size());
        assertTrue(moves.containsAll(List.of(new Position(7, 4), new Position(8, 3), new Position(8, 5))));
    }

    @Test
    @DisplayName("Straight jump over adjacent opponent pawn when no wall blocks behind")
    void straightJumpOverOpponent() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        state.getPlayer(PlayerId.P1).moveTo(new Position(4, 4));
        state.getPlayer(PlayerId.P2).moveTo(new Position(3, 4));

        List<Position> moves = validator.getLegalPawnMoves(state, PlayerId.P1);
        assertTrue(moves.contains(new Position(2, 4)));
        assertFalse(moves.contains(new Position(3, 4)));
    }

    @Test
    @DisplayName("Diagonal jumps allowed when wall or board edge blocks straight jump")
    void diagonalJumpWhenStraightBlocked() {
        // Case A: Wall behind opponent
        GameState wallCase = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        wallCase.getPlayer(PlayerId.P1).moveTo(new Position(4, 4));
        wallCase.getPlayer(PlayerId.P2).moveTo(new Position(3, 4));
        wallCase.getBoard().placeWall(new Wall(2, 4, Orientation.HORIZONTAL));

        List<Position> movesA = validator.getLegalPawnMoves(wallCase, PlayerId.P1);
        assertFalse(movesA.contains(new Position(2, 4)));
        assertTrue(movesA.contains(new Position(3, 3)));
        assertTrue(movesA.contains(new Position(3, 5)));

        // Side wall blocks one diagonal while leaving the other open
        wallCase.getBoard().placeWall(new Wall(3, 4, Orientation.VERTICAL));
        List<Position> movesSideBlocked = validator.getLegalPawnMoves(wallCase, PlayerId.P1);
        assertTrue(movesSideBlocked.contains(new Position(3, 3)));
        assertFalse(movesSideBlocked.contains(new Position(3, 5)));

        // Case B: Board edge behind opponent
        GameState edgeCase = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        edgeCase.getPlayer(PlayerId.P1).moveTo(new Position(1, 4));
        edgeCase.getPlayer(PlayerId.P2).moveTo(new Position(0, 4));
        List<Position> movesB = validator.getLegalPawnMoves(edgeCase, PlayerId.P1);
        assertTrue(movesB.contains(new Position(0, 3)));
        assertTrue(movesB.contains(new Position(0, 5)));
    }

    @Test
    @DisplayName("Wall blocking last remaining path is rejected with descriptive reason")
    void pathRuleRejectsBlockingWall() {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_HUMAN, null));
        state.getBoard().placeWall(new Wall(0, 3, Orientation.VERTICAL));
        state.getBoard().placeWall(new Wall(0, 4, Orientation.VERTICAL));

        Move closingWall = Move.wallPlacement(new Wall(1, 3, Orientation.HORIZONTAL));
        assertFalse(validator.isValidMove(state, closingWall));
        String reason = validator.getInvalidMoveReason(state, closingWall);
        assertNotNull(reason);
        assertTrue(reason.toLowerCase().contains("block"));
    }

    @Test
    @DisplayName("Player with zero walls remaining cannot place a wall")
    void zeroWallsRejected() {
        GameConfig config = new GameConfig(9, 2, 0, GameMode.HUMAN_VS_HUMAN, null);
        GameState state = new GameState(config);
        Move wallMove = Move.wallPlacement(new Wall(4, 4, Orientation.HORIZONTAL));
        assertFalse(validator.isValidMove(state, wallMove));
        assertTrue(validator.getLegalWallPlacements(state, PlayerId.P1).isEmpty());
    }
}
