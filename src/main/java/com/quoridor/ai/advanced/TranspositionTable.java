package com.quoridor.ai.advanced;

import com.quoridor.model.Move;

import java.util.Arrays;
import java.util.Optional;

/**
 * Bonus AI Innovation: Fixed-capacity Transposition Table for Alpha-Beta Search.
 * @author Ahmed
 */
public class TranspositionTable {

    public static final int DEFAULT_CAPACITY = 1 << 18;
    public enum BoundType { EXACT, LOWER_BOUND, UPPER_BOUND }
    public record Entry(long key, int depth, double score, BoundType bound, Move bestMove) {}

    private final Entry[] table;
    private long hitCount;

    public TranspositionTable() { this(DEFAULT_CAPACITY); }

    public TranspositionTable(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be > 0");
        this.table = new Entry[capacity];
    }

    public Optional<Entry> probe(long key) {
        Entry entry = table[Math.floorMod(key, table.length)];
        if (entry != null && entry.key() == key) { hitCount++; return Optional.of(entry); }
        return Optional.empty();
    }

    /** Depth-preferred replacement (keeps deeper evaluations). */
    public void store(long key, int depth, double score, BoundType bound, Move bestMove) {
        int slot = Math.floorMod(key, table.length);
        Entry existing = table[slot];
        if (existing == null || depth >= existing.depth()) table[slot] = new Entry(key, depth, score, bound, bestMove);
    }

    public void clear() { Arrays.fill(table, null); hitCount = 0L; }
    public long getHitCount() { return hitCount; }
    public int getCapacity() { return table.length; }
}
