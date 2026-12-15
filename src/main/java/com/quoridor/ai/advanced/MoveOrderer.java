package com.quoridor.ai.advanced;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;

import java.util.List;

/**
 * Bonus / Recommended Optimization: Move Ordering &amp; Irrelevant-Wall Pruning (Sections 3.3 &amp; 5).
 * Ordering strong moves first dramatically increases Alpha-Beta pruning cutoffs.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public class MoveOrderer {

    /**
     * Orders {@code legalMoves} from most promising to least promising.
     *
     * @param state    current game state
     * @param moves    list of legal moves
     * @param pvMove   principal variation / transposition table best move (nullable)
     * @param ply      current search ply (for killer move heuristic)
     * @return newly ordered list of moves
     */
    public List<Move> orderMoves(GameState state, List<Move> moves, Move pvMove, int ply) {
        // TODO(Ahmed): Score & sort moves descending:
        //  1. pvMove (if non-null) gets highest priority.
        //  2. Killer moves recorded at this ply.
        //  3. Pawn moves that advance toward the current player's goal (e.g., shortest-path step first).
        //  4. Wall placements adjacent to opponent's shortest path or current player's pawn.
        //  5. Remaining wall placements.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement MoveOrderer.orderMoves");
    }

    /**
     * Optional search-reduction heuristic: filters out far-away walls that are unlikely
     * to affect either player's shortest path.
     */
    public List<Move> filterRelevantWalls(GameState state, List<Move> legalMoves) {
        // TODO(Ahmed): Always keep all PAWN_MOVE actions; keep WALL_PLACE actions within
        //  Manhattan distance <= 2 of either pawn, existing walls, or shortest-path squares.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement MoveOrderer.filterRelevantWalls");
    }

    /**
     * Records a move that caused a beta cutoff at {@code ply} for the killer-move heuristic.
     */
    public void recordKillerMove(int ply, Move move) {
        // TODO(Ahmed): Maintain top 2 killer moves per ply.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement MoveOrderer.recordKillerMove");
    }

    public void clearKillers() {
        // TODO(Ahmed): Reset killer move table before each new search.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement MoveOrderer.clearKillers");
    }
}
