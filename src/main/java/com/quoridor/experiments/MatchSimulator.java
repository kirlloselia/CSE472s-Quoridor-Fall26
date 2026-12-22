package com.quoridor.experiments;

import com.quoridor.ai.AIPlayer;
import com.quoridor.ai.SearchStats;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.PlayerId;
import com.quoridor.rules.MoveValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

/**
 * Plays automated AI-vs-AI matches and 50+ game alternating-side tournaments.
 * @author Mark
 */
public class MatchSimulator {

    public static final int DEFAULT_MAX_PLIES = 200;
    private final MoveValidator moveValidator = new MoveValidator();

    public record SeriesSummary(
            int aWins, int bWins, int draws, int aAsP1, int bAsP1,
            double aAvgDepth, double bAvgDepth, long aMaxMs, long bMaxMs, double avgPlies) {
    }

    /** Plays a single 9x9 2-player game between {@code p1Agent} and {@code p2Agent}. */
    public MatchResult playSingleMatch(AIPlayer p1Agent, AIPlayer p2Agent, int maxPlies) {
        GameState state = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, p2Agent.getLevel()));
        PlayerStats p1 = new PlayerStats(), p2 = new PlayerStats();
        while (!state.isTerminal() && state.getTurnCount() < maxPlies) {
            PlayerId activeId = state.getCurrentPlayer().getId();
            AIPlayer agent = (activeId == PlayerId.P1) ? p1Agent : p2Agent;
            long start = System.nanoTime();
            Move move = agent.chooseMove(state.copy());
            long wallMs = (System.nanoTime() - start) / 1_000_000L;
            if (!moveValidator.isValidMove(state, move)) {
                throw new IllegalStateException(agent.getName() + " returned illegal move " + move + " at turn " + state.getTurnCount());
            }
            SearchStats stats = agent.getLastSearchStats();
            (activeId == PlayerId.P1 ? p1 : p2).record(Math.max(stats.timeElapsedMs(), wallMs), stats.depthReached());
            state.applyMove(move);
        }
        return new MatchResult(p1Agent.getName(), p2Agent.getName(), state.getWinner(), state.getTurnCount(),
                p1.avgDepth(), p2.avgDepth(), p1.maxTimeMs, p2.maxTimeMs);
    }

    /** Runs {@code games} matches alternating which agent starts as P1. */
    public List<MatchResult> runAlternatingSeries(AIPlayer agentA, AIPlayer agentB, int games) {
        List<MatchResult> results = new ArrayList<>(games);
        for (int g = 0; g < games; g++) {
            results.add((g % 2 == 0) ? playSingleMatch(agentA, agentB, DEFAULT_MAX_PLIES) : playSingleMatch(agentB, agentA, DEFAULT_MAX_PLIES));
        }
        return results;
    }

    /** Runs {@code games} alternating-side matches in parallel with per-game thread-isolated factories. */
    public List<MatchResult> runAlternatingSeriesParallel(
            IntFunction<AIPlayer> factoryA, IntFunction<AIPlayer> factoryB, int games, int threads) {
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, threads));
        List<Future<MatchResult>> futures = new ArrayList<>(games);
        AtomicInteger completed = new AtomicInteger(0);
        try {
            for (int g = 0; g < games; g++) {
                final int idx = g;
                final boolean aIsP1 = (g % 2 == 0);
                futures.add(pool.submit(() -> {
                    AIPlayer a = factoryA.apply(idx), b = factoryB.apply(idx);
                    MatchResult res = aIsP1 ? playSingleMatch(a, b, DEFAULT_MAX_PLIES) : playSingleMatch(b, a, DEFAULT_MAX_PLIES);
                    int done = completed.incrementAndGet();
                    if (done % 10 == 0 || done == games) {
                        System.out.printf("  [%s vs %s] completed %d/%d games%n", a.getName(), b.getName(), done, games);
                    }
                    return res;
                }));
            }
            List<MatchResult> results = new ArrayList<>(games);
            for (Future<MatchResult> f : futures) results.add(f.get());
            return results;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Match series interrupted", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Match series failed", e.getCause());
        } finally {
            pool.shutdownNow();
        }
    }

    public static int countWinsFor(String name, List<MatchResult> results) {
        return (int) results.stream()
                .filter(r -> (r.winner() == PlayerId.P1 && r.p1Name().equals(name)) || (r.winner() == PlayerId.P2 && r.p2Name().equals(name)))
                .count();
    }

    public static double averageDepthFor(String name, List<MatchResult> results) {
        return results.stream().filter(r -> r.p1Name().equals(name) || r.p2Name().equals(name))
                .mapToDouble(r -> r.p1Name().equals(name) ? r.p1AvgDepth() : r.p2AvgDepth()).average().orElse(0.0);
    }

    public static long maxMoveTimeMsFor(String name, List<MatchResult> results) {
        return results.stream().filter(r -> r.p1Name().equals(name) || r.p2Name().equals(name))
                .mapToLong(r -> r.p1Name().equals(name) ? r.p1MaxTimeMs() : r.p2MaxTimeMs()).max().orElse(0L);
    }

    public static int countGamesAsP1For(String name, List<MatchResult> results) {
        return (int) results.stream().filter(r -> r.p1Name().equals(name)).count();
    }

    public static SeriesSummary summarizeSeries(String nameA, String nameB, List<MatchResult> results) {
        int aWins = countWinsFor(nameA, results), bWins = countWinsFor(nameB, results);
        double avgPlies = results.stream().mapToInt(MatchResult::totalPlies).average().orElse(0.0);
        return new SeriesSummary(aWins, bWins, results.size() - aWins - bWins,
                countGamesAsP1For(nameA, results), countGamesAsP1For(nameB, results),
                averageDepthFor(nameA, results), averageDepthFor(nameB, results),
                maxMoveTimeMsFor(nameA, results), maxMoveTimeMsFor(nameB, results), avgPlies);
    }

    private static final class PlayerStats {
        long depthSum, maxTimeMs;
        int moves;
        void record(long ms, int depth) { depthSum += depth; maxTimeMs = Math.max(maxTimeMs, ms); moves++; }
        double avgDepth() { return moves == 0 ? 0.0 : (double) depthSum / moves; }
    }
}
