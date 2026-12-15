package com.quoridor.ai.advanced;

import com.quoridor.model.Move;

import java.util.Optional;

/**
 * Bonus AI Innovation: Fixed-capacity Transposition Table for Alpha-Beta Search (Section 5).
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public class TranspositionTable {

    public static final int DEFAULT_CAPACITY = 1 << 18; // 262,144 entries

    public enum BoundType {
        EXACT,
        LOWER_BOUND,
        UPPER_BOUND
    }

    public record Entry(long key, int depth, double score, BoundType bound, Move bestMove) {
    }

    private final Entry[] table;
    private long hitCount;

    public TranspositionTable() {
        this(DEFAULT_CAPACITY);
    }

    public TranspositionTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        this.table = new Entry[capacity];
    }

    /**
     * Looks up a cached entry for {@code key}.
     */
    public Optional<Entry> probe(long key) {
        // TODO(Ahmed): Compute slot = (int) (Long.remainderUnsigned(key, table.length)).
        //  If table[slot] != null && table[slot].key() == key, increment hitCount and return Optional.of(table[slot]).
        //  Otherwise return Optional.empty().
        throw new UnsupportedOperationException("TODO(Ahmed): Implement TranspositionTable.probe");
    }

    /**
     * Stores or replaces an entry using a depth-preferred replacement strategy.
     */
    public void store(long key, int depth, double score, BoundType bound, Move bestMove) {
        // TODO(Ahmed): Store new Entry if slot is empty or new depth >= existing depth (or different key).
        throw new UnsupportedOperationException("TODO(Ahmed): Implement TranspositionTable.store");
    }

    public void clear() {
        // TODO(Ahmed): Arrays.fill(table, null); hitCount = 0;
        throw new UnsupportedOperationException("TODO(Ahmed): Implement TranspositionTable.clear");
    }

    public long getHitCount() {
        return hitCount;
    }

    public int getCapacity() {
        return table.length;
    }
}
