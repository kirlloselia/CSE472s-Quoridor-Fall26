package com.quoridor.ai.advanced;

import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ZobristHash} and {@link TranspositionTable}.
 * @author Ahmed
 */
class TranspositionTableTest {

    @Test
    @DisplayName("ZobristHash is deterministic and distinguishes different states and turns")
    void zobristDeterminismAndSensitivity() {
        ZobristHash zobrist = new ZobristHash();
        GameState s1 = new GameState(GameConfig.standardTwoPlayer(GameMode.AI_VS_AI, null));
        long h1 = zobrist.computeHash(s1);
        long h1Again = zobrist.computeHash(s1.copy());
        assertEquals(h1, h1Again);

        GameState s2 = s1.copy().applyMove(Move.pawnMove(new Position(7, 4)));
        assertNotEquals(h1, zobrist.computeHash(s2));
    }

    @Test
    @DisplayName("TranspositionTable store, probe, depth-replacement, and hitCount")
    void storeAndProbe() {
        TranspositionTable tt = new TranspositionTable(1024);
        long key = 987654321L;
        Move m2 = Move.pawnMove(new Position(7, 4));
        Move m1 = Move.pawnMove(new Position(8, 3));
        Move m4 = Move.pawnMove(new Position(8, 5));

        tt.store(key, 2, 12.5, TranspositionTable.BoundType.EXACT, m2);
        Optional<TranspositionTable.Entry> hit = tt.probe(key);
        assertTrue(hit.isPresent());
        assertEquals(1L, tt.getHitCount());
        assertEquals(m2, hit.get().bestMove());

        // Shallower entry should NOT replace deeper entry for same key
        tt.store(key, 1, 5.0, TranspositionTable.BoundType.LOWER_BOUND, m1);
        assertEquals(2, tt.probe(key).orElseThrow().depth());

        // Deeper entry replaces shallower entry
        tt.store(key, 4, 20.0, TranspositionTable.BoundType.EXACT, m4);
        assertEquals(4, tt.probe(key).orElseThrow().depth());
        assertEquals(m4, tt.probe(key).orElseThrow().bestMove());
    }
}
