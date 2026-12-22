package com.quoridor.ai;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;

/**
 * Common contract for all computer players (Easy, Medium, Hard, and Bonus MCTS).
 * @author George
 */
public interface AIPlayer {

    /**
     * Selects a legal move for {@code state.getCurrentPlayer()}.
     *
     * @param state defensive copy of the current game state
     * @return chosen legal move
     */
    Move chooseMove(GameState state);

    /**
     * Returns telemetry from the most recent call to {@link #chooseMove(GameState)}.
     */
    SearchStats getLastSearchStats();

    /**
     * Human-readable agent name for UI and experiment tables.
     */
    String getName();

    /**
     * Returns the difficulty tier represented by this agent.
     */
    AILevel getLevel();
}
