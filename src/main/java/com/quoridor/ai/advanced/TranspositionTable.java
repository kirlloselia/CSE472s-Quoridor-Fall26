package com.quoridor.ai.advanced;

import com.quoridor.model.Move;

import java.util.Arrays;
import java.util.Optional;

/**
 * Bonus AI Innovation: Fixed-capacity Transposition Table for Alpha-Beta Search.
 * @author Ahmed
 */
public class TranspositionTable {

    public static final int DEFAULT_CAPACITY = 1 << 19; // 524,288 entries

    public enum BoundType {
        EXACT,
        LOWER_BOUND,
        UPPER_BOUND
    }

    public record Entry(long key, int depth, double score, BoundType bound, Move bestMove) {
    }

    private final Entry[] table;
    private final int mask;
    private long hitCount;

    public TranspositionTable() {
        this(DEFAULT_CAPACITY);
    }

    public TranspositionTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        this.table = new Entry[capacity];
        this.mask = (capacity & (capacity - 1)) == 0 ? capacity - 1 : -1;
    }

    /**
     * Looks up a cached entry for {@code key}, returning {@code null} on a miss to avoid Optional allocation.
     */
    public Entry probeEntry(long key) {
        int slot = indexFor(key);
        Entry entry = table[slot];
        if (entry != null && entry.key() == key) {
            hitCount++;
            return entry;
        }
        return null;
    }

    /**
     * Looks up a cached entry for {@code key}.
     */
    public Optional<Entry> probe(long key) {
        return Optional.ofNullable(probeEntry(key));
    }

    /**
     * Stores or replaces an entry using a depth-preferred replacement strategy.
     */
    public void store(long key, int depth, double score, BoundType bound, Move bestMove) {
        int slot = indexFor(key);
        Entry existing = table[slot];
        // Depth-preferred replacement: keep deeper search results over shallower ones.
        if (existing == null || existing.key() != key || depth >= existing.depth()) {
            table[slot] = new Entry(key, depth, score, bound, bestMove);
        }
    }

    public void clear() {
        Arrays.fill(table, null);
        hitCount = 0L;
    }

    public long getHitCount() {
        return hitCount;
    }

    public int getCapacity() {
        return table.length;
    }

    private int indexFor(long key) {
        if (mask >= 0) {
            return (int) key & mask;
        }
        return (int) Long.remainderUnsigned(key, table.length);
    }
}
