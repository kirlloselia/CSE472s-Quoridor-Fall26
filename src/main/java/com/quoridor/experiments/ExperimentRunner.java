package com.quoridor.experiments;

/**
 * CLI entry point for executing all Section 3.4, 3.5, and 5 experiments.
 * Run via: {@code mvn compile exec:java -Dexec.args="all"}
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public final class ExperimentRunner {

    private ExperimentRunner() {
    }

    public static void main(String[] args) {
        String mode = (args.length > 0) ? args[0].toLowerCase() : "all";
        CsvExporter exporter = new CsvExporter();

        System.out.println("CSE472s Quoridor AI Experiment Runner | mode=" + mode);
        switch (mode) {
            case "winrates" -> runWinRates(exporter);
            case "pruning" -> new PruningBenchmark().run(3, PruningBenchmark.MIN_POSITIONS, exporter);
            case "depth" -> new DepthBenchmark().run(20, exporter);
            case "weights" -> new WeightSensitivityExperiment().run(exporter);
            case "bonus" -> new BonusAIBenchmark().run(20, exporter);
            case "all" -> {
                runWinRates(exporter);
                new PruningBenchmark().run(3, PruningBenchmark.MIN_POSITIONS, exporter);
                new DepthBenchmark().run(20, exporter);
                new WeightSensitivityExperiment().run(exporter);
                new BonusAIBenchmark().run(20, exporter);
            }
            default -> System.err.println(
                    "Unknown mode '" + mode + "'. Valid options: all, winrates, pruning, depth, weights, bonus");
        }
    }

    private static void runWinRates(CsvExporter exporter) {
        // TODO(Ahmed): Run >= 50 alternating games for:
        //  - Easy (Random & Greedy) vs Medium (Minimax)
        //  - Easy (Random & Greedy) vs Hard (target: Hard >= 90% vs Random, >= 70% vs Greedy)
        //  - Medium vs Hard
        //  and export summary tables to experiments_output/win_rates.csv & strength_targets.csv.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement ExperimentRunner.runWinRates");
    }
}
