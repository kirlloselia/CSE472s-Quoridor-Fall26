package com.quoridor.ai.eval;

import com.quoridor.model.GameState;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Hand-designed heuristic evaluation function combining shortest-path differential,
 * remaining wall differential, diminishing wall reserve, endgame urgency,
 * pawn mobility, goal progress, and jump opportunity.
 * @author George
 */
public class HeuristicEvaluator implements EvaluationFunction {

    public static final double WIN_SCORE = 100_000.0;

    // Endgame urgency bonus: 1/(path+1) makes a 2-step race much more urgent than 8 steps.
    private static final double URGENCY_WEIGHT = 18.0;
    // Diminishing wall reserve: sqrt(walls) makes burning your last few walls much costlier
    // than spending a wall when you still hold 9 or 10.
    private static final double WALL_RESERVE_WEIGHT = 8.0;
    // Diminishing returns above +6 steps keeps the AI from spending its final walls
    // just to extend an already-beaten opponent instead of racing home.
    private static final double PATH_LEAD_SOFT_CAP = 6.0;
    private static final double PATH_LEAD_TAIL_SCALE = 0.35;
    // Small tempo edge in tight endgame races (path <= 4) without breaking opening symmetry.
    private static final double ENDGAME_TEMPO_BONUS = 5.0;

    private final EvaluationWeights weights;
    private final PathFinder pathFinder;
    private final MoveValidator moveValidator;

    public HeuristicEvaluator() {
        this(EvaluationWeights.defaults(), new PathFinder(), new MoveValidator());
    }

    public HeuristicEvaluator(EvaluationWeights weights, PathFinder pathFinder, MoveValidator moveValidator) {
        this.weights = Objects.requireNonNull(weights, "weights must not be null");
        this.pathFinder = Objects.requireNonNull(pathFinder, "pathFinder must not be null");
        this.moveValidator = Objects.requireNonNull(moveValidator, "moveValidator must not be null");
    }

    public EvaluationWeights getWeights() {
        return weights;
    }

    @Override
    public double evaluate(GameState state, PlayerId maximizingPlayer) {
        if (state.isTerminal()) {
            // Subtract/add turnCount so the AI prefers faster wins and delays losses.
            return state.getWinner() == maximizingPlayer
                    ? WIN_SCORE - state.getTurnCount()
                    : -WIN_SCORE + state.getTurnCount();
        }
        Features f = extractFeatures(state, maximizingPlayer);
        return scoreFeatures(f);
    }

    /**
     * Returns a human-readable breakdown of every feature contribution for analysis.
     */
    public String explainEvaluation(GameState state, PlayerId maximizingPlayer) {
        if (state.isTerminal()) {
            return String.format("Terminal(winner=%s, score=%.2f)",
                    state.getWinner(), evaluate(state, maximizingPlayer));
        }
        Features f = extractFeatures(state, maximizingPlayer);
        double total = scoreFeatures(f);
        return String.format(
                "Total=%.2f | pathDiff=%.1f*%.2f=%.2f | wallDiff=%.1f*%.2f=%.2f | "
                        + "wallReserve=%.2f | urgency=%.2f | tempo=%.2f | mobilityDiff=%.1f*%.2f=%.2f | "
                        + "progressDiff=%.1f*%.2f=%.2f | jumpBonus=%.1f*%.2f=%.2f",
                total,
                f.pathDiff, weights.pathDiffWeight(), f.pathDiff * weights.pathDiffWeight(),
                f.wallDiff, weights.wallDiffWeight(), f.wallDiff * weights.wallDiffWeight(),
                f.wallReserveDiff,
                f.urgencyDiff,
                f.tempo,
                f.mobilityDiff, weights.mobilityWeight(), f.mobilityDiff * weights.mobilityWeight(),
                f.progressDiff, weights.progressWeight(), f.progressDiff * weights.progressWeight(),
                f.jumpBonus, weights.jumpBonusWeight(), f.jumpBonus * weights.jumpBonusWeight());
    }

