package com.quoridor.experiments;

import com.quoridor.ai.RandomAI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MatchSimulator} and {@link CsvExporter}.
 * @author Mark
 */
class ExperimentSuiteTest {

    @Test
    @DisplayName("CsvExporter writes headers and escaped rows cleanly")
    void csvExporterWritesValidFile(@TempDir Path tempDir) throws IOException {
        Path csvFile = tempDir.resolve("sub/test.csv");
        CsvExporter exporter = new CsvExporter();
        exporter.writeCsv(csvFile,
                new String[]{"Name", "Notes"},
                List.<String[]>of(new String[]{"HardAI", "fast, \"smart\""}));

        List<String> lines = Files.readAllLines(csvFile);
        assertEquals(2, lines.size());
        assertEquals("Name,Notes", lines.get(0));
        assertEquals("HardAI,\"fast, \"\"smart\"\"\"", lines.get(1));
    }

    @Test
    @DisplayName("MatchSimulator alternates starting sides evenly across an even-numbered series")
    void matchSimulatorAlternatesSides() {
        MatchSimulator simulator = new MatchSimulator();
        RandomAI agentA = new RandomAI(1L) {
            @Override public String getName() { return "AgentA"; }
        };
        RandomAI agentB = new RandomAI(2L) {
            @Override public String getName() { return "AgentB"; }
        };

        List<MatchResult> results = simulator.runAlternatingSeries(agentA, agentB, 4);
        assertEquals(4, results.size());
        assertEquals("AgentA", results.get(0).p1Name());
        assertEquals("AgentB", results.get(1).p1Name());
        assertEquals("AgentA", results.get(2).p1Name());
        assertEquals("AgentB", results.get(3).p1Name());
        assertEquals(2, MatchSimulator.countGamesAsP1For("AgentA", results));
        assertEquals(2, MatchSimulator.countGamesAsP1For("AgentB", results));
        assertTrue(MatchSimulator.maxMoveTimeMsFor("AgentA", results) >= 0L);
    }

    @Test
    @DisplayName("MatchSimulator treats a reached ply cap as a draw with null winner")
    void matchSimulatorCountsPlyCapAsDraw() {
        MatchSimulator simulator = new MatchSimulator();
        MatchResult result = simulator.playSingleMatch(new RandomAI(1L), new RandomAI(2L), 2);
        assertTrue(result.isDraw());
        assertNull(result.winner());
        assertEquals(2, result.totalPlies());
    }

    @Test
    @DisplayName("ExperimentRunner auto-resolves host threads and honors explicit overrides")
    void experimentRunnerResolvesHostAndOverrideThreads() {
        int autoThreads = ExperimentRunner.resolveWorkerThreads(null);
        assertTrue(autoThreads >= 1 && autoThreads <= Runtime.getRuntime().availableProcessors());
        assertEquals(6, ExperimentRunner.resolveWorkerThreads(6));
    }
}
