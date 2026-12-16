package com.quoridor.ai.advanced;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Move Ordering &amp; Tactical Wall Pruning.
 * Ordering strong moves first increases Alpha-Beta cutoffs, and skipping distant corner walls
 * shrinks the branching factor without hiding tactical blocks near pawns or shortest paths.
 * @author Ahmed
 */
public class MoveOrderer {

    private static final int MAX_PLY = 64;
    private static final int MAX_PLAYERS = 4;
    private static final int MAX_BOARD_SIZE = 11;
    private static final int MAX_WALL_SLOTS = 10;

    private final Move[][] killerMoves = new Move[MAX_PLY][2];
    private final int[][][] pawnHistory = new int[MAX_PLAYERS][MAX_BOARD_SIZE][MAX_BOARD_SIZE];
    private final int[][][][] wallHistory = new int[MAX_PLAYERS][2][MAX_WALL_SLOTS][MAX_WALL_SLOTS];
    private final PathFinder pathFinder = new PathFinder();

    /**
     * Generates legal pawn moves plus only the legal walls near active pawns,
     * shortest paths, or existing walls — avoiding validating ~100 irrelevant corner walls per node.
     */
    public List<Move> generateCandidateMoves(GameState state, MoveValidator validator) {
        if (state == null || state.isTerminal()) {
            return List.of();
        }
        Player current = state.getCurrentPlayer();
        List<Position> pawnMoves = validator.getLegalPawnMoves(state, current.getId());
        List<Move> candidates = new ArrayList<>(pawnMoves.size() + 36);
        for (Position pos : pawnMoves) {
            candidates.add(Move.pawnMove(pos));
        }

        if (current.getWallsRemaining() > 0) {
            boolean[][] mask = buildRelevanceMask(state);
            List<Wall> walls = validator.getLegalWallsInMask(state, current.getId(), mask);
            for (Wall w : walls) {
                candidates.add(Move.wallPlacement(w));
            }
        }
        return candidates;
    }

    /**
     * Orders {@code moves} from most promising to least promising.
     */
    public List<Move> orderMoves(GameState state, List<Move> moves, Move pvMove, int ply) {
        if (moves.size() <= 1) {
            return new ArrayList<>(moves);
        }
        Player current = state.getCurrentPlayer();
        int boardSize = state.getBoard().getSize();
        List<Position> myPath = pathFinder.shortestPath(state, current.getId());
        Position bestStep = myPath.isEmpty() ? null : myPath.get(0);

        Player opp = findClosestOpponent(state, current);
        Position oppPos = opp != null ? opp.getPosition() : null;
        List<Position> oppFullPath = buildOpponentFullPath(state, opp);

        int count = moves.size();
        List<Move> ordered = new ArrayList<>(moves);
        double[] scores = new double[count];
        for (int i = 0; i < count; i++) {
            scores[i] = scoreMove(
                    ordered.get(i),
                    current.getId(),
                    boardSize,
                    pvMove,
                    ply,
                    bestStep,
                    oppPos,
                    oppFullPath);
        }

        // In-place insertion sort avoids Comparator and wrapper object allocations on every node.
        for (int i = 1; i < count; i++) {
            double keyScore = scores[i];
            Move keyMove = ordered.get(i);
            int j = i - 1;
            while (j >= 0 && scores[j] < keyScore) {
                scores[j + 1] = scores[j];
                ordered.set(j + 1, ordered.get(j));
                j--;
            }
            scores[j + 1] = keyScore;
            ordered.set(j + 1, keyMove);
        }
        return ordered;
    }

    private List<Position> buildOpponentFullPath(GameState state, Player opp) {
        if (opp == null) {
            return List.of();
        }
        List<Position> tail = pathFinder.shortestPath(state, opp.getId());
        List<Position> full = new ArrayList<>(tail.size() + 1);
        full.add(opp.getPosition());
        full.addAll(tail);
        return full;
    }

    private double scoreMove(
            Move move,
            PlayerId currentId,
            int boardSize,
            Move pvMove,
            int ply,
            Position bestStep,
            Position oppPos,
            List<Position> oppFullPath) {
        if (pvMove != null && pvMove.equals(move)) {
            return 1_000_000.0;
        }
        if (ply >= 0 && ply < MAX_PLY) {
            if (move.equals(killerMoves[ply][0])) {
                return 500_000.0;
            }
            if (move.equals(killerMoves[ply][1])) {
                return 450_000.0;
            }
        }
        int historyBonus = Math.min(50_000, getHistoryScore(currentId, move));

        if (move.isPawnMove()) {
            Position target = move.getTargetPosition();
            if (currentId.isGoal(target, boardSize)) {
                return 900_000.0;
            }
            double score = 100_000.0;
            if (target.equals(bestStep)) {
                score += 10_000.0;
            }
            score += goalProgressScore(currentId, target, boardSize) * 100.0 + historyBonus;
            return score;
        }

        // Wall placement: strongly prioritize walls that cut the opponent's active shortest path.
        Wall wall = move.getWall();
        double score = 10_000.0 + historyBonus;
        int cutBonus = opponentPathCutBonus(wall, oppFullPath);
        score += cutBonus;
        if (oppPos != null) {
            int dist = Math.abs(wall.row() - oppPos.row()) + Math.abs(wall.col() - oppPos.col());
            score -= dist * 400.0;
        }
        return score;
    }