    private double scoreFeatures(Features f) {
        return f.pathDiff * weights.pathDiffWeight()
                + f.wallDiff * weights.wallDiffWeight()
                + f.wallReserveDiff
                + f.urgencyDiff
                + f.tempo
                + f.mobilityDiff * weights.mobilityWeight()
                + f.progressDiff * weights.progressWeight()
                + f.jumpBonus * weights.jumpBonusWeight();
    }

    private Features extractFeatures(GameState state, PlayerId maximizingPlayer) {
        int boardSize = state.getBoard().getSize();
        Player me = state.getPlayer(maximizingPlayer);
        int myPath = pathFinder.shortestPathLength(state, maximizingPlayer);
        if (myPath < 0) {
            myPath = boardSize * boardSize;
        }
        int myWalls = me.getWallsRemaining();
        int myMobility = moveValidator.countLegalPawnMoves(state, maximizingPlayer);
        int myProgress = goalProgress(maximizingPlayer, me.getPosition(), boardSize);

        List<Player> players = state.getAllPlayers();
        if (players.size() > 2) {
            return extractFourPlayerFeatures(
                    state, maximizingPlayer, boardSize, me, myPath, myWalls, myMobility, myProgress, players);
        }

        // Compare against the single opponent in 2-player mode.
        int minOppPath = Integer.MAX_VALUE;
        int bestOppWalls = 0;
        int bestOppMobility = 0;
        int bestOppProgress = 0;
        double jumpBonus = 0.0;

        for (Player other : state.getAllPlayers()) {
            if (other.getId() == maximizingPlayer) {
                continue;
            }
            int oppPath = pathFinder.shortestPathLength(state, other.getId());
            if (oppPath < 0) {
                oppPath = boardSize * boardSize;
            }
            if (oppPath < minOppPath) {
                minOppPath = oppPath;
                bestOppWalls = other.getWallsRemaining();
                bestOppMobility = moveValidator.countLegalPawnMoves(state, other.getId());
                bestOppProgress = goalProgress(other.getId(), other.getPosition(), boardSize);
            }
            if (me.getPosition().manhattanDistance(other.getPosition()) == 1) {
                if (state.getCurrentPlayer().getId() == maximizingPlayer) {
                    jumpBonus += 1.0;
                } else {
                    jumpBonus -= 1.0;
                }
            }
        }

        double effectivePathDiff = dampenPathDiff(minOppPath - myPath);
        double urgencyDiff = URGENCY_WEIGHT / (myPath + 1.0) - URGENCY_WEIGHT / (minOppPath + 1.0);
        double wallReserveDiff = WALL_RESERVE_WEIGHT * (Math.sqrt(myWalls) - Math.sqrt(bestOppWalls));
        double tempo = 0.0;
        if (Math.min(myPath, minOppPath) <= 4) {
            tempo = (state.getCurrentPlayer().getId() == maximizingPlayer)
                    ? ENDGAME_TEMPO_BONUS
                    : -ENDGAME_TEMPO_BONUS;
        }

        return new Features(
                effectivePathDiff, // Positive when we are closer to our goal than the leading opponent
                myWalls - bestOppWalls,
                wallReserveDiff,
                urgencyDiff,
                tempo,
                myMobility - bestOppMobility,
                myProgress - bestOppProgress,
                jumpBonus);
    }

