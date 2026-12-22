package com.quoridor.experiments;

import com.quoridor.ai.AIPlayer;
import com.quoridor.ai.GreedyAI;
import com.quoridor.ai.HardAI;
import com.quoridor.ai.MinimaxAI;
import com.quoridor.ai.RandomAI;
import com.quoridor.ai.SearchStats;
import com.quoridor.ai.TimeBudget;
import com.quoridor.ai.advanced.MctsAI;
import com.quoridor.ai.eval.EvaluationWeights;
import com.quoridor.ai.eval.HeuristicEvaluator;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import com.quoridor.rules.MoveValidator;
import com.quoridor.rules.PathFinder;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.IntFunction;

/**
 * Automated AI benchmark suite: Alpha-Beta pruning comparison, Iterative Deepening depth,
 * heuristic weight sensitivity, and Bonus AI comparison (TT/Ordering/Book &amp; MCTS).
 * @author Mark
 */
public class Benchmarks {

    public static final int MIN_POSITIONS = 20;
    private static final String WEIGHT_POS_DESC =
            "9x9 | P1=(4,4) [9 walls] | P2=(6,0) [9 walls] | Walls=[V(6,1), V(4,1)] | P1 to move | Minimax depth=2";

    /** Generates diverse opening/midgame 9x9 positions (70% Greedy, 30% Random) deterministically. */
    private List<GameState> generateSamplePositions(int count) {
        List<GameState> positions = new ArrayList<>(count);
        Random picker = new Random(12345L);
        RandomAI randomAI = new RandomAI(12345L);
        GreedyAI greedyAI = new GreedyAI();
        int[] targetPlies = {4, 8, 12, 16, 20};
        for (int i = 0; positions.size() < count; i++) {
            int plies = targetPlies[i % targetPlies.length];
            GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
            for (int p = 0; p < plies && !state.isTerminal(); p++) {
                Move m = (picker.nextDouble() < 0.70) ? greedyAI.chooseMove(state.copy()) : randomAI.chooseMove(state.copy());
                state.applyMove(m);
            }
            if (!state.isTerminal()) positions.add(state);
        }
        return positions;
    }

    /** Compares plain Minimax vs fixed-depth Alpha-Beta at identical depth on {@code positionCount} positions. */
    public void runPruning(int depth, int positionCount, CsvExporter exporter) {
        List<GameState> positions = generateSamplePositions(positionCount);
        HeuristicEvaluator evaluator = new HeuristicEvaluator();
        MinimaxAI plainMinimax = new MinimaxAI(depth, evaluator, new MoveValidator());
        HardAI alphaBeta = HardAI.fixedDepthAlphaBeta(depth, evaluator);
        List<String[]> rows = new ArrayList<>();
        long totalMm = 0, totalAb = 0;
        for (int i = 0; i < positions.size(); i++) {
            GameState pos = positions.get(i);
            plainMinimax.chooseMove(pos.copy());
            long mmNodes = plainMinimax.getLastSearchStats().nodesVisited(), mmMs = plainMinimax.getLastSearchStats().timeElapsedMs();
            alphaBeta.chooseMove(pos.copy());
            long abNodes = alphaBeta.getLastSearchStats().nodesVisited(), abMs = alphaBeta.getLastSearchStats().timeElapsedMs();
            double pct = mmNodes == 0 ? 0.0 : 100.0 * (mmNodes - abNodes) / mmNodes;
            totalMm += mmNodes;
            totalAb += abNodes;
            rows.add(new String[]{String.valueOf(i + 1), String.valueOf(pos.getTurnCount()), String.valueOf(mmNodes),
                    String.valueOf(mmMs), String.valueOf(abNodes), String.valueOf(abMs), String.format("%.2f%%", pct)});
        }
        double avgMm = (double) totalMm / positions.size(), avgAb = (double) totalAb / positions.size();
        double saved = avgMm == 0 ? 0.0 : 100.0 * (avgMm - avgAb) / avgMm;
        rows.add(new String[]{"AVERAGE", "-", String.format("%.1f", avgMm), "-", String.format("%.1f", avgAb), "-", String.format("%.2f%%", saved)});
        System.out.printf("Pruning Benchmark (depth=%d, positions=%d): Minimax avg=%.1f nodes, AlphaBeta avg=%.1f nodes (%.2f%% saved)%n",
                depth, positions.size(), avgMm, avgAb, saved);
        exporter.export("pruning_comparison.csv",
                new String[]{"Position", "Turn", "Minimax_Nodes", "Minimax_Ms", "AlphaBeta_Nodes", "AlphaBeta_Ms", "Node_Reduction"}, rows);
    }

