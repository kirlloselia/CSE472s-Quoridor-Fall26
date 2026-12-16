package com.quoridor.ai.advanced;

import com.quoridor.model.GameState;
import com.quoridor.model.Orientation;
import com.quoridor.model.Player;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;

import java.util.Random;

/**
 * Bonus AI Innovation: 64-bit Zobrist Hashing for Quoridor board states.
 * @author Ahmed
 */
public class ZobristHash {

    public static final int MAX_BOARD_SIZE = 11;
    private static final int MAX_PLAYERS = 4;
    private static final int MAX_WALL_SLOTS = MAX_BOARD_SIZE - 1;
    private static final int MAX_WALLS_REMAINING = 20;

    private final long[][][] pawnKeys = new long[MAX_PLAYERS][MAX_BOARD_SIZE][MAX_BOARD_SIZE];
    private final long[][][] wallKeys = new long[2][MAX_WALL_SLOTS][MAX_WALL_SLOTS];
    private final long[][] wallsRemainingKeys = new long[MAX_PLAYERS][MAX_WALLS_REMAINING + 1];
    private final long[] turnKeys = new long[MAX_PLAYERS];

    public ZobristHash() {
        Random rng = new Random(0x4725EEDL);
        for (int p = 0; p < MAX_PLAYERS; p++) {
            turnKeys[p] = rng.nextLong();
            for (int w = 0; w <= MAX_WALLS_REMAINING; w++) {
                wallsRemainingKeys[p][w] = rng.nextLong();
            }
            for (int r = 0; r < MAX_BOARD_SIZE; r++) {
                for (int c = 0; c < MAX_BOARD_SIZE; c++) {
                    pawnKeys[p][r][c] = rng.nextLong();
                }
            }
        }
        for (int o = 0; o < 2; o++) {
            for (int r = 0; r < MAX_WALL_SLOTS; r++) {
                for (int c = 0; c < MAX_WALL_SLOTS; c++) {
                    wallKeys[o][r][c] = rng.nextLong();
                }
            }
        }
    }

    /**
     * Computes the 64-bit Zobrist hash of {@code state}.
     */
    public long computeHash(GameState state) {
        long h = turnKeys[state.getCurrentPlayerIndex() % MAX_PLAYERS];
        for (Player player : state.getAllPlayers()) {
            int pIdx = player.getId().index();
            Position pos = player.getPosition();
            if (pos.row() < MAX_BOARD_SIZE && pos.col() < MAX_BOARD_SIZE) {
                h ^= pawnKeys[pIdx][pos.row()][pos.col()];
            }
            int wRem = Math.min(MAX_WALLS_REMAINING, Math.max(0, player.getWallsRemaining()));
            h ^= wallsRemainingKeys[pIdx][wRem];
        }
        for (Wall wall : state.getBoard().getPlacedWalls()) {
            int oIdx = wall.orientation() == Orientation.HORIZONTAL ? 0 : 1;
            if (wall.row() < MAX_WALL_SLOTS && wall.col() < MAX_WALL_SLOTS) {
                h ^= wallKeys[oIdx][wall.row()][wall.col()];
            }
        }
        return h;
    }

    /**
     * Updates a Zobrist key in O(1) after a pawn move without scanning the entire board.
     */
    public long updateForPawnMove(
            long hash,
            int playerIdx,
            Position from,
            Position to,
            int prevTurnIdx,
            int nextTurnIdx) {
        long h = hash ^ turnKeys[prevTurnIdx % MAX_PLAYERS] ^ turnKeys[nextTurnIdx % MAX_PLAYERS];
        if (from.row() < MAX_BOARD_SIZE && from.col() < MAX_BOARD_SIZE) {
            h ^= pawnKeys[playerIdx][from.row()][from.col()];
        }
        if (to.row() < MAX_BOARD_SIZE && to.col() < MAX_BOARD_SIZE) {
            h ^= pawnKeys[playerIdx][to.row()][to.col()];
        }
        return h;
    }

    /**
     * Updates a Zobrist key in O(1) after placing a wall and decrementing walls remaining.
     */
    public long updateForWallPlacement(
            long hash,
            int playerIdx,
            Wall wall,
            int wallsBefore,
            int prevTurnIdx,
            int nextTurnIdx) {
        long h = hash ^ turnKeys[prevTurnIdx % MAX_PLAYERS] ^ turnKeys[nextTurnIdx % MAX_PLAYERS];
        int oIdx = wall.orientation() == Orientation.HORIZONTAL ? 0 : 1;
        if (wall.row() < MAX_WALL_SLOTS && wall.col() < MAX_WALL_SLOTS) {
            h ^= wallKeys[oIdx][wall.row()][wall.col()];
        }
        int prevRem = Math.min(MAX_WALLS_REMAINING, Math.max(0, wallsBefore));
        int nextRem = Math.min(MAX_WALLS_REMAINING, Math.max(0, wallsBefore - 1));
        h ^= wallsRemainingKeys[playerIdx][prevRem] ^ wallsRemainingKeys[playerIdx][nextRem];
        return h;
    }
}
