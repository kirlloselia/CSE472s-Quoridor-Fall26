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
 * Enforces Quoridor movement, straight/diagonal jumping, wall conflict, and path rules.
 * @author Kirllos
 */
public class MoveValidator {

    private static final int[] D_ROW = {-1, 1, 0, 0};
    private static final int[] D_COL = {0, 0, -1, 1};
    private final PathFinder pathFinder;

    public MoveValidator() { this(new PathFinder()); }
    public MoveValidator(PathFinder pathFinder) { this.pathFinder = Objects.requireNonNull(pathFinder, "pathFinder must not be null"); }
    public PathFinder getPathFinder() { return pathFinder; }
    public boolean isValidMove(GameState state, Move move) { return getInvalidMoveReason(state, move) == null; }
    public int countLegalPawnMoves(GameState state, PlayerId playerId) { return getLegalPawnMoves(state, playerId).size(); }
    public List<Wall> getLegalWallPlacements(GameState state, PlayerId playerId) { return collectLegalWalls(state, playerId, null); }
    public List<Wall> getLegalWallsInMask(GameState state, PlayerId playerId, boolean[][] mask) { return collectLegalWalls(state, playerId, mask); }

    public List<Move> getLegalMoves(GameState state) {
        if (state == null || state.isTerminal()) return List.of();
        PlayerId id = state.getCurrentPlayer().getId();
        List<Move> all = new ArrayList<>();
        for (Position pos : getLegalPawnMoves(state, id)) all.add(Move.pawnMove(pos));
        for (Wall wall : getLegalWallPlacements(state, id)) all.add(Move.wallPlacement(wall));
        return all;
    }

    public List<Position> getLegalPawnMoves(GameState state, PlayerId playerId) {
        Board board = state.getBoard();
        Position current = state.getPlayer(playerId).getPosition();
        int r = current.row(), c = current.col();
        List<Position> legal = new ArrayList<>(5);
        for (int d = 0; d < 4; d++) {
            if (!PathFinder.canStep(board, r, c, d)) continue;
            int ar = r + D_ROW[d], ac = c + D_COL[d];
            if (!isCellOccupied(state, ar, ac)) { addUnique(legal, new Position(ar, ac)); continue; }
            int jr = ar + D_ROW[d], jc = ac + D_COL[d];
            if (PathFinder.canStep(board, ar, ac, d) && !isCellOccupied(state, jr, jc)) {
                addUnique(legal, new Position(jr, jc));
            } else {
                // Straight jump blocked by wall, edge, or third pawn -> allow diagonal side-steps.
                for (int sd : (d < 2) ? new int[]{2, 3} : new int[]{0, 1}) {
                    if (PathFinder.canStep(board, ar, ac, sd)) {
                        int dr = ar + D_ROW[sd], dc = ac + D_COL[sd];
                        if (!isCellOccupied(state, dr, dc)) addUnique(legal, new Position(dr, dc));
                    }
                }
            }
        }
        return legal;
    }

    /** Returns a descriptive error message if illegal, or {@code null} if legal. */
    public String getInvalidMoveReason(GameState state, Move move) {
        if (state == null || move == null) return "Game state and move must not be null.";
        if (state.isTerminal()) return "Game is already over.";
        Player current = state.getCurrentPlayer();
        if (move.isPawnMove()) {
            return getLegalPawnMoves(state, current.getId()).contains(move.getTargetPosition())
                    ? null : "Cannot move pawn to that square (blocked or out of reach).";
        }
        if (current.getWallsRemaining() <= 0) return "No walls remaining.";
        Wall wall = move.getWall();
        Board board = state.getBoard();
        if (!board.isValidWallCoordinate(wall)) return "Wall is out of board bounds.";
        if (board.hasWallConflict(wall)) return "Wall overlaps or crosses an existing wall.";
        return wallKeepsAllPathsOpen(state, board, wall)
                ? null : "Illegal wall: would block a player from reaching their goal.";
    }

    private List<Wall> collectLegalWalls(GameState state, PlayerId playerId, boolean[][] relevantMask) {
        if (state.getPlayer(playerId).getWallsRemaining() <= 0) return List.of();
        Board board = state.getBoard();
        int wallLimit = board.getSize() - 1;
        // Skip BFS when a wall does not cross any player's current shortest path.
        List<List<Position>> fullPaths = new ArrayList<>();
        for (Player p : state.getAllPlayers()) {
            List<Position> full = new ArrayList<>();
            full.add(p.getPosition());
            full.addAll(pathFinder.shortestPath(state, p.getId()));
            fullPaths.add(full);
        }
        List<Wall> legalWalls = new ArrayList<>();
        for (int r = 0; r < wallLimit; r++) {
            for (int c = 0; c < wallLimit; c++) {
                if (relevantMask != null && !relevantMask[r][c]) continue;
                for (Orientation o : Orientation.values()) {
                    if (board.hasWallConflict(r, c, o)) continue;
                    Wall candidate = new Wall(r, c, o);
                    if (!cutsAnyPath(candidate, fullPaths) || wallKeepsAllPathsOpen(state, board, candidate)) {
                        legalWalls.add(candidate);
                    }
                }
            }
        }
        return legalWalls;
    }

    private boolean wallKeepsAllPathsOpen(GameState state, Board board, Wall candidate) {
        board.placeWall(candidate);
        try { return pathFinder.allPlayersHavePath(state); }
        finally { board.removeWall(candidate); }
    }

    private static boolean cutsAnyPath(Wall wall, List<List<Position>> fullPaths) {
        for (List<Position> path : fullPaths) if (wallCutsPath(wall, path)) return true;
        return false;
    }

    private static boolean wallCutsPath(Wall wall, List<Position> path) {
        int wr = wall.row(), wc = wall.col();
        boolean horiz = wall.orientation() == Orientation.HORIZONTAL;
        for (int i = 0; i < path.size() - 1; i++) {
            Position a = path.get(i), b = path.get(i + 1);
            boolean cuts = horiz
                    ? (a.col() == b.col() && (a.col() == wc || a.col() == wc + 1) && Math.min(a.row(), b.row()) == wr)
                    : (a.row() == b.row() && (a.row() == wr || a.row() == wr + 1) && Math.min(a.col(), b.col()) == wc);
            if (cuts) return true;
        }
        return false;
    }

    private static boolean isCellOccupied(GameState state, int row, int col) {
        for (Player p : state.getAllPlayers()) {
            Position pos = p.getPosition();
            if (pos.row() == row && pos.col() == col) return true;
        }
        return false;
    }

    private static void addUnique(List<Position> legal, Position pos) {
        if (!legal.contains(pos)) legal.add(pos);
    }
}
