package com.quoridor.experiments;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Exports benchmark tables to CSV files under {@code experiments_output/}.
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public class CsvExporter {

    public static final Path DEFAULT_OUTPUT_DIR = Path.of("experiments_output");

    /**
     * Writes {@code headers} and {@code rows} to {@code outputPath} as RFC-4180 CSV.
     */
    public void writeCsv(Path outputPath, String[] headers, List<String[]> rows) throws IOException {
        // TODO(Ahmed):
        //  1. Create parent directories if needed (Files.createDirectories).
        //  2. Write header line followed by each row, escaping commas/quotes properly.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement CsvExporter.writeCsv");
    }
}
