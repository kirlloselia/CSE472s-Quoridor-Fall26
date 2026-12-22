import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generates publication-ready PNG charts directly from {@code experiments_output/*.csv}.
 * Run from repository root via:
 *   java scripts/GenerateCharts.java [outputDir]
 */
public class GenerateCharts {

    private static final Color BG = Color.WHITE;
    private static final Color PANEL_BG = new Color(249, 250, 251);
    private static final Color GRID = new Color(229, 231, 235);
    private static final Color AXIS = new Color(156, 163, 175);
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(75, 85, 99);

    private static final Color SLATE = new Color(100, 116, 139);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color CORAL = new Color(239, 68, 68);
    private static final Color TEAL = new Color(13, 148, 136);
    private static final Color NAVY = new Color(30, 58, 138);
    private static final Color EMERALD = new Color(16, 185, 129);
    private static final Color EMERALD_BG = new Color(209, 250, 229);
    private static final Color EMERALD_DARK = new Color(6, 95, 70);
    private static final Color RED_BG = new Color(254, 226, 226);
    private static final Color RED_DARK = new Color(153, 27, 27);
    private static final Color AMBER = new Color(217, 119, 6);

    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 30);
    private static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 17);
    private static final Font PANEL_TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    private static final Font AXIS_TITLE_FONT = new Font("SansSerif", Font.BOLD, 16);
    private static final Font TICK_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font XLABEL_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font VALUE_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font SMALL_VALUE_FONT = new Font("SansSerif", Font.BOLD, 12);
    private static final Font LEGEND_FONT = new Font("SansSerif", Font.BOLD, 15);
    private static final Font BADGE_FONT = new Font("SansSerif", Font.BOLD, 16);
    private static final Font FOOTNOTE_FONT = new Font("SansSerif", Font.ITALIC, 14);

    public static void main(String[] args) throws IOException {
        System.setProperty("java.awt.headless", "true");
        Path dir = Path.of(args.length > 0 ? args[0] : "experiments_output");
        if (!Files.isDirectory(dir)) {
            throw new IOException("Directory not found: " + dir.toAbsolutePath());
        }

        exportWinRatesChart(dir.resolve("win_rates.csv"), dir.resolve("chart_win_rates.png"));
        exportStrengthTargetsChart(dir.resolve("strength_targets.csv"), dir.resolve("chart_strength_targets.png"));
        exportPruningChart(dir.resolve("pruning_comparison.csv"), dir.resolve("chart_pruning_comparison.png"));
        exportDepthChart(dir.resolve("iterative_deepening_depth.csv"), dir.resolve("chart_iterative_deepening_depth.png"));
        exportBonusChart(dir.resolve("bonus_ai_comparison.csv"), dir.resolve("chart_bonus_ai_comparison.png"));
    }

    // -------------------------------------------------------------------------
    // 1. Win Rates Chart
    // -------------------------------------------------------------------------
    private static void exportWinRatesChart(Path csv, Path outPng) throws IOException {
        List<String[]> rows = readCsvRows(csv);
        int n = rows.size();
        String[] line1 = new String[n];
        String[] line2 = new String[n];
        double[] aRates = new double[n];
        double[] bRates = new double[n];
        int gamesPerMatchup = 0;
        int totalDraws = 0;
        long maxHardMs = 0;

        for (int i = 0; i < n; i++) {
            String[] r = rows.get(i);
            String agentA = r[0];
            String agentB = r[1];
            gamesPerMatchup = Integer.parseInt(r[2]);
            totalDraws += Integer.parseInt(r[5]);
            aRates[i] = parsePct(r[6]);
            bRates[i] = parsePct(r[7]);
            long aMs = Long.parseLong(r[9]);
            long bMs = Long.parseLong(r[10]);
            if (agentA.contains("HardAI")) maxHardMs = Math.max(maxHardMs, aMs);
            if (agentB.contains("HardAI")) maxHardMs = Math.max(maxHardMs, bMs);
            line1[i] = shortenAgent(agentA);
            line2[i] = "vs " + shortenAgent(agentB);
        }

        int w = 1600, h = 900;
        BufferedImage img = newImage(w, h);
        Graphics2D g = initGraphics(img);

        drawHeader(g, w,
                "AI Win Rates Across Required Matchups",
                String.format(Locale.US,
                        "%d Alternating Games per Matchup (%d/%d as P1)  |  Total Draws: %d  |  Hard AI Max Move: %d ms (<= 2000 ms)",
                        gamesPerMatchup, gamesPerMatchup / 2, gamesPerMatchup / 2, totalDraws, maxHardMs));

        drawLegend(g, w / 2, 118,
                new String[]{"Agent A Win % (Left Bar)", "Agent B Win % (Right Bar)"},
                new Color[]{SLATE, BLUE});

        int plotX = 115, plotY = 160, plotW = w - 175, plotH = 590;
        drawPercentGrid(g, plotX, plotY, plotW, plotH, "Win Rate (%)");

        int groupW = plotW / n;
        int barW = 74;
        int gap = 16;

        for (int i = 0; i < n; i++) {
            int cx = plotX + i * groupW + groupW / 2;
            int ax = cx - barW - gap / 2;
            int bx = cx + gap / 2;

            drawTopRoundedBar(g, ax, plotY, plotH, barW, aRates[i] / 100.0, SLATE);
            drawTopRoundedBar(g, bx, plotY, plotH, barW, bRates[i] / 100.0, BLUE);

            drawBarValue(g, ax + barW / 2, barTopY(plotY, plotH, aRates[i] / 100.0),
                    String.format(Locale.US, "%.1f%%", aRates[i]), SLATE.darker(), VALUE_FONT);
            drawBarValue(g, bx + barW / 2, barTopY(plotY, plotH, bRates[i] / 100.0),
                    String.format(Locale.US, "%.1f%%", bRates[i]), BLUE.darker(), VALUE_FONT);

            drawTwoLineXLabel(g, cx, plotY + plotH + 28, line1[i], line2[i], XLABEL_FONT);
        }

        drawAxesLines(g, plotX, plotY, plotW, plotH);
        drawFooter(g, w, h, "Source: experiments_output/win_rates.csv  |  Draw cap: 200 plies");

        g.dispose();
        savePng(img, outPng);
    }

    // -------------------------------------------------------------------------
    // 2. Strength Targets Chart
    // -------------------------------------------------------------------------
    private static void exportStrengthTargetsChart(Path csv, Path outPng) throws IOException {
        List<String[]> rows = readCsvRows(csv);
        int n = rows.size();
        String[] labels = new String[n];
        double[] targets = new double[n];
        double[] actuals = new double[n];
        String[] hardMs = new String[n];
        String[] statuses = new String[n];

        for (int i = 0; i < n; i++) {
            String[] r = rows.get(i);
            labels[i] = r[0];
            targets[i] = parsePct(r[1]);
            actuals[i] = parsePct(r[2]);
            hardMs[i] = r[3];
            statuses[i] = r[4];
        }

        int w = 1500, h = 860;
        BufferedImage img = newImage(w, h);
        Graphics2D g = initGraphics(img);

        drawHeader(g, w,
                "Hard AI Strength Targets Verification",
                "Required Thresholds (Section 3.5): >= 90% vs Random AI and >= 70% vs Greedy AI over 50 Alternating Games");

        drawLegend(g, w / 2, 118,
                new String[]{"Required Target %", "Actual Hard AI Win %"},
                new Color[]{SLATE, EMERALD});

        int plotX = 125, plotY = 165, plotW = w - 200, plotH = 540;
        drawPercentGrid(g, plotX, plotY, plotW, plotH, "Win Rate (%)");

        int groupW = plotW / n;
        int barW = 110;
        int gap = 28;

        for (int i = 0; i < n; i++) {
            int cx = plotX + i * groupW + groupW / 2;
            int tx = cx - barW - gap / 2;
            int ax = cx + gap / 2;
            boolean pass = "PASS".equalsIgnoreCase(statuses[i]);
            Color actualColor = pass ? EMERALD : CORAL;

            drawTopRoundedBar(g, tx, plotY, plotH, barW, targets[i] / 100.0, SLATE);
            drawTopRoundedBar(g, ax, plotY, plotH, barW, actuals[i] / 100.0, actualColor);

            drawBarValue(g, tx + barW / 2, barTopY(plotY, plotH, targets[i] / 100.0),
                    String.format(Locale.US, "%.1f%%", targets[i]), SLATE.darker(), new Font("SansSerif", Font.BOLD, 16));
            drawBarValue(g, ax + barW / 2, barTopY(plotY, plotH, actuals[i] / 100.0),
                    String.format(Locale.US, "%.1f%%", actuals[i]),
                    pass ? EMERALD_DARK : RED_DARK, new Font("SansSerif", Font.BOLD, 16));

            drawCenteredText(g, labels[i], cx, plotY + plotH + 30, new Font("SansSerif", Font.BOLD, 16), TEXT_DARK);
            String badgeText = statuses[i].toUpperCase(Locale.ROOT) + "  (Max Move: " + hardMs[i] + " ms)";
            drawPillBadge(g, cx, plotY + plotH + 62, badgeText,
                    pass ? EMERALD_BG : RED_BG,
                    pass ? EMERALD_DARK : RED_DARK,
                    pass ? EMERALD : CORAL);
        }

        drawAxesLines(g, plotX, plotY, plotW, plotH);
        drawFooter(g, w, h, "Source: experiments_output/strength_targets.csv  |  All Hard AI moves completed <= 2000 ms");

        g.dispose();
        savePng(img, outPng);
    }

    // -------------------------------------------------------------------------
    // 3. Pruning Comparison Chart (2 Panels: Per-Position Log Scale + Average)
    // -------------------------------------------------------------------------
    private static void exportPruningChart(Path csv, Path outPng) throws IOException {
        List<String[]> allRows = readCsvRows(csv);
        List<String[]> posRows = new ArrayList<>();
        String[] avgRow = null;
        for (String[] r : allRows) {
            if ("AVERAGE".equalsIgnoreCase(r[0].trim())) {
                avgRow = r;
            } else {
                posRows.add(r);
            }
        }

        int n = posRows.size();
        String[] posLabels = new String[n];
        long[] mmNodes = new long[n];
        long[] abNodes = new long[n];
        double mmSum = 0, abSum = 0;
        for (int i = 0; i < n; i++) {
            String[] r = posRows.get(i);
            posLabels[i] = r[0];
            mmNodes[i] = Long.parseLong(r[2]);
            abNodes[i] = Long.parseLong(r[4]);
            mmSum += mmNodes[i];
            abSum += abNodes[i];
        }
        double avgMm = avgRow != null ? Double.parseDouble(avgRow[2]) : mmSum / n;
        double avgAb = avgRow != null ? Double.parseDouble(avgRow[4]) : abSum / n;
        String reductionStr = avgRow != null ? avgRow[6]
                : String.format(Locale.US, "%.2f%%", 100.0 * (avgMm - avgAb) / avgMm);

        int w = 1700, h = 900;
        BufferedImage img = newImage(w, h);
        Graphics2D g = initGraphics(img);

        drawHeader(g, w,
                "Alpha-Beta Pruning Efficiency (Fixed Depth = 3, " + n + " Positions)",
                "Average Nodes Searched per Move: Minimax = " + formatDecimal(avgMm)
                        + " vs Alpha-Beta = " + formatDecimal(avgAb) + " (" + reductionStr + " Reduction)");

        drawLegend(g, w / 2, 118,
                new String[]{"Plain Minimax (No Pruning)", "Alpha-Beta Pruning"},
                new Color[]{CORAL, TEAL});

        // Left Panel (Log Scale per position)
        int leftX = 125, leftY = 185, leftW = 970, leftH = 575;
        drawPanelBox(g, leftX - 104, leftY - 40, leftW + 124, leftH + 100,
                "Per-Position Nodes Searched (Logarithmic Scale)");

        double logMin = 3.0; // 1,000
        double logMax = 6.0; // 1,000,000
        for (int exp = 3; exp <= 6; exp++) {
            double frac = (exp - logMin) / (logMax - logMin);
            int y = leftY + leftH - (int) Math.round(frac * leftH);
            g.setColor(GRID);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(leftX, y, leftX + leftW, y);
            String tick = formatComma((long) Math.pow(10, exp));
            drawRightText(g, tick, leftX - 10, y + 5, TICK_FONT, TEXT_MUTED);
        }
        drawRotatedYLabel(g, "Nodes Searched (Log10)", leftX - 82, leftY + leftH / 2);

        double groupW = (double) leftW / n;
        int barW = Math.max(10, (int) Math.round(groupW * 0.34));
        int innerGap = 3;
        for (int i = 0; i < n; i++) {
            int cx = leftX + (int) Math.round((i + 0.5) * groupW);
            int mx = cx - barW - innerGap / 2;
            int ax = cx + (innerGap - innerGap / 2);

            double mmFrac = clamp((Math.log10(Math.max(1000.0, mmNodes[i])) - logMin) / (logMax - logMin), 0.0, 1.0);
            double abFrac = clamp((Math.log10(Math.max(1000.0, abNodes[i])) - logMin) / (logMax - logMin), 0.0, 1.0);

            drawTopRoundedBar(g, mx, leftY, leftH, barW, mmFrac, CORAL);
            drawTopRoundedBar(g, ax, leftY, leftH, barW, abFrac, TEAL);
            drawCenteredText(g, posLabels[i], cx, leftY + leftH + 22, TICK_FONT, TEXT_MUTED);
        }
        drawCenteredText(g, "Test Position # (Deterministic Opening / Midgame / Endgame)", leftX + leftW / 2,
                leftY + leftH + 48, AXIS_TITLE_FONT, TEXT_DARK);
        drawAxesLines(g, leftX, leftY, leftW, leftH);

        // Right Panel (Average Summary Linear Scale)
        int rightX = 1235, rightY = 185, rightW = 395, rightH = 575;
        drawPanelBox(g, rightX - 65, rightY - 40, rightW + 90, rightH + 100,
                "Average Nodes / Move (Linear Scale)");

        double yMaxLinear = 320_000.0;
        for (int v = 0; v <= 300_000; v += 50_000) {
            double frac = v / yMaxLinear;
            int y = rightY + rightH - (int) Math.round(frac * rightH);
            g.setColor(GRID);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(rightX, y, rightX + rightW, y);
            drawRightText(g, v == 0 ? "0" : (v / 1000) + "k", rightX - 10, y + 5, TICK_FONT, TEXT_MUTED);
        }

        int avgBarW = 105;
        int mmAvgX = rightX + 68;
        int abAvgX = rightX + 222;
        double mmAvgFrac = avgMm / yMaxLinear;
        double abAvgFrac = avgAb / yMaxLinear;
        drawTopRoundedBar(g, mmAvgX, rightY, rightH, avgBarW, mmAvgFrac, CORAL);
        drawTopRoundedBar(g, abAvgX, rightY, rightH, avgBarW, abAvgFrac, TEAL);

        drawBarValue(g, mmAvgX + avgBarW / 2, barTopY(rightY, rightH, mmAvgFrac),
                formatDecimal(avgMm), RED_DARK, VALUE_FONT);
        drawBarValue(g, abAvgX + avgBarW / 2, barTopY(rightY, rightH, abAvgFrac),
                formatDecimal(avgAb), TEAL.darker(), VALUE_FONT);

        drawCenteredText(g, "Minimax", mmAvgX + avgBarW / 2, rightY + rightH + 24, XLABEL_FONT, TEXT_DARK);
        drawCenteredText(g, "Alpha-Beta", abAvgX + avgBarW / 2, rightY + rightH + 24, XLABEL_FONT, TEXT_DARK);

        drawPillBadge(g, abAvgX + avgBarW / 2 - 10, rightY + 125,
                reductionStr + " Nodes Saved", EMERALD_BG, EMERALD_DARK, EMERALD);
        drawAxesLines(g, rightX, rightY, rightW, rightH);

        drawFooter(g, w, h, "Source: experiments_output/pruning_comparison.csv  |  Equal fixed depth = 3 across all 20 positions");

        g.dispose();
        savePng(img, outPng);
    }

    // -------------------------------------------------------------------------
    // 4. Iterative Deepening Depth Chart
    // -------------------------------------------------------------------------
    private static void exportDepthChart(Path csv, Path outPng) throws IOException {
        List<String[]> allRows = readCsvRows(csv);
        List<String[]> posRows = new ArrayList<>();
        for (String[] r : allRows) {
            if (!"SUMMARY".equalsIgnoreCase(r[0].trim())) {
                posRows.add(r);
            }
        }

        int n = posRows.size();
        String[] posLabels = new String[n];
        int[] depths = new int[n];
        int minDepth = Integer.MAX_VALUE;
        int maxDepth = 0;
        double sumDepth = 0;
        long sumNodes = 0;
        long maxTimeMs = 0;

        for (int i = 0; i < n; i++) {
            String[] r = posRows.get(i);
            posLabels[i] = r[0];
            depths[i] = Integer.parseInt(r[2]);
            long nodes = Long.parseLong(r[3]);
            long ms = Long.parseLong(r[4]);
            minDepth = Math.min(minDepth, depths[i]);
            maxDepth = Math.max(maxDepth, depths[i]);
            sumDepth += depths[i];
            sumNodes += nodes;
            maxTimeMs = Math.max(maxTimeMs, ms);
        }
        double avgDepth = sumDepth / n;
        double avgNodes = (double) sumNodes / n;

        int w = 1600, h = 900;
        BufferedImage img = newImage(w, h);
        Graphics2D g = initGraphics(img);

        drawHeader(g, w,
                "Hard AI Iterative Deepening Depth Within 2s Budget",
                String.format(Locale.US,
                        "20 Deterministic Positions  |  Avg Depth: %.2f (Min: %d, Max: %d)  |  Avg Nodes: %s  |  Max Move Time: %d ms (<= 2000 ms)",
                        avgDepth, minDepth, maxDepth, formatDecimal(avgNodes), maxTimeMs));

        drawLegend(g, w / 2, 118,
                new String[]{"Depth 6", "Depth 5", "Depth 4", String.format(Locale.US, "Mean = %.2f plies (dashed line)", avgDepth)},
                new Color[]{NAVY, BLUE, SLATE, AMBER});

        int plotX = 115, plotY = 160, plotW = w - 185, plotH = 590;
        int yAxisMax = Math.max(7, maxDepth + 1);
        for (int d = 0; d <= yAxisMax; d++) {
            double frac = (double) d / yAxisMax;
            int y = plotY + plotH - (int) Math.round(frac * plotH);
            g.setColor(GRID);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(plotX, y, plotX + plotW, y);
            drawRightText(g, String.valueOf(d), plotX - 12, y + 5, TICK_FONT, TEXT_MUTED);
        }
        drawRotatedYLabel(g, "Completed Search Depth (Plies)", plotX - 65, plotY + plotH / 2);

        double groupW = (double) plotW / n;
        int barW = Math.max(24, (int) Math.round(groupW * 0.56));
        for (int i = 0; i < n; i++) {
            int cx = plotX + (int) Math.round((i + 0.5) * groupW);
            int bx = cx - barW / 2;
            double frac = (double) depths[i] / yAxisMax;
            Color barColor = depths[i] >= 6 ? NAVY : (depths[i] == 5 ? BLUE : SLATE);
            drawTopRoundedBar(g, bx, plotY, plotH, barW, frac, barColor);
            drawCenteredText(g, String.valueOf(depths[i]), cx, barTopY(plotY, plotH, frac) + 26,
                    new Font("SansSerif", Font.BOLD, 16), Color.WHITE);
            drawCenteredText(g, posLabels[i], cx, plotY + plotH + 24, TICK_FONT, TEXT_MUTED);
        }

        // Dashed Average Line + Pill Callout in open space above bars 15-16 (depth 4)
        int avgY = plotY + plotH - (int) Math.round((avgDepth / yAxisMax) * plotH);
        Stroke prevStroke = g.getStroke();
        g.setColor(AMBER);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{10f, 7f}, 0f));
        g.drawLine(plotX, avgY, plotX + plotW, avgY);
        g.setStroke(prevStroke);

        int badgeX = plotX + (int) Math.round(15.0 * groupW);
        drawPillBadge(g, badgeX, avgY - 28,
                String.format(Locale.US, "Mean = %.2f plies", avgDepth),
                new Color(254, 243, 199), new Color(146, 64, 14), AMBER);

        drawCenteredText(g, "Test Position #", plotX + plotW / 2, plotY + plotH + 54, AXIS_TITLE_FONT, TEXT_DARK);
        drawAxesLines(g, plotX, plotY, plotW, plotH);
        drawFooter(g, w, h, "Source: experiments_output/iterative_deepening_depth.csv  |  Safety buffer stops search near ~1880 ms so Hard <= 2000 ms");

        g.dispose();
        savePng(img, outPng);
    }

    // -------------------------------------------------------------------------
    // 5. Bonus AI Comparison Chart (2 Panels: Win Rates + Average Depth)
    // -------------------------------------------------------------------------
    private static void exportBonusChart(Path csv, Path outPng) throws IOException {
        List<String[]> rows = readCsvRows(csv);
        int n = rows.size();
        String[] line1 = new String[n];
        String[] line2 = new String[n];
        double[] aWin = new double[n];
        double[] bWin = new double[n];
        int[] aWins = new int[n];
        int[] bWins = new int[n];
        double[] aDepth = new double[n];
        double[] bDepth = new double[n];
        int games = 0;

        for (int i = 0; i < n; i++) {
            String[] r = rows.get(i);
            line1[i] = r[0];
            line2[i] = "vs " + r[1];
            games = Integer.parseInt(r[2]);
            aWins[i] = Integer.parseInt(r[3]);
            bWins[i] = Integer.parseInt(r[4]);
            aWin[i] = parsePct(r[6]);
            bWin[i] = parsePct(r[7]);
            aDepth[i] = Double.parseDouble(r[8]);
            bDepth[i] = Double.parseDouble(r[9]);
        }

        int w = 1600, h = 900;
        BufferedImage img = newImage(w, h);
        Graphics2D g = initGraphics(img);

        drawHeader(g, w,
                "Bonus AI Innovations Comparison (Section 5)",
                String.format(Locale.US,
                        "Plain Alpha-Beta HardAI vs HardAI+Bonus (TT + MoveOrderer + OpeningBook) and MctsAI (%d Alternating Games Each)",
                        games));

        drawLegend(g, w / 2, 118,
                new String[]{"Agent A: Plain HardAI", "Agent B: Challenger (HardAI+Bonus / MctsAI*)"},
                new Color[]{SLATE, TEAL});

        // Left Panel: Win Rates
        int leftX = 125, leftY = 185, leftW = 630, leftH = 550;
        drawPanelBox(g, leftX - 92, leftY - 40, leftW + 115, leftH + 100,
                "Matchup Win Rates (%)");
        drawPercentGrid(g, leftX, leftY, leftW, leftH, "Win Rate (%)");

        int lGroupW = leftW / n;
        int lBarW = 88;
        int lGap = 18;
        for (int i = 0; i < n; i++) {
            int cx = leftX + i * lGroupW + lGroupW / 2;
            int ax = cx - lBarW - lGap / 2;
            int bx = cx + lGap / 2;

            drawTopRoundedBar(g, ax, leftY, leftH, lBarW, aWin[i] / 100.0, SLATE);
            drawTopRoundedBar(g, bx, leftY, leftH, lBarW, bWin[i] / 100.0, TEAL);

            drawBarValue(g, ax + lBarW / 2, barTopY(leftY, leftH, aWin[i] / 100.0),
                    String.format(Locale.US, "%.1f%% (%dW)", aWin[i], aWins[i]), SLATE.darker(), SMALL_VALUE_FONT);
            drawBarValue(g, bx + lBarW / 2, barTopY(leftY, leftH, bWin[i] / 100.0),
                    String.format(Locale.US, "%.1f%% (%dW)", bWin[i], bWins[i]), TEAL.darker(), SMALL_VALUE_FONT);

            drawTwoLineXLabel(g, cx, leftY + leftH + 26, line1[i], line2[i], XLABEL_FONT);
        }
        drawAxesLines(g, leftX, leftY, leftW, leftH);

        // Right Panel: Average Depth Reached
        int rightX = 885, rightY = 185, rightW = 640, rightH = 550;
        drawPanelBox(g, rightX - 70, rightY - 40, rightW + 95, rightH + 100,
                "Average Search Depth Reached");

        double maxD = 0;
        for (int i = 0; i < n; i++) {
            maxD = Math.max(maxD, Math.max(aDepth[i], bDepth[i]));
        }
        int yDepthMax = Math.max(7, (int) Math.ceil(maxD) + 1);
        for (int d = 0; d <= yDepthMax; d++) {
            double frac = (double) d / yDepthMax;
            int y = rightY + rightH - (int) Math.round(frac * rightH);
            g.setColor(GRID);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(rightX, y, rightX + rightW, y);
            drawRightText(g, String.valueOf(d), rightX - 10, y + 5, TICK_FONT, TEXT_MUTED);
        }
        drawRotatedYLabel(g, "Average Depth", rightX - 48, rightY + rightH / 2);

        int rGroupW = rightW / n;
        for (int i = 0; i < n; i++) {
            int cx = rightX + i * rGroupW + rGroupW / 2;
            int ax = cx - lBarW - lGap / 2;
            int bx = cx + lGap / 2;

            drawTopRoundedBar(g, ax, rightY, rightH, lBarW, aDepth[i] / yDepthMax, SLATE);
            drawTopRoundedBar(g, bx, rightY, rightH, lBarW, bDepth[i] / yDepthMax, TEAL);

            drawBarValue(g, ax + lBarW / 2, barTopY(rightY, rightH, aDepth[i] / yDepthMax),
                    String.format(Locale.US, "%.2f", aDepth[i]), SLATE.darker(), VALUE_FONT);
            drawBarValue(g, bx + lBarW / 2, barTopY(rightY, rightH, bDepth[i] / yDepthMax),
                    String.format(Locale.US, "%.2f%s", bDepth[i], line2[i].contains("MctsAI") ? "*" : ""),
                    TEAL.darker(), VALUE_FONT);

            drawTwoLineXLabel(g, cx, rightY + rightH + 26, line1[i], line2[i] + (line2[i].contains("MctsAI") ? "*" : ""), XLABEL_FONT);
        }
        drawAxesLines(g, rightX, rightY, rightW, rightH);

        drawFooter(g, w, h, "Source: experiments_output/bonus_ai_comparison.csv  |  *MctsAI depth represents UCT tree depth, not full-ply alpha-beta depth.");

        g.dispose();
        savePng(img, outPng);
    }

    // -------------------------------------------------------------------------
    // CSV Parser (RFC-4180 compliant for quoted cells)
    // -------------------------------------------------------------------------
    private static List<String[]> readCsvRows(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("Missing CSV file: " + path.toAbsolutePath());
        }
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        List<String[]> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (!line.isEmpty()) {
                rows.add(parseCsvLine(line));
            }
        }
        return rows;
    }

    private static String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString().trim());
        return fields.toArray(String[]::new);
    }

    // -------------------------------------------------------------------------
    // Drawing Helpers
    // -------------------------------------------------------------------------
    private static BufferedImage newImage(int w, int h) {
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    }

    private static Graphics2D initGraphics(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(BG);
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        return g;
    }

    private static void drawHeader(Graphics2D g, int w, String title, String subtitle) {
        drawCenteredText(g, title, w / 2, 50, TITLE_FONT, TEXT_DARK);
        drawCenteredText(g, subtitle, w / 2, 82, SUBTITLE_FONT, TEXT_MUTED);
    }

    private static void drawPanelBox(Graphics2D g, int x, int y, int w, int h, String title) {
        g.setColor(PANEL_BG);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        g.setColor(GRID);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        drawCenteredText(g, title, x + w / 2, y + 26, PANEL_TITLE_FONT, TEXT_DARK);
    }

    private static void drawLegend(Graphics2D g, int centerX, int y, String[] labels, Color[] colors) {
        g.setFont(LEGEND_FONT);
        FontMetrics fm = g.getFontMetrics();
        int totalW = 0;
        int swatch = 18;
        int gap = 36;
        for (int i = 0; i < labels.length; i++) {
            totalW += swatch + 10 + fm.stringWidth(labels[i]);
            if (i < labels.length - 1) totalW += gap;
        }
        int x = centerX - totalW / 2;
        for (int i = 0; i < labels.length; i++) {
            g.setColor(colors[i]);
            g.fill(new RoundRectangle2D.Double(x, y - 14, swatch, swatch, 5, 5));
            g.setColor(TEXT_DARK);
            g.drawString(labels[i], x + swatch + 10, y);
            x += swatch + 10 + fm.stringWidth(labels[i]) + gap;
        }
    }

    private static void drawPercentGrid(Graphics2D g, int plotX, int plotY, int plotW, int plotH, String yLabel) {
        for (int pct = 0; pct <= 100; pct += 20) {
            int y = plotY + plotH - (int) Math.round((pct / 100.0) * plotH);
            g.setColor(GRID);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(plotX, y, plotX + plotW, y);
            drawRightText(g, pct + "%", plotX - 12, y + 5, TICK_FONT, TEXT_MUTED);
        }
        drawRotatedYLabel(g, yLabel, plotX - 68, plotY + plotH / 2);
    }

    private static void drawAxesLines(Graphics2D g, int plotX, int plotY, int plotW, int plotH) {
        g.setColor(AXIS);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(plotX, plotY, plotX, plotY + plotH);
        g.drawLine(plotX, plotY + plotH, plotX + plotW, plotY + plotH);
    }

    private static void drawTopRoundedBar(Graphics2D g, int x, int plotY, int plotH, int barW, double fraction, Color color) {
        int height = (int) Math.round(clamp(fraction, 0.0, 1.0) * plotH);
        int bottomY = plotY + plotH;
        g.setColor(color);
        if (height <= 2) {
            g.fillRect(x, bottomY - 2, barW, 2);
            return;
        }
        int arc = Math.min(10, Math.min(barW, height));
        g.fill(new RoundRectangle2D.Double(x, bottomY - height, barW, height, arc, arc));
        if (height > arc) {
            g.fillRect(x, bottomY - arc, barW, arc);
        }
    }

    private static int barTopY(int plotY, int plotH, double fraction) {
        int height = (int) Math.round(clamp(fraction, 0.0, 1.0) * plotH);
        return plotY + plotH - height;
    }

    private static void drawBarValue(Graphics2D g, int centerX, int topY, String text, Color color, Font font) {
        drawCenteredText(g, text, centerX, topY - 8, font, color);
    }

    private static void drawTwoLineXLabel(Graphics2D g, int centerX, int y, String l1, String l2, Font font) {
        drawCenteredText(g, l1, centerX, y, font, TEXT_DARK);
        drawCenteredText(g, l2, centerX, y + 20, font, TEXT_MUTED);
    }

    private static void drawPillBadge(Graphics2D g, int centerX, int centerY, String text, Color bg, Color fg, Color border) {
        g.setFont(BADGE_FONT);
        FontMetrics fm = g.getFontMetrics();
        int padX = 16;
        int w = fm.stringWidth(text) + padX * 2;
        int h = 32;
        int x = centerX - w / 2;
        int y = centerY - h / 2;
        g.setColor(bg);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        g.setColor(border);
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 16, 16));
        drawCenteredText(g, text, centerX, y + (h + fm.getAscent() - fm.getDescent()) / 2, BADGE_FONT, fg);
    }

    private static void drawCenteredText(Graphics2D g, String text, int cx, int baselineY, Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        int textW = g.getFontMetrics().stringWidth(text);
        g.drawString(text, cx - textW / 2, baselineY);
    }

    private static void drawRightText(Graphics2D g, String text, int rightX, int baselineY, Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        int textW = g.getFontMetrics().stringWidth(text);
        g.drawString(text, rightX - textW, baselineY);
    }

    private static void drawRotatedYLabel(Graphics2D g, String text, int x, int centerY) {
        AffineTransform orig = g.getTransform();
        g.setFont(AXIS_TITLE_FONT);
        g.setColor(TEXT_DARK);
        int textW = g.getFontMetrics().stringWidth(text);
        g.rotate(-Math.PI / 2.0, x, centerY);
        g.drawString(text, x - textW / 2, centerY);
        g.setTransform(orig);
    }

    private static void drawFooter(Graphics2D g, int w, int h, String text) {
        drawCenteredText(g, text, w / 2, h - 22, FOOTNOTE_FONT, TEXT_MUTED);
    }

    private static String shortenAgent(String name) {
        return name.replace("MinimaxAI(d=3)", "Medium(d=3)");
    }

    private static double parsePct(String s) {
        return Double.parseDouble(s.replace("%", "").trim());
    }

    private static String formatDecimal(double value) {
        return new DecimalFormat("#,##0.0").format(value);
    }

    private static String formatComma(long value) {
        return new DecimalFormat("#,##0").format(value);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static void savePng(BufferedImage img, Path outPng) throws IOException {
        Files.createDirectories(outPng.getParent());
        ImageIO.write(img, "png", outPng.toFile());
        System.out.println("Exported chart: " + outPng);
    }
}