    private int opponentPathCutBonus(Wall wall, List<Position> oppFullPath) {
        if (oppFullPath.size() < 2) {
            return 0;
        }
        int wr = wall.row();
        int wc = wall.col();
        boolean horiz = wall.orientation() == Orientation.HORIZONTAL;
        for (int i = 0; i < oppFullPath.size() - 1; i++) {
            Position a = oppFullPath.get(i);
            Position b = oppFullPath.get(i + 1);
            boolean cuts = horiz
                    ? (a.col() == b.col() && (a.col() == wc || a.col() == wc + 1) && Math.min(a.row(), b.row()) == wr)
                    : (a.row() == b.row() && (a.row() == wr || a.row() == wr + 1) && Math.min(a.col(), b.col()) == wc);
            if (cuts) {
                return (i == 0) ? 8_000 : 3_000;
            }
        }
        return 0;
    }

    /**
     * Filters an already-generated move list down to all pawn moves and tactical walls.
     */
    public List<Move> filterRelevantWalls(GameState state, List<Move> legalMoves) {
        boolean[][] mask = buildRelevanceMask(state);
        List<Move> filtered = new ArrayList<>();
        for (Move move : legalMoves) {
            if (move.isPawnMove()) {
                filtered.add(move);
                continue;
            }
            Wall w = move.getWall();
            if (w.row() >= 0 && w.row() < mask.length && w.col() >= 0 && w.col() < mask.length
                    && mask[w.row()][w.col()]) {
                filtered.add(move);
            }
        }
        return filtered.isEmpty() ? legalMoves : filtered;
    }

    /**
     * Marks wall anchor slots near active pawns, the next 3 shortest-path squares,
     * and only already-placed walls close to active play so search skips abandoned corners.
     */
    public boolean[][] buildRelevanceMask(GameState state) {
        int wallLimit = state.getBoard().getSize() - 1;
        if (state.getAllPlayers().size() > 2) {
            return buildFourPlayerRelevanceMask(state, wallLimit);
        }
        boolean[][] mask = new boolean[wallLimit][wallLimit];
        List<Position> hotSpots = new ArrayList<>(16);

        for (Player p : state.getAllPlayers()) {
            hotSpots.add(p.getPosition());
            markAround(mask, p.getPosition(), 1);
            List<Position> path = pathFinder.shortestPath(state, p.getId());
            int limit = Math.min(3, path.size());
            for (int i = 0; i < limit; i++) {
                Position step = path.get(i);
                hotSpots.add(step);
                markAround(mask, step, 1);
            }
        }
        markPlacedWallsNearHotSpots(state, mask, hotSpots, 3, false);
        return mask;
    }

    /**
     * Focuses 4-player wall candidates on the exact wall anchors bordering the active pawn,
     * the #1 leading threat (plus one co-threat once close), and nearby placed walls.
     */
    private boolean[][] buildFourPlayerRelevanceMask(GameState state, int wallLimit) {
        boolean[][] mask = new boolean[wallLimit][wallLimit];
        List<Position> hotSpots = new ArrayList<>(10);
        Player current = state.getCurrentPlayer();
        hotSpots.add(current.getPosition());
        markSquareEdges(mask, current.getPosition());

        List<Player> players = state.getAllPlayers();
        int playerCount = players.size();
        int currentIdx = state.getCurrentPlayerIndex();
        int[] oppPaths = new int[playerCount];

        int leaderIdx = -1;
        int minOppPath = Integer.MAX_VALUE;
        int bestTurnDelay = Integer.MAX_VALUE;
        for (int i = 0; i < playerCount; i++) {
            Player p = players.get(i);
            if (p.getId() == current.getId()) {
                continue;
            }
            int len = pathFinder.shortestPathLength(state, p.getId());
            oppPaths[i] = len;
            int turnDelay = (i - currentIdx + playerCount) % playerCount;
            if (len >= 0 && (len < minOppPath || (len == minOppPath && turnDelay < bestTurnDelay))) {
                minOppPath = len;
                bestTurnDelay = turnDelay;
                leaderIdx = i;
            }
        }

        if (leaderIdx >= 0) {
            markThreatSquares(state, mask, hotSpots, players.get(leaderIdx), 2);

            boolean markCoThreat = true;
            for (int i = 0; i < playerCount; i++) {
                Player p = players.get(i);
                int len = oppPaths[i];
                if (i == leaderIdx || p.getId() == current.getId() || len < 0) {
                    continue;
                }
                if (len <= 3) {
                    // Any opponent within 3 steps is an immediate danger and gets wall coverage.
                    markThreatSquares(state, mask, hotSpots, p, 2);
                } else if (markCoThreat && len <= 5 && len <= minOppPath + 1) {
                    markThreatSquares(state, mask, hotSpots, p, 1);
                    markCoThreat = false;
                }
            }
        }

        markPlacedWallsNearHotSpots(state, mask, hotSpots, 2, true);
        return mask;
    }

