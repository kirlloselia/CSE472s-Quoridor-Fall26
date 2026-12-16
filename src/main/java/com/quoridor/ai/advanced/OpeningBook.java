package com.quoridor.ai.advanced;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.rules.MoveValidator;

import java.util.Optional;

/**
 * Bonus AI Innovation: Curated Opening Book for standard 9x9 2-player Quoridor.
 * @author Ahmed
 */
public class OpeningBook {

    private final MoveValidator moveValidator = new MoveValidator();

    public OpeningBook() {
    }

    /**
     * Returns a curated opening move for standard 9x9 matches (first 3 turns each in 2-player,
     * and the opening inward step for each player in round 1 of 4-player mode) before any walls exist.
     */
    public Optional<Move> lookup(GameState state) {
        if (state.getBoard().getSize() != 9 || !state.getBoard().getPlacedWalls().isEmpty()) {
            return Optional.empty();
        }
        int playerCount = state.getAllPlayers().size();
        Player current = state.getCurrentPlayer();
        Position pos = current.getPosition();
        Move candidate = null;

        if (playerCount == 2 && state.getTurnCount() <= 5) {
            if (current.getId() == PlayerId.P1 && pos.col() == 4 && pos.row() >= 5) {
                candidate = Move.pawnMove(new Position(pos.row() - 1, 4));
            } else if (current.getId() == PlayerId.P2 && pos.col() == 4 && pos.row() <= 3) {
                candidate = Move.pawnMove(new Position(pos.row() + 1, 4));
            }
        } else if (playerCount == 4 && state.getTurnCount() < 8) {
            candidate = switch (current.getId()) {
                case P1 -> (pos.col() == 4 && pos.row() >= 7) ? Move.pawnMove(new Position(pos.row() - 1, 4)) : null;
                case P2 -> (pos.col() == 4 && pos.row() <= 1) ? Move.pawnMove(new Position(pos.row() + 1, 4)) : null;
                case P3 -> (pos.row() == 4 && pos.col() <= 1) ? Move.pawnMove(new Position(4, pos.col() + 1)) : null;
                case P4 -> (pos.row() == 4 && pos.col() >= 7) ? Move.pawnMove(new Position(4, pos.col() - 1)) : null;
            };
        }

        if (candidate != null && moveValidator.isValidMove(state, candidate)) {
            return Optional.of(candidate);
        }
        return Optional.empty();
    }
}
