package com.quoridor.experiments;

import com.quoridor.ai.AIPlayer;

import java.util.List;

/**
 * Plays automated AI-vs-AI matches and 50+ game alternating-side tournaments (Section 3.5).
 * <p>
 * Assigned to: <b>Ahmed</b>
 */
public class MatchSimulator {

    public static final int DEFAULT_MAX_PLIES = 200;

    /**
     * Plays a single 9x9 2-player game between {@code p1Agent} and {@code p2Agent}.
     */
    public MatchResult playSingleMatch(AIPlayer p1Agent, AIPlayer p2Agent, int maxPlies) {
        // TODO(Ahmed):
        //  1. Create standard 9x9 AI_VS_AI GameState.
        //  2. Loop until state.isTerminal() or state.getTurnCount() >= maxPlies:
        //     - Pass state.copy() to active agent's chooseMove(...).
        //     - Validate move with MoveValidator, applyMove, collect SearchStats for averages.
        //  3. Return MatchResult (winner = null if maxPlies reached as draw).
        throw new UnsupportedOperationException("TODO(Ahmed): Implement MatchSimulator.playSingleMatch");
    }

    /**
     * Runs {@code games} matches alternating which agent moves first (P1 vs P2)
     * so first-player advantage is balanced (Section 3.5).
     */
    public List<MatchResult> runAlternatingSeries(AIPlayer agentA, AIPlayer agentB, int games) {
        // TODO(Ahmed): Alternate P1/P2 assignment every game (or first half vs second half),
        //  print progress, and return all MatchResult records.
        throw new UnsupportedOperationException("TODO(Ahmed): Implement MatchSimulator.runAlternatingSeries");
    }
}