    private void markPlacedWallsNearHotSpots(
            GameState state,
            boolean[][] mask,
            List<Position> hotSpots,
            int maxDist,
            boolean exactBordersOnly) {
        for (Wall w : state.getBoard().getPlacedWalls()) {
            if (!isNearHotSpots(w, hotSpots, maxDist)) {
                continue;
            }
            Position a = PathFinder.positionOf(w.row(), w.col());
            Position b = w.orientation() == Orientation.HORIZONTAL
                    ? PathFinder.positionOf(w.row(), w.col() + 1)
                    : PathFinder.positionOf(w.row() + 1, w.col());
            if (exactBordersOnly) {
                markSquareEdges(mask, a);
                markSquareEdges(mask, b);
            } else {
                markAround(mask, a, 1);
                markAround(mask, b, 1);
            }
        }
    }

    private void markThreatSquares(
            GameState state,
            boolean[][] mask,
            List<Position> hotSpots,
            Player threat,
            int maxPathSteps) {
        hotSpots.add(threat.getPosition());
        markSquareEdges(mask, threat.getPosition());
        List<Position> path = pathFinder.shortestPath(state, threat.getId());
        int limit = Math.min(maxPathSteps, path.size());
        for (int k = 0; k < limit; k++) {
            Position step = path.get(k);
            hotSpots.add(step);
            markSquareEdges(mask, step);
        }
    }

    /**
     * Marks only the 4 wall anchor slots that directly touch {@code pos}'s borders.
     */
    private void markSquareEdges(boolean[][] mask, Position pos) {
        int limit = mask.length;
        int minR = Math.max(0, pos.row() - 1);
        int maxR = Math.min(limit - 1, pos.row());
        int minC = Math.max(0, pos.col() - 1);
        int maxC = Math.min(limit - 1, pos.col());
        for (int r = minR; r <= maxR; r++) {
            for (int c = minC; c <= maxC; c++) {
                mask[r][c] = true;
            }
        }
    }

    private boolean isNearHotSpots(Wall wall, List<Position> hotSpots, int maxDist) {
        for (Position spot : hotSpots) {
            int dist = Math.abs(wall.row() - spot.row()) + Math.abs(wall.col() - spot.col());
            if (dist <= maxDist) {
                return true;
            }
        }
        return false;
    }

    private void markAround(boolean[][] mask, Position center, int radius) {
        int limit = mask.length;
        int minR = Math.max(0, center.row() - radius);
        int maxR = Math.min(limit - 1, center.row() + radius);
        int minC = Math.max(0, center.col() - radius);
        int maxC = Math.min(limit - 1, center.col() + radius);
        for (int r = minR; r <= maxR; r++) {
            for (int c = minC; c <= maxC; c++) {
                mask[r][c] = true;
            }
        }
    }

    /**
     * Trims unlikely opponent replies at deep 4-player plies so HardAI looks ahead
     * across full 4-player rounds instead of wasting nodes on three-against-one wall spam.
     */
    public List<Move> filterFourPlayerOpponentMoves(
            GameState state,
            List<Move> orderedMoves,
            PlayerId maximizingPlayer,
            int ply) {
        if (orderedMoves.size() <= 4) {
            return orderedMoves;
        }
        int wallLimit = switch (ply) {
            case 1 -> 6;
            case 2 -> 3;
            case 3, 4 -> 2;
            default -> 0;
        };
        int boardSize = state.getBoard().getSize();
        PlayerId activeId = state.getCurrentPlayer().getId();
        List<Move> filtered = new ArrayList<>(3 + wallLimit);
        int pawnKept = 0;
        int wallKept = 0;

        for (Move move : orderedMoves) {
            if (move.isPawnMove()) {
                if (activeId.isGoal(move.getTargetPosition(), boardSize) || pawnKept < 3) {
                    filtered.add(move);
                    pawnKept++;
                }
            } else if (wallKept < wallLimit) {
                filtered.add(move);
                wallKept++;
            }
        }
        return filtered.isEmpty() ? List.of(orderedMoves.get(0)) : filtered;
    }

