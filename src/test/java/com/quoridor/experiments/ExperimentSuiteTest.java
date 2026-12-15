package com.quoridor.experiments;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

/**
 * Unit tests for {@link MatchSimulator} and {@link CsvExporter}.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
class ExperimentSuiteTest {

    @Test
    @Disabled("TODO(Ahmed): Enable after implementing CsvExporter")
    @DisplayName("CsvExporter writes headers and escaped rows cleanly")
    void csvExporterWritesValidFile(@TempDir Path tempDir) {
        // TODO(Ahmed): Write sample CSV to tempDir.resolve("test.csv") and assert line count & contents.
    }

    @Test
    @Disabled("TODO(Ahmed): Enable after implementing MatchSimulator")
    @DisplayName("MatchSimulator alternates starting sides evenly across an even-numbered series")
    void matchSimulatorAlternatesSides() {
        // TODO(Ahmed): Run 4-game series between two RandomAIs and assert 2 games have P1=AgentA and 2 have P1=AgentB.
    }
}
