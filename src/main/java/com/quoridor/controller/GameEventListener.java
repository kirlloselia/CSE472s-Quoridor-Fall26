package com.quoridor.controller;

import com.quoridor.ai.SearchStats;
import com.quoridor.model.GameState;
import com.quoridor.model.PlayerId;

/**
 * Observer interface implemented by the UI ({@code MainWindow}) to react to game state changes.
 * Implementations should marshal UI mutations onto the JavaFX Application Thread when needed.
 * @author Ahmed
 */
public interface GameEventListener {

    void onStateChanged(GameState newState);

    void onInvalidMove(String reason);

    void onStatusMessage(String message);

    void onAIThinking(boolean thinking, SearchStats lastStats);

    void onGameOver(PlayerId winner);
}
