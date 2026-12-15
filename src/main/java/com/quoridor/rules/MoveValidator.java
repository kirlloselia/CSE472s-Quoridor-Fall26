package com.quoridor.rules;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;

import java.util.List;
import java.util.Objects;

/**
 * Enforces the complete Quoridor movement, jumping, wall collision, and path rules.
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
public class MoveValidator {

    private final PathFinder pathFinder;

    public MoveValidator() {
        this(new PathFinder());
    }

    public MoveValidator(PathFinder pathFinder) {
        this.pathFinder = Objects.requireNonNull(pathFinder, "pathFinder must not be null");
    }

    public PathFinder getPathFinder() {
        return pathFinder;
    }

    /**
     * Returns {@code true} iff {@code move} is legal for the current player in {@code state}.
     */
    public boolean isValidMove(GameState state, Move move) {
        // TODO(Kirllos): Return getInvalidMoveReason(state, move) == null.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement MoveValidator.isValidMove");
    }

    /**
     * Generates all legal moves (both pawn moves and wall placements) for the current player.
     */
    public List<Move> getLegalMoves(GameState state) {
        // TODO(Kirllos): Combine getLegalPawnMoves and getLegalWallPlacements for state.getCurrentPlayer().getId().
        throw new UnsupportedOperationException("TODO(Kirllos): Implement MoveValidator.getLegalMoves");
    }

    /**
     * Computes all legal destination squares for {@code playerId}'s pawn.
     */
    public List<Position> getLegalPawnMoves(GameState state, PlayerId playerId) {
        // TODO(Kirllos): Implement all 4 orthogonal directions (N, S, E, W):
        //  For each direction (dr, dc):
        //   1. Check target = current + (dr, dc) is within bounds and NOT blocked by a wall.
        //   2. If target is unoccupied by any other pawn -> add target.
        //   3. If target IS occupied by another pawn:
        //      a. Check straight jump = target + (dr, dc): if within bounds, not wall-blocked, and unoccupied -> add straight jump.
        //      b. Otherwise (wall or board edge or 4P pawn blocks straight jump):
        //         check the two perpendicular diagonal steps from target (e.g., (+-1, 0) or (0, +-1)):
        //         if within bounds, not wall-blocked from target, and unoccupied -> add diagonal square.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement MoveValidator.getLegalPawnMoves");
    }

    /**
     * Computes all legal wall placements for {@code playerId}.
     */
    public List<Wall> getLegalWallPlacements(GameState state, PlayerId playerId) {
        // TODO(Kirllos):
        //  1. If player.getWallsRemaining() <= 0, return empty list immediately.
        //  2. Loop r in [0, boardSize - 2], c in [0, boardSize - 2], and both Orientations:
        //     - Skip if board.hasWallConflict(candidate).
        //     - Temporarily place wall on board, check pathFinder.allPlayersHavePath(state), then remove wall!
        //     - Add valid walls to result list.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement MoveValidator.getLegalWallPlacements");
    }

    /**
     * Validates a move and returns a human-readable error message if illegal, or {@code null} if legal.
     * Used by {@code GameController} and {@code BoardCanvas} for user feedback (Section 3.2).
     */
    public String getInvalidMoveReason(GameState state, Move move) {
        // TODO(Kirllos): Return clear messages such as:
        //  - "Game is already over."
        //  - "Cannot move pawn to that square (blocked or out of reach)."
        //  - "No walls remaining."
        //  - "Wall is out of board bounds."
        //  - "Wall overlaps or crosses an existing wall."
        //  - "Illegal wall: would block a player from reaching their goal."
        //  Return null when valid.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement MoveValidator.getInvalidMoveReason");
    }
}
