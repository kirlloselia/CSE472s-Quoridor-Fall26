package com.quoridor.experiments;

import com.quoridor.ai.AIPlayer;
import com.quoridor.ai.GreedyAI;
import com.quoridor.ai.HardAI;
import com.quoridor.ai.MinimaxAI;
import com.quoridor.ai.RandomAI;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * CLI entry point for running AI evaluation experiments ({@code mvn compile exec:java "-Dexec.args=all"}).
 * @author Mark
 */
public final class ExperimentRunner {

    private static final int DEFAULT_TOURNAMENT_GAMES = 50;
    private static final int DEFAULT_BONUS_GAMES = 10;
    private static final long RANDOM_BASE_SEED = 42L;
    private static final String THREADS_PROPERTY = "quoridor.threads";

    private ExperimentRunner() {}

    /** Resolves worker threads from CLI override, {@code -Dquoridor.threads=N}, or ~75% host cores. */
    public static int resolveWorkerThreads(Integer cliOverride) {
        if (cliOverride != null && cliOverride >= 1) return cliOverride;
        Integer fromProp = parsePositiveInt(System.getProperty(THREADS_PROPERTY));
        if (fromProp != null) return fromProp;
        int cores = Runtime.getRuntime().availableProcessors();
        return (cores <= 1) ? 1 : Math.max(1, Math.min(cores - 1, (int) Math.round(cores * 0.75)));
    }

    public static void main(String[] args) {
        List<String> positional = new ArrayList<>();
        Integer cliThreads = null;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.startsWith("--threads=")) cliThreads = parsePositiveInt(arg.substring("--threads=".length()));
            else if ("--threads".equals(arg) && i + 1 < args.length) cliThreads = parsePositiveInt(args[++i]);
            else positional.add(arg);
        }
        String mode = positional.isEmpty() ? "all" : positional.get(0).toLowerCase();
        Integer parsedBonus = positional.size() > 1 ? parsePositiveInt(positional.get(1)) : null;
        int bonusGames = parsedBonus != null ? Math.max(2, parsedBonus) : DEFAULT_BONUS_GAMES;
        int threads = resolveWorkerThreads(cliThreads);
        CsvExporter exporter = new CsvExporter();
        Benchmarks benchmarks = new Benchmarks();

        System.out.printf("CSE472s Quoridor AI Experiment Runner | mode=%s | games=%d (alternating sides) | plyCap=%d (draw) | threads=%d (host=%d logical cores) | randomBaseSeed=%d | positionSeed=12345%n",
                mode, DEFAULT_TOURNAMENT_GAMES, MatchSimulator.DEFAULT_MAX_PLIES, threads, Runtime.getRuntime().availableProcessors(), RANDOM_BASE_SEED);
        boolean all = "all".equals(mode);
        if (!all && !List.of("winrates", "pruning", "depth", "weights", "bonus").contains(mode)) {
            System.err.println("Unknown mode '" + mode + "'. Valid options: all, winrates, pruning, depth, weights, bonus [bonusGames] [--threads=N]");
            return;
        }
        if (all || "winrates".equals(mode)) runWinRates(exporter, threads);
        if (all || "pruning".equals(mode)) benchmarks.runPruning(3, Benchmarks.MIN_POSITIONS, exporter);
        if (all || "depth".equals(mode)) benchmarks.runDepth(20, exporter);
        if (all || "weights".equals(mode)) benchmarks.runWeightSensitivity(exporter);
        if (all || "bonus".equals(mode)) benchmarks.runBonus(bonusGames, exporter, threads);
    }

    private static Integer parsePositiveInt(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            int val = Integer.parseInt(raw.trim());
            return val >= 1 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void runWinRates(CsvExporter exporter, int threads) {
        MatchSimulator sim = new MatchSimulator();
        IntFunction<AIPlayer> random = i -> new RandomAI(RANDOM_BASE_SEED + i), greedy = i -> new GreedyAI();
        IntFunction<AIPlayer> medium = i -> new MinimaxAI(), hard = i -> new HardAI();
        String[] rm = evaluateMatchup(sim, random, medium, DEFAULT_TOURNAMENT_GAMES, threads);
        String[] gm = evaluateMatchup(sim, greedy, medium, DEFAULT_TOURNAMENT_GAMES, threads);
        String[] hardVsRandom = evaluateMatchup(sim, random, hard, DEFAULT_TOURNAMENT_GAMES, threads);
        String[] hardVsGreedy = evaluateMatchup(sim, greedy, hard, DEFAULT_TOURNAMENT_GAMES, threads);
        String[] mh = evaluateMatchup(sim, medium, hard, DEFAULT_TOURNAMENT_GAMES, threads);
        List<String[]> rows = List.of(rm, gm, hardVsRandom, hardVsGreedy, mh);
        exporter.export("win_rates.csv", new String[]{
                "Agent_A", "Agent_B", "Games", "Agent_A_Wins", "Agent_B_Wins", "Draws",
                "Agent_A_WinRate", "Agent_B_WinRate", "Avg_Plies", "Agent_A_MaxMoveMs", "Agent_B_MaxMoveMs"
        }, rows);
        double hrPct = Double.parseDouble(hardVsRandom[7].replace("%", ""));
        double hgPct = Double.parseDouble(hardVsGreedy[7].replace("%", ""));
        exporter.export("strength_targets.csv",
                new String[]{"Target_Matchup", "Target_WinRate", "Actual_WinRate", "Hard_MaxMoveMs", "Status"},
                List.of(new String[]{"Hard vs Random (50 games)", "90.0%", hardVsRandom[7], hardVsRandom[10], hrPct >= 90.0 ? "PASS" : "MISS"},
                        new String[]{"Hard vs Greedy (50 games)", "70.0%", hardVsGreedy[7], hardVsGreedy[10], hgPct >= 70.0 ? "PASS" : "MISS"}));
    }

    private static String[] evaluateMatchup(MatchSimulator sim, IntFunction<AIPlayer> factoryA, IntFunction<AIPlayer> factoryB, int games, int threads) {
        String nameA = factoryA.apply(0).getName(), nameB = factoryB.apply(0).getName();
        MatchSimulator.SeriesSummary s = MatchSimulator.summarizeSeries(nameA, nameB,
                sim.runAlternatingSeriesParallel(factoryA, factoryB, games, threads));
        System.out.printf("WinRate %s vs %s (%d games, alternating sides: %d/%d as P1): %s=%.1f%% (maxMove=%dms), %s=%.1f%% (maxMove=%dms), draws=%d, avgPlies=%.1f%n",
                nameA, nameB, games, s.aAsP1(), s.bAsP1(), nameA, 100.0 * s.aWins() / games, s.aMaxMs(), nameB, 100.0 * s.bWins() / games, s.bMaxMs(), s.draws(), s.avgPlies());
        return new String[]{nameA, nameB, String.valueOf(games), String.valueOf(s.aWins()), String.valueOf(s.bWins()),
                String.valueOf(s.draws()), String.format("%.1f%%", 100.0 * s.aWins() / games), String.format("%.1f%%", 100.0 * s.bWins() / games),
                String.format("%.1f", s.avgPlies()), String.valueOf(s.aMaxMs()), String.valueOf(s.bMaxMs())};
    }
}
