package com.quoridor.experiments;

/**
 * Section 5 Bonus AI Benchmark: compares plain Alpha-Beta ({@code HardAI}) against
 * Alpha-Beta + Transposition Table + Move Ordering + Opening Book ({@code HardAI.withBonusOptimizations()})
 * and against {@code MctsAI}.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public class BonusAIBenchmark {

    public void run(int gamesPerMatchup, CsvExporter exporter) {
        // TODO(Ahmed):
        //  1. Run alternating-side matches: HardAI (plain) vs HardAI+Bonus, and HardAI (plain) vs MctsAI.
        //  2. Also compare average depth reached and TT hit rate on sample positions.
        //  3. Export results to experiments_output/bonus_ai_comparison.csv.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement BonusAIBenchmark.run");
    }
}
