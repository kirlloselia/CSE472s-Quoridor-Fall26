package com.quoridor.model;

import com.quoridor.ai.AILevel;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable game configuration for standard 9x9 2P, bonus 4P, and custom board sizes / walls.
 * @author Kirllos
 */
public final class GameConfig {

    public static final int DEFAULT_BOARD_SIZE = 9;
    public static final int DEFAULT_TWO_PLAYER_WALLS = 10;
    public static final int DEFAULT_FOUR_PLAYER_WALLS = 5;

    private final int boardSize, playerCount, wallsPerPlayer, startingPlayerIndex;
    private final GameMode gameMode;
    private final Map<PlayerId, AILevel> aiLevels;

    public GameConfig(int boardSize, int playerCount, int wallsPerPlayer, GameMode gameMode, Map<PlayerId, AILevel> aiLevels) {
        this(boardSize, playerCount, wallsPerPlayer, gameMode, aiLevels, 0);
    }

    public GameConfig(int boardSize, int playerCount, int wallsPerPlayer, GameMode gameMode,
                      Map<PlayerId, AILevel> aiLevels, int startingPlayerIndex) {
        if (boardSize < 5 || boardSize % 2 == 0) throw new IllegalArgumentException("boardSize must be an odd integer >= 5, got: " + boardSize);
        if (playerCount != 2 && playerCount != 4) throw new IllegalArgumentException("playerCount must be 2 or 4, got: " + playerCount);
        if (wallsPerPlayer < 0) throw new IllegalArgumentException("wallsPerPlayer must be >= 0, got: " + wallsPerPlayer);
        if (startingPlayerIndex < 0 || startingPlayerIndex >= playerCount) {
            throw new IllegalArgumentException("startingPlayerIndex must be in [0, " + (playerCount - 1) + "], got: " + startingPlayerIndex);
        }
        this.gameMode = Objects.requireNonNull(gameMode, "gameMode must not be null");
        Map<PlayerId, AILevel> temp = new EnumMap<>(PlayerId.class);
        if (aiLevels != null) temp.putAll(aiLevels);
        this.aiLevels = Collections.unmodifiableMap(temp);
        if (gameMode == GameMode.HUMAN_VS_AI && !this.aiLevels.containsKey(PlayerId.P2)) {
            throw new IllegalArgumentException("HUMAN_VS_AI mode requires an AILevel for P2");
        }
        this.boardSize = boardSize;
        this.playerCount = playerCount;
        this.wallsPerPlayer = wallsPerPlayer;
        this.startingPlayerIndex = startingPlayerIndex;
    }

    public static GameConfig standardTwoPlayer(GameMode mode, AILevel p2AiLevel) {
        return standardTwoPlayer(mode, p2AiLevel, 0);
    }

    public static GameConfig standardTwoPlayer(GameMode mode, AILevel p2AiLevel, int startingPlayerIndex) {
        Map<PlayerId, AILevel> levels = new EnumMap<>(PlayerId.class);
        if (mode == GameMode.HUMAN_VS_AI && p2AiLevel != null) {
            levels.put(PlayerId.P2, p2AiLevel);
        } else if (mode == GameMode.AI_VS_AI && p2AiLevel != null) {
            levels.put(PlayerId.P1, p2AiLevel);
            levels.put(PlayerId.P2, p2AiLevel);
        }
        return new GameConfig(DEFAULT_BOARD_SIZE, 2, DEFAULT_TWO_PLAYER_WALLS, mode, levels, startingPlayerIndex);
    }

    public static GameConfig standardFourPlayer(int boardSize, int wallsPerPlayer, Map<PlayerId, AILevel> aiLevels) {
        return standardFourPlayer(boardSize, wallsPerPlayer, aiLevels, 0);
    }

    public static GameConfig standardFourPlayer(int boardSize, int wallsPerPlayer, Map<PlayerId, AILevel> aiLevels, int startingPlayerIndex) {
        return new GameConfig(boardSize, 4, wallsPerPlayer, GameMode.FOUR_PLAYER, aiLevels, startingPlayerIndex);
    }

    public int getBoardSize() { return boardSize; }
    public int getPlayerCount() { return playerCount; }
    public int getWallsPerPlayer() { return wallsPerPlayer; }
    public GameMode getGameMode() { return gameMode; }
    public Map<PlayerId, AILevel> getAiLevels() { return aiLevels; }
    public int getStartingPlayerIndex() { return startingPlayerIndex; }
}
