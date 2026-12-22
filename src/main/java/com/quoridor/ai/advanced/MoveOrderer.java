package com.quoridor.ai.advanced;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Bonus AI Innovation: Move Ordering and tactical wall relevance filtering.
 * Trying strong moves first increases Alpha-Beta cutoffs while ignoring distant corner walls.
 * @author Ahmed
 */
public class MoveOrderer {

    private static final int MAX_PLY = 64;
    private final Move[][] killerMoves = new Move[MAX_PLY][2];
    private final PathFinder pathFinder = new PathFinder();

    /** Generates all legal pawn moves plus legal walls inside the tactical relevance mask. */
    public List<Move> generateCandidateMoves(GameState state, MoveValidator validator) {
        if (state == null || state.isTerminal()) return List.of();
        Player current = state.getCurrentPlayer();
        List<Move> candidates = new ArrayList<>();
        for (Position pos : validator.getLegalPawnMoves(state, current.getId())) candidates.add(Move.pawnMove(pos));
        if (current.getWallsRemaining() > 0) {
            for (Wall w : validator.getLegalWallsInMask(state, current.getId(), buildRelevanceMask(state))) {
                candidates.add(Move.wallPlacement(w));
            }
        }
        return candidates;
    }

    /** Returns a copy sorted: PV/TT move, winning steps, killers, advancing pawns, nearby walls. */
    public List<Move> orderMoves(GameState state, List<Move> moves, Move pvMove, int ply) {
        List<Move> ordered = new ArrayList<>(moves);
        if (ordered.size() <= 1) return ordered;
        Player current = state.getCurrentPlayer();
        int boardSize = state.getBoard().getSize();
        List<Position> myPath = pathFinder.shortestPath(state, current.getId());
        Position bestStep = myPath.isEmpty() ? null : myPath.get(0);
        Player opp = findClosestOpponent(state, current);
        Position oppPos = opp != null ? opp.getPosition() : null;
        ordered.sort(Comparator.comparingDouble((Move m) -> scoreMove(m, current.getId(), boardSize, pvMove, ply, bestStep, oppPos)).reversed());
        return ordered;
    }

    /** Filters an existing move list down to all pawn moves and nearby tactical walls. */
    public List<Move> filterRelevantWalls(GameState state, List<Move> legalMoves) {
        boolean[][] mask = buildRelevanceMask(state);
        List<Move> filtered = new ArrayList<>();
        for (Move m : legalMoves) {
            if (m.isPawnMove()) {
                filtered.add(m);
            } else {
                Wall w = m.getWall();
                if (w.row() >= 0 && w.row() < mask.length && w.col() >= 0 && w.col() < mask.length && mask[w.row()][w.col()]) {
                    filtered.add(m);
                }
            }
        }
        return filtered.isEmpty() ? legalMoves : filtered;
    }

    /** Marks wall slots within radius 1 of every pawn, next 2 path steps, and placed walls. */
    public boolean[][] buildRelevanceMask(GameState state) {
        int wallLimit = state.getBoard().getSize() - 1;
        boolean[][] mask = new boolean[wallLimit][wallLimit];
        for (Player p : state.getAllPlayers()) {
            markAround(mask, p.getPosition(), 1);
            List<Position> path = pathFinder.shortestPath(state, p.getId());
            for (int i = 0; i < Math.min(2, path.size()); i++) markAround(mask, path.get(i), 1);
        }
        for (Wall w : state.getBoard().getPlacedWalls()) markAround(mask, new Position(w.row(), w.col()), 1);
        return mask;
    }

    public void recordKillerMove(int ply, Move move) {
        if (ply < 0 || ply >= MAX_PLY || move == null || move.equals(killerMoves[ply][0])) return;
        killerMoves[ply][1] = killerMoves[ply][0];
        killerMoves[ply][0] = move;
    }

    public void clearKillers() {
        for (int i = 0; i < MAX_PLY; i++) { killerMoves[i][0] = null; killerMoves[i][1] = null; }
    }

    private double scoreMove(Move move, PlayerId id, int size, Move pv, int ply, Position bestStep, Position oppPos) {
        if (pv != null && pv.equals(move)) return 1_000_000.0;
        if (move.isPawnMove() && id.isGoal(move.getTargetPosition(), size)) return 900_000.0;
        if (ply >= 0 && ply < MAX_PLY) {
            if (move.equals(killerMoves[ply][0])) return 500_000.0;
            if (move.equals(killerMoves[ply][1])) return 450_000.0;
        }
        if (move.isPawnMove()) {
            Position target = move.getTargetPosition();
            return 100_000.0 + goalProgress(id, target, size) * 100.0 + (target.equals(bestStep) ? 10_000.0 : 0.0);
        }
        Wall w = move.getWall();
        return 10_000.0 - (oppPos != null ? (Math.abs(w.row() - oppPos.row()) + Math.abs(w.col() - oppPos.col())) * 400.0 : 0.0);
    }

    private static void markAround(boolean[][] mask, Position c, int r) {
        int lim = mask.length - 1;
        for (int row = Math.max(0, c.row() - r); row <= Math.min(lim, c.row() + r); row++) {
            for (int col = Math.max(0, c.col() - r); col <= Math.min(lim, c.col() + r); col++) mask[row][col] = true;
        }
    }

    private Player findClosestOpponent(GameState state, Player current) {
        Player closest = null;
        int bestPath = Integer.MAX_VALUE;
        for (Player p : state.getAllPlayers()) {
            if (p.getId() == current.getId()) continue;
            int path = pathFinder.shortestPathLength(state, p.getId());
            if (path >= 0 && path < bestPath) { bestPath = path; closest = p; }
        }
        return closest;
    }

    private static int goalProgress(PlayerId id, Position pos, int size) {
        return switch (id) {
            case P1 -> (size - 1) - pos.row();
            case P2 -> pos.row();
            case P3 -> pos.col();
            case P4 -> (size - 1) - pos.col();
        };
    }
}