    /**
     * Records a move that caused a beta/alpha cutoff at {@code ply} for killer and history heuristics.
     */
    public void recordCutoff(PlayerId playerId, int ply, int depth, Move move) {
        recordKillerMove(ply, move);
        if (playerId == null || move == null || depth <= 0) {
            return;
        }
        int pIdx = playerId.index();
        int bonus = depth * depth;
        if (move.isPawnMove()) {
            Position target = move.getTargetPosition();
            if (target.row() < MAX_BOARD_SIZE && target.col() < MAX_BOARD_SIZE) {
                pawnHistory[pIdx][target.row()][target.col()] =
                        Math.min(1_000_000, pawnHistory[pIdx][target.row()][target.col()] + bonus);
            }
        } else {
            Wall wall = move.getWall();
            int oIdx = wall.orientation() == Orientation.HORIZONTAL ? 0 : 1;
            if (wall.row() < MAX_WALL_SLOTS && wall.col() < MAX_WALL_SLOTS) {
                wallHistory[pIdx][oIdx][wall.row()][wall.col()] =
                        Math.min(1_000_000, wallHistory[pIdx][oIdx][wall.row()][wall.col()] + bonus);
            }
        }
    }

    public boolean isKillerMove(int ply, Move move) {
        if (ply < 0 || ply >= MAX_PLY || move == null) {
            return false;
        }
        return move.equals(killerMoves[ply][0]) || move.equals(killerMoves[ply][1]);
    }

    private int getHistoryScore(PlayerId playerId, Move move) {
        if (playerId == null || move == null) {
            return 0;
        }
        int pIdx = playerId.index();
        if (move.isPawnMove()) {
            Position target = move.getTargetPosition();
            if (target.row() < MAX_BOARD_SIZE && target.col() < MAX_BOARD_SIZE) {
                return pawnHistory[pIdx][target.row()][target.col()];
            }
            return 0;
        }
        Wall wall = move.getWall();
        int oIdx = wall.orientation() == Orientation.HORIZONTAL ? 0 : 1;
        if (wall.row() < MAX_WALL_SLOTS && wall.col() < MAX_WALL_SLOTS) {
            return wallHistory[pIdx][oIdx][wall.row()][wall.col()];
        }
        return 0;
    }

    /**
     * Records a move that caused a beta cutoff at {@code ply} for the killer-move heuristic.
     */
    public void recordKillerMove(int ply, Move move) {
        if (ply < 0 || ply >= MAX_PLY || move == null) {
            return;
        }
        if (!move.equals(killerMoves[ply][0])) {
            killerMoves[ply][1] = killerMoves[ply][0];
            killerMoves[ply][0] = move;
        }
    }

    public void clearKillers() {
        for (int i = 0; i < MAX_PLY; i++) {
            killerMoves[i][0] = null;
            killerMoves[i][1] = null;
        }
        for (int p = 0; p < MAX_PLAYERS; p++) {
            for (int r = 0; r < MAX_BOARD_SIZE; r++) {
                Arrays.fill(pawnHistory[p][r], 0);
            }
            for (int o = 0; o < 2; o++) {
                for (int r = 0; r < MAX_WALL_SLOTS; r++) {
                    Arrays.fill(wallHistory[p][o][r], 0);
                }
            }
        }
    }

    private Player findClosestOpponent(GameState state, Player current) {
        if (state.getAllPlayers().size() == 2) {
            return state.getOpponent(current.getId());
        }
        Player best = null;
        int bestPath = Integer.MAX_VALUE;
        int bestDist = Integer.MAX_VALUE;
        for (Player p : state.getAllPlayers()) {
            if (p.getId() == current.getId()) {
                continue;
            }
            int path = pathFinder.shortestPathLength(state, p.getId());
            if (path < 0) {
                path = Integer.MAX_VALUE;
            }
            int d = p.getPosition().manhattanDistance(current.getPosition());
            if (path < bestPath || (path == bestPath && d < bestDist)) {
                bestPath = path;
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    private int goalProgressScore(PlayerId id, Position pos, int boardSize) {
        return switch (id) {
            case P1 -> (boardSize - 1) - pos.row();
            case P2 -> pos.row();
            case P3 -> pos.col();
            case P4 -> (boardSize - 1) - pos.col();
        };
    }
}
