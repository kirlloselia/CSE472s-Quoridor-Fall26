package com.quoridor.ai.advanced;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.rules.MoveValidator;

import java.util.Optional;

/**
 * Bonus AI Innovation: Curated Opening Book for standard 9x9 Quoridor (before any walls exist).
 * @author Ahmed
 */
public class OpeningBook {

    private final MoveValidator moveValidator = new MoveValidator();

    public Optional<Move> lookup(GameState state) {
        if (state.getBoard().getSize() != 9 || !state.getBoard().getPlacedWalls().isEmpty()) return Optional.empty();
        int playerCount = state.getAllPlayers().size();
        Player current = state.getCurrentPlayer();
        Position pos = current.getPosition();
        Move candidate = null;

        if (playerCount == 2 && state.getTurnCount() <= 5) {
            if (current.getId() == PlayerId.P1 && pos.col() == 4 && pos.row() >= 5) candidate = Move.pawnMove(new Position(pos.row() - 1, 4));
            else if (current.getId() == PlayerId.P2 && pos.col() == 4 && pos.row() <= 3) candidate = Move.pawnMove(new Position(pos.row() + 1, 4));
        } else if (playerCount == 4 && state.getTurnCount() < 8) {
            candidate = switch (current.getId()) {
                case P1 -> (pos.col() == 4 && pos.row() >= 7) ? Move.pawnMove(new Position(pos.row() - 1, 4)) : null;
                case P2 -> (pos.col() == 4 && pos.row() <= 1) ? Move.pawnMove(new Position(pos.row() + 1, 4)) : null;
                case P3 -> (pos.row() == 4 && pos.col() <= 1) ? Move.pawnMove(new Position(4, pos.col() + 1)) : null;
                case P4 -> (pos.row() == 4 && pos.col() >= 7) ? Move.pawnMove(new Position(4, pos.col() - 1)) : null;
            };
        }
        return (candidate != null && moveValidator.isValidMove(state, candidate)) ? Optional.of(candidate) : Optional.empty();
    }
}