    /** Measures avg/min/max depth and real max move time of {@link HardAI} inside the 2000ms budget. */
    public void runDepth(int positionCount, CsvExporter exporter) {
        List<GameState> positions = generateSamplePositions(positionCount);
        HardAI hardAI = new HardAI();
        List<String[]> rows = new ArrayList<>();
        int sumDepth = 0, minDepth = Integer.MAX_VALUE, maxDepth = 0;
        long sumNodes = 0, maxTimeMs = 0;
        for (int i = 0; i < positions.size(); i++) {
            GameState pos = positions.get(i);
            long start = System.nanoTime();
            hardAI.chooseMove(pos.copy());
            long wallMs = (System.nanoTime() - start) / 1_000_000L;
            SearchStats stats = hardAI.getLastSearchStats();
            int depth = stats.depthReached();
            long elapsedMs = Math.max(stats.timeElapsedMs(), wallMs);
            sumDepth += depth;
            minDepth = Math.min(minDepth, depth);
            maxDepth = Math.max(maxDepth, depth);
            sumNodes += stats.nodesVisited();
            maxTimeMs = Math.max(maxTimeMs, elapsedMs);
            rows.add(new String[]{String.valueOf(i + 1), String.valueOf(pos.getTurnCount()),
                    String.valueOf(depth), String.valueOf(stats.nodesVisited()), String.valueOf(elapsedMs)});
        }
        double avgDepth = (double) sumDepth / positions.size(), avgNodes = (double) sumNodes / positions.size();
        rows.add(new String[]{"SUMMARY", "-", String.format("avg=%.2f (min=%d, max=%d)", avgDepth, minDepth, maxDepth),
                String.format("%.1f", avgNodes), String.format("max=%dms (<=2000)", maxTimeMs)});
        System.out.printf("Depth Benchmark (positions=%d): avgDepth=%.2f, min=%d, max=%d, avgNodes=%.1f, maxTime=%dms%n",
                positions.size(), avgDepth, minDepth, maxDepth, avgNodes, maxTimeMs);
        exporter.export("iterative_deepening_depth.csv",
                new String[]{"Position", "Turn", "Depth_Reached", "Nodes_Visited", "Time_Ms"}, rows);
    }