    /**
     * Multi-opponent 4-player evaluation: weights all three rivals (65% leader, 25% second, 10% third)
     * so blocking a tied leader scores real points, compares against average remaining walls,
     * and triggers an urgent penalty when any rival is 1-2 steps from winning.
     */
    private Features extractFourPlayerFeatures(
            GameState state,
            PlayerId maximizingPlayer,
            int boardSize,
            Player me,
            int myPath,
            int myWalls,
            int myMobility,
            int myProgress,
            List<Player> players) {
        int oppCount = players.size() - 1;
        int[] oppPaths = new int[oppCount];
        int oppIdx = 0;
        int minOppPath = Integer.MAX_VALUE;
        double oppWallsSum = 0.0;
        double oppSqrtWallsSum = 0.0;
        int bestOppMobility = 0;
        int bestOppProgress = 0;
        double jumpBonus = 0.0;

        for (Player other : players) {
            if (other.getId() == maximizingPlayer) {
                continue;
            }
            int oppPath = pathFinder.shortestPathLength(state, other.getId());
            if (oppPath < 0) {
                oppPath = boardSize * boardSize;
            }
            oppPaths[oppIdx++] = oppPath;
            oppWallsSum += other.getWallsRemaining();
            oppSqrtWallsSum += Math.sqrt(other.getWallsRemaining());

            if (oppPath < minOppPath) {
                minOppPath = oppPath;
                bestOppMobility = moveValidator.countLegalPawnMoves(state, other.getId());
                bestOppProgress = goalProgress(other.getId(), other.getPosition(), boardSize);
            }
            if (me.getPosition().manhattanDistance(other.getPosition()) == 1) {
                jumpBonus += (state.getCurrentPlayer().getId() == maximizingPlayer) ? 1.0 : -1.0;
            }
        }

        Arrays.sort(oppPaths);
        double p1 = oppPaths[0];
        double p2 = oppCount > 1 ? oppPaths[1] : p1;
        double p3 = oppCount > 2 ? oppPaths[2] : p2;

        double weightedOppPath = 0.65 * p1 + 0.25 * p2 + 0.10 * p3;
        double effectivePathDiff = dampenPathDiff(weightedOppPath - myPath);

        double oppUrgency = URGENCY_WEIGHT * (0.65 / (p1 + 1.0) + 0.25 / (p2 + 1.0) + 0.10 / (p3 + 1.0));
        double urgencyDiff = URGENCY_WEIGHT / (myPath + 1.0) - oppUrgency;
        // Emergency crisis signal so the AI stops 1-2 move winning races instead of racing to 2nd place.
        if (p1 == 1 && myPath > 1) {
            urgencyDiff -= 45.0;
        } else if (myPath == 1 && p1 > 1) {
            urgencyDiff += 45.0;
        } else if (p1 == 2 && myPath > 2) {
            urgencyDiff -= 12.0;
        } else if (myPath == 2 && p1 > 2) {
            urgencyDiff += 12.0;
        }

        double avgOppWalls = oppWallsSum / oppCount;
        double wallReserveDiff = WALL_RESERVE_WEIGHT * (Math.sqrt(myWalls) - oppSqrtWallsSum / oppCount);
        double tempo = 0.0;
        if (Math.min(myPath, minOppPath) <= 4) {
            tempo = (state.getCurrentPlayer().getId() == maximizingPlayer)
                    ? ENDGAME_TEMPO_BONUS
                    : -ENDGAME_TEMPO_BONUS;
        }

        return new Features(
                effectivePathDiff,
                myWalls - avgOppWalls,
                wallReserveDiff,
                urgencyDiff,
                tempo,
                myMobility - bestOppMobility,
                myProgress - bestOppProgress,
                jumpBonus);
    }

    private static double dampenPathDiff(double rawPathDiff) {
        double abs = Math.abs(rawPathDiff);
        if (abs <= PATH_LEAD_SOFT_CAP) {
            return rawPathDiff;
        }
        return Math.copySign(PATH_LEAD_SOFT_CAP + (abs - PATH_LEAD_SOFT_CAP) * PATH_LEAD_TAIL_SCALE, rawPathDiff);
    }

    private int goalProgress(PlayerId id, Position pos, int boardSize) {
        return switch (id) {
            case P1 -> (boardSize - 1) - pos.row();
            case P2 -> pos.row();
            case P3 -> pos.col();
            case P4 -> (boardSize - 1) - pos.col();
        };
    }

    private record Features(
            double pathDiff,
            double wallDiff,
            double wallReserveDiff,
            double urgencyDiff,
            double tempo,
            double mobilityDiff,
            double progressDiff,
            double jumpBonus) {
    }
}
