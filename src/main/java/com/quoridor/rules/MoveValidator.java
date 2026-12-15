package com.quoridor.rules;

import com.quoridor.model.Board;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Enforces the complete Quoridor movement, jumping, wall collision, and path rules.
 * @author Kirllos
 */
public class MoveValidator {

    private static final int[] D_ROW = {-1, 1, 0, 0};
    private static final int[] D_COL = {0, 0, -1, 1};

    private static final int WALL_CACHE_SIZE = 10;
    private static final Wall[][][] WALL_CACHE = new Wall[WALL_CACHE_SIZE][WALL_CACHE_SIZE][2];

    static {
        for (int r = 0; r < WALL_CACHE_SIZE; r++) {
            for (int c = 0; c < WALL_CACHE_SIZE; c++) {
                WALL_CACHE[r][c][0] = new Wall(r, c, Orientation.HORIZONTAL);
                WALL_CACHE[r][c][1] = new Wall(r, c, Orientation.VERTICAL);
            }
        }
    }

    private static Wall wallOf(int r, int c, Orientation orientation) {
        if (r >= 0 && r < WALL_CACHE_SIZE && c >= 0 && c < WALL_CACHE_SIZE) {
            return WALL_CACHE[r][c][orientation == Orientation.HORIZONTAL ? 0 : 1];
        }
        return new Wall(r, c, orientation);
    }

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
        return getInvalidMoveReason(state, move) == null;
    }

    /**
     * Generates all legal moves (both pawn moves and wall placements) for the current player.
     */
    public List<Move> getLegalMoves(GameState state) {
        if (state == null || state.isTerminal()) {
            return List.of();
        }
        PlayerId currentId = state.getCurrentPlayer().getId();
        List<Position> pawnMoves = getLegalPawnMoves(state, currentId);
        List<Wall> wallPlacements = getLegalWallPlacements(state, currentId);

        List<Move> all = new ArrayList<>(pawnMoves.size() + wallPlacements.size());
        for (Position pos : pawnMoves) {
            all.add(Move.pawnMove(pos));
        }
        for (Wall wall : wallPlacements) {
            all.add(Move.wallPlacement(wall));
        }
        return all;
    }

    /**
     * Computes all legal destination squares for {@code playerId}'s pawn.
     */
    public List<Position> getLegalPawnMoves(GameState state, PlayerId playerId) {
        Board board = state.getBoard();
        Position current = state.getPlayer(playerId).getPosition();
        int r = current.row();
        int c = current.col();
        List<Position> legal = new ArrayList<>(5);

        for (int d = 0; d < 4; d++) {
            if (!canStep(board, r, c, d)) {
                continue;
            }
            int dr = D_ROW[d];
            int dc = D_COL[d];
            int ar = r + dr;
            int ac = c + dc;
            if (!isCellOccupied(state, ar, ac)) {
                addUnique(legal, PathFinder.positionOf(ar, ac));
                continue;
            }

            // Adjacent square is occupied by another pawn: attempt straight jump first
            int jr = ar + dr;
            int jc = ac + dc;
            if (canStep(board, ar, ac, d) && !isCellOccupied(state, jr, jc)) {
                addUnique(legal, PathFinder.positionOf(jr, jc));
            } else {
                // Straight jump blocked by wall, board edge, or a third pawn -> diagonal jumps
                int p1 = (d < 2) ? 2 : 0;
                int p2 = (d < 2) ? 3 : 1;
                if (canStep(board, ar, ac, p1)) {
                    int dRow = ar + D_ROW[p1];
                    int dCol = ac + D_COL[p1];
                    if (!isCellOccupied(state, dRow, dCol)) {
                        addUnique(legal, PathFinder.positionOf(dRow, dCol));
                    }
                }
                if (canStep(board, ar, ac, p2)) {
                    int dRow = ar + D_ROW[p2];
                    int dCol = ac + D_COL[p2];
                    if (!isCellOccupied(state, dRow, dCol)) {
                        addUnique(legal, PathFinder.positionOf(dRow, dCol));
                    }
                }
            }
        }
        return legal;
    }

    /**
     * Counts legal pawn destinations for {@code playerId} without allocating lists.
     */
    public int countLegalPawnMoves(GameState state, PlayerId playerId) {
        List<Player> players = state.getAllPlayers();
        if (players.size() > 2) {
            return countFourPlayerPawnMoves(state, playerId);
        }
        Board board = state.getBoard();
        Position me = state.getPlayer(playerId).getPosition();
        Position opp = state.getOpponent(playerId).getPosition();
        int r = me.row();
        int c = me.col();
        int oppR = opp.row();
        int oppC = opp.col();
        int count = 0;

        for (int d = 0; d < 4; d++) {
            if (!canStep(board, r, c, d)) {
                continue;
            }
            int ar = r + D_ROW[d];
            int ac = c + dc(d);
            if (ar != oppR || ac != oppC) {
                count++;
                continue;
            }
            if (canStep(board, ar, ac, d)) {
                count++;
            } else {
                // Perpendicular directions around the opponent pawn
                int p1 = (d < 2) ? 2 : 0;
                int p2 = (d < 2) ? 3 : 1;
                if (canStep(board, ar, ac, p1)) {
                    count++;
                }
                if (canStep(board, ar, ac, p2)) {
                    count++;
                }
            }
        }
        return count;
    }

    private int countFourPlayerPawnMoves(GameState state, PlayerId playerId) {
        Board board = state.getBoard();
        int size = board.getSize();
        if (size > 11) {
            return getLegalPawnMoves(state, playerId).size();
        }
        Position current = state.getPlayer(playerId).getPosition();
        int r = current.row();
        int c = current.col();
        long seenLo = 0L;
        long seenHi = 0L;
        int count = 0;

        for (int d = 0; d < 4; d++) {
            if (!canStep(board, r, c, d)) {
                continue;
            }
            int dr = D_ROW[d];
            int dc = D_COL[d];
            int ar = r + dr;
            int ac = c + dc;
            if (!isCellOccupied(state, ar, ac)) {
                int idx = ar * size + ac;
                long bit = 1L << (idx & 63);
                if (idx < 64) {
                    if ((seenLo & bit) == 0L) { seenLo |= bit; count++; }
                } else {
                    if ((seenHi & bit) == 0L) { seenHi |= bit; count++; }
                }
                continue;
            }

            int jr = ar + dr;
            int jc = ac + dc;
            if (canStep(board, ar, ac, d) && !isCellOccupied(state, jr, jc)) {
                int idx = jr * size + jc;
                long bit = 1L << (idx & 63);
                if (idx < 64) {
                    if ((seenLo & bit) == 0L) { seenLo |= bit; count++; }
                } else {
                    if ((seenHi & bit) == 0L) { seenHi |= bit; count++; }
                }
            } else {
                int p1 = (d < 2) ? 2 : 0;
                int p2 = (d < 2) ? 3 : 1;
                for (int pd = 0; pd < 2; pd++) {
                    int pDir = (pd == 0) ? p1 : p2;
                    if (canStep(board, ar, ac, pDir)) {
                        int dRow = ar + D_ROW[pDir];
                        int dCol = ac + D_COL[pDir];
                        if (!isCellOccupied(state, dRow, dCol)) {
                            int idx = dRow * size + dCol;
                            long bit = 1L << (idx & 63);
                            if (idx < 64) {
                                if ((seenLo & bit) == 0L) { seenLo |= bit; count++; }
                            } else {
                                if ((seenHi & bit) == 0L) { seenHi |= bit; count++; }
                            }
                        }
                    }
                }
            }
        }
        return count;
    }

    private static int dc(int d) {
        return D_COL[d];
    }

    private static boolean canStep(Board board, int r, int c, int dir) {
        return switch (dir) {
            case 0 -> board.canMoveUp(r, c);
            case 1 -> board.canMoveDown(r, c);
            case 2 -> board.canMoveLeft(r, c);
            default -> board.canMoveRight(r, c);
        };
    }

    private static void addUnique(List<Position> legal, Position pos) {
        if (!legal.contains(pos)) {
            legal.add(pos);
        }
    }

    private static boolean isCellOccupied(GameState state, int row, int col) {
        for (Player p : state.getAllPlayers()) {
            Position pos = p.getPosition();
            if (pos.row() == row && pos.col() == col) {
                return true;
            }
        }
        return false;
    }

    /**
     * Computes all legal wall placements for {@code playerId}.
     */
    public List<Wall> getLegalWallPlacements(GameState state, PlayerId playerId) {
        return collectLegalWalls(state, playerId, null);
    }

    /**
     * Computes legal wall placements restricted to wall anchors marked {@code true} in {@code relevantMask}.
     * Lets AI search skip distant walls before running any path checks.
     */
    public List<Wall> getLegalWallsInMask(GameState state, PlayerId playerId, boolean[][] relevantMask) {
        return collectLegalWalls(state, playerId, relevantMask);
    }

    private List<Wall> collectLegalWalls(GameState state, PlayerId playerId, boolean[][] relevantMask) {
        Player player = state.getPlayer(playerId);
        if (player.getWallsRemaining() <= 0) {
            return List.of();
        }
        Board board = state.getBoard();
        int wallLimit = board.getSize() - 1;

        // Shortest-path shortcut: compute each player's current shortest path once.
        // If a candidate wall does not cross ANY step of player P's current shortest path,
        // that path stays completely open, so we skip running BFS for P.
        List<Player> players = state.getAllPlayers();
        List<List<Position>> fullPaths = new ArrayList<>(players.size());
        for (Player p : players) {
            List<Position> full = new ArrayList<>();
            full.add(p.getPosition());
            full.addAll(pathFinder.shortestPath(state, p.getId()));
            fullPaths.add(full);
        }

        List<Wall> legalWalls = new ArrayList<>();
        for (int r = 0; r < wallLimit; r++) {
            for (int c = 0; c < wallLimit; c++) {
                if (relevantMask != null && !relevantMask[r][c]) {
                    continue;
                }
                for (Orientation orientation : Orientation.values()) {
                    if (board.hasWallConflict(r, c, orientation)) {
                        continue;
                    }
                    Wall candidate = wallOf(r, c, orientation);
                    if (isLegalWallAgainstPaths(state, board, candidate, players, fullPaths)) {
                        legalWalls.add(candidate);
                    }
                }
            }
        }
        return legalWalls;
    }

    private boolean isLegalWallAgainstPaths(
            GameState state,
            Board board,
            Wall candidate,
            List<Player> players,
            List<List<Position>> fullPaths) {
        int cutMask = 0;
        for (int i = 0; i < players.size(); i++) {
            if (wallCutsPath(candidate, fullPaths.get(i))) {
                cutMask |= (1 << i);
            }
        }
        // Fast path: wall doesn't touch any player's existing shortest path, so all paths stay valid.
        if (cutMask == 0) {
            return true;
        }

        // Only run BFS for the player(s) whose existing shortest path was actually intersected.
        board.placeWall(candidate);
        try {
            for (int i = 0; i < players.size(); i++) {
                if ((cutMask & (1 << i)) != 0
                        && !pathFinder.hasPathToGoal(state, players.get(i).getId())) {
                    return false;
                }
            }
            return true;
        } finally {
            board.removeWall(candidate);
        }
    }

    private boolean wallCutsPath(Wall wall, List<Position> fullPath) {
        if (fullPath.size() < 2) {
            return false;
        }
        int wr = wall.row();
        int wc = wall.col();
        if (wall.orientation() == Orientation.HORIZONTAL) {
            for (int i = 0; i < fullPath.size() - 1; i++) {
                Position a = fullPath.get(i);
                Position b = fullPath.get(i + 1);
                if (a.col() == b.col()
                        && (a.col() == wc || a.col() == wc + 1)
                        && Math.min(a.row(), b.row()) == wr) {
                    return true;
                }
            }
        } else {
            for (int i = 0; i < fullPath.size() - 1; i++) {
                Position a = fullPath.get(i);
                Position b = fullPath.get(i + 1);
                if (a.row() == b.row()
                        && (a.row() == wr || a.row() == wr + 1)
                        && Math.min(a.col(), b.col()) == wc) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Validates a move and returns a human-readable error message if illegal, or {@code null} if legal.
     */
    public String getInvalidMoveReason(GameState state, Move move) {
        if (state == null || move == null) {
            return "Game state and move must not be null.";
        }
        if (state.isTerminal()) {
            return "Game is already over.";
        }
        Player current = state.getCurrentPlayer();
        if (move.isPawnMove()) {
            List<Position> legalPawnMoves = getLegalPawnMoves(state, current.getId());
            if (!legalPawnMoves.contains(move.getTargetPosition())) {
                return "Cannot move pawn to that square (blocked or out of reach).";
            }
            return null;
        }

        if (current.getWallsRemaining() <= 0) {
            return "No walls remaining.";
        }
        Wall wall = move.getWall();
        Board board = state.getBoard();
        if (!board.isValidWallCoordinate(wall)) {
            return "Wall is out of board bounds.";
        }
        if (board.hasWallConflict(wall)) {
            return "Wall overlaps or crosses an existing wall.";
        }
        board.placeWall(wall);
        try {
            if (!pathFinder.allPlayersHavePath(state)) {
                return "Illegal wall: would block a player from reaching their goal.";
            }
        } finally {
            board.removeWall(wall);
        }
        return null;
    }
}