    /** Demonstrates that changing heuristic weights flips the AI's move on a fixed mid-game position. */
    public void runWeightSensitivity(CsvExporter exporter) {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        state.getPlayer(PlayerId.P1).moveTo(new Position(4, 4));
        state.getPlayer(PlayerId.P2).moveTo(new Position(6, 0));
        state.getBoard().placeWall(new Wall(6, 1, Orientation.VERTICAL));
        state.getBoard().placeWall(new Wall(4, 1, Orientation.VERTICAL));
        state.getPlayer(PlayerId.P1).decrementWalls();
        state.getPlayer(PlayerId.P2).decrementWalls();

        PathFinder pf = new PathFinder();
        MoveValidator mv = new MoveValidator(pf);
        HeuristicEvaluator evalA = new HeuristicEvaluator(new EvaluationWeights(15.0, 1.0, 0.5, 1.0, 1.5), pf, mv);
        HeuristicEvaluator evalB = new HeuristicEvaluator(new EvaluationWeights(1.0, 20.0, 0.5, 1.0, 1.5), pf, mv);
        Move moveA = new MinimaxAI(2, evalA, mv).chooseMove(state.copy());
        Move moveB = new MinimaxAI(2, evalB, mv).chooseMove(state.copy());
        String explainA = evalA.explainEvaluation(state.copy().applyMove(moveA), PlayerId.P1);
        String explainB = evalB.explainEvaluation(state.copy().applyMove(moveB), PlayerId.P1);

        System.out.println("Weight Sensitivity Experiment:\n  Position: " + WEIGHT_POS_DESC);
        System.out.println("  Preset A (path=15, wall=1) chose: " + moveA + " | " + explainA);
        System.out.println("  Preset B (path=1, wall=20) chose: " + moveB + " | " + explainB);
        exporter.export("weight_sensitivity.csv",
                new String[]{"Preset", "BoardPosition", "PathWeight", "WallWeight", "ChosenMove", "EvaluationBreakdown"},
                List.of(new String[]{"Aggressive_Blocking", WEIGHT_POS_DESC, "15.0", "1.0", moveA.toString(), explainA},
                        new String[]{"Wall_Conserving", WEIGHT_POS_DESC, "1.0", "20.0", moveB.toString(), explainB}));
    }

    /** Compares plain Alpha-Beta against {@code HardAI+Bonus} and {@link MctsAI}. */
    public void runBonus(int gamesPerMatchup, CsvExporter exporter, int threads) {
        MatchSimulator sim = new MatchSimulator();
        int workerThreads = Math.max(1, threads);
        IntFunction<AIPlayer> plain = idx -> new HardAI(TimeBudget.DEFAULT_HARD_AI_LIMIT_MS, 20,
                new HeuristicEvaluator(), new MoveValidator(), false, false, false, true);
        List<String[]> rows = List.of(
                runBonusPair(sim, plain, idx -> HardAI.withBonusOptimizations(), gamesPerMatchup, workerThreads),
                runBonusPair(sim, plain, idx -> new MctsAI(), gamesPerMatchup, workerThreads));
        exporter.export("bonus_ai_comparison.csv", new String[]{
                "Agent_A", "Agent_B", "Games", "Agent_A_Wins", "Agent_B_Wins", "Draws", "Agent_A_WinRate",
                "Agent_B_WinRate", "Agent_A_AvgDepth", "Agent_B_AvgDepth", "Avg_Plies", "Agent_A_MaxMoveMs", "Agent_B_MaxMoveMs"
        }, rows);
    }

    private String[] runBonusPair(MatchSimulator sim, IntFunction<AIPlayer> factoryA, IntFunction<AIPlayer> factoryB, int games, int threads) {
        String nameA = factoryA.apply(0).getName(), nameB = factoryB.apply(0).getName();
        MatchSimulator.SeriesSummary s = MatchSimulator.summarizeSeries(nameA, nameB,
                sim.runAlternatingSeriesParallel(factoryA, factoryB, games, threads));
        System.out.printf("Bonus Matchup %s vs %s (%d games, alternating sides: %d/%d as P1): %d - %d (draws=%d, avgDepth=%.2f vs %.2f, maxMove=%dms vs %dms; note: MCTS depth is UCT tree depth)%n",
                nameA, nameB, games, s.aAsP1(), s.bAsP1(), s.aWins(), s.bWins(), s.draws(), s.aAvgDepth(), s.bAvgDepth(), s.aMaxMs(), s.bMaxMs());
        return new String[]{nameA, nameB, String.valueOf(games), String.valueOf(s.aWins()), String.valueOf(s.bWins()),
                String.valueOf(s.draws()), String.format("%.1f%%", 100.0 * s.aWins() / games), String.format("%.1f%%", 100.0 * s.bWins() / games),
                String.format("%.2f", s.aAvgDepth()), String.format("%.2f", s.bAvgDepth()), String.format("%.1f", s.avgPlies()),
                String.valueOf(s.aMaxMs()), String.valueOf(s.bMaxMs())};
    }
}
