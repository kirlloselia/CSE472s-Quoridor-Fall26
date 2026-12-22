package com.quoridor.experiments;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Exports benchmark tables to CSV files under {@code experiments_output/}.
 * @author Mark
 */
public class CsvExporter {

    public static final Path DEFAULT_OUTPUT_DIR = Path.of("experiments_output");

    /** Writes CSV under {@link #DEFAULT_OUTPUT_DIR}, prints confirmation, and wraps I/O errors. */
    public void export(String fileName, String[] headers, List<String[]> rows) {
        Path out = DEFAULT_OUTPUT_DIR.resolve(fileName);
        try {
            writeCsv(out, headers, rows);
            System.out.println("Exported: " + out);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write CSV: " + out, e);
        }
    }

    /** Writes {@code headers} and {@code rows} to {@code outputPath} as RFC-4180 CSV. */
    public void writeCsv(Path outputPath, String[] headers, List<String[]> rows) throws IOException {
        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write(formatRow(headers));
            writer.newLine();
            for (String[] row : rows) {
                writer.write(formatRow(row));
                writer.newLine();
            }
        }
    }

    private String formatRow(String[] fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeField(fields[i] == null ? "" : fields[i]));
        }
        return sb.toString();
    }

    private String escapeField(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
