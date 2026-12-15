package com.quoridor.ai.advanced;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;

import java.util.Optional;

/**
 * Bonus AI Innovation: Curated Opening Book for standard 9x9 2-player Quoridor (Section 5).
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public class OpeningBook {

    public OpeningBook() {
        // TODO(Ahmed): Populate opening book map/rules for early plies (turns 0..3) on 9x9 boards
        //  (e.g., central pawn advance toward center row / classic symmetrical responses).
    }

    /**
     * Returns a book move if {@code state} matches a known 9x9 opening position.
     */
    public Optional<Move> lookup(GameState state) {
        // TODO(Ahmed): Verify boardSize == 9 and playerCount == 2; look up opening move and return Optional.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement OpeningBook.lookup");
    }
}
