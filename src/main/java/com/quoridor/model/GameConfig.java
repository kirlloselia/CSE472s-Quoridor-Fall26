package com.quoridor.model;

import com.quoridor.ai.AILevel;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable game configuration supporting standard 9x9 2-player Quoridor
 * as well as bonus 4-player mode and custom odd board sizes / wall counts.
 * <p>
 * Assigned to: <b>Kirllos</b>
 */
public final class GameConfig {

    public static final int DEFAULT_BOARD_SIZE = 9;
    public static final int DEFAULT_TWO_PLAYER_WALLS = 10;
    public static final int DEFAULT_FOUR_PLAYER_WALLS = 5;

    private final int boardSize;
    private final int playerCount;
    private final int wallsPerPlayer;
    private final GameMode gameMode;
    private final Map<PlayerId, AILevel> aiLevels;

    public GameConfig(
            int boardSize,
            int playerCount,
            int wallsPerPlayer,
            GameMode gameMode,
            Map<PlayerId, AILevel> aiLevels) {
        // TODO(Kirllos): Validate configuration constraints:
        //  1. boardSize must be >= 5 and odd (e.g., 5, 7, 9, 11).
        //  2. playerCount must be 2 or 4.
        //  3. wallsPerPlayer must be >= 0.
        //  4. If gameMode == HUMAN_VS_AI, P2 should have a non-null AILevel in aiLevels.
        this.boardSize = boardSize;
        this.playerCount = playerCount;
        this.wallsPerPlayer = wallsPerPlayer;
        this.gameMode = Objects.requireNonNull(gameMode, "gameMode must not be null");
        this.aiLevels = aiLevels == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new EnumMap<>(aiLevels));
    }

    /**
     * Factory for standard 9x9, 2-player, 10-wall configuration.
     */
    public static GameConfig standardTwoPlayer(GameMode mode, AILevel p2AiLevel) {
        Map<PlayerId, AILevel> levels = new EnumMap<>(PlayerId.class);
        if (mode == GameMode.HUMAN_VS_AI && p2AiLevel != null) {
            levels.put(PlayerId.P2, p2AiLevel);
        } else if (mode == GameMode.AI_VS_AI && p2AiLevel != null) {
            levels.put(PlayerId.P1, p2AiLevel);
            levels.put(PlayerId.P2, p2AiLevel);
        }
        return new GameConfig(DEFAULT_BOARD_SIZE, 2, DEFAULT_TWO_PLAYER_WALLS, mode, levels);
    }

    /**
     * Factory for bonus 4-player configuration (default 5 walls per player).
     */
    public static GameConfig standardFourPlayer(int boardSize, int wallsPerPlayer, Map<PlayerId, AILevel> aiLevels) {
        return new GameConfig(boardSize, 4, wallsPerPlayer, GameMode.FOUR_PLAYER, aiLevels);
    }

    public int getBoardSize() {
        return boardSize;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public int getWallsPerPlayer() {
        return wallsPerPlayer;
    }

    public GameMode getGameMode() {
        return gameMode;
    }

    public Map<PlayerId, AILevel> getAiLevels() {
        return aiLevels;
    }
}
