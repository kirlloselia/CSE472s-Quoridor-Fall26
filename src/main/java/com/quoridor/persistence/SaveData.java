package com.quoridor.persistence;

import com.quoridor.ai.AILevel;
import com.quoridor.model.GameMode;
import com.quoridor.model.Orientation;
import com.quoridor.model.PlayerId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Bonus Save/Load DTO serialized to/from JSON by {@link GameSerializer} via Gson.
 * Keeps no-arg constructors for clean Gson deserialization.
 * @author George
 */
public class SaveData {

    public int schemaVersion = 1, boardSize, playerCount, wallsPerPlayer, startingPlayerIndex, currentPlayerIndex, turnCount;
    public String savedAtIso;
    public GameMode gameMode;
    public Map<PlayerId, AILevel> aiLevels;
    public PlayerId winner;
    public List<PlayerRecord> players = new ArrayList<>();
    public List<WallRecord> placedWalls = new ArrayList<>();

    public static class PlayerRecord {
        public PlayerId id;
        public int row, col, wallsRemaining;
        public boolean human;
        public AILevel aiLevel;

        public PlayerRecord() {}
        public PlayerRecord(PlayerId id, int row, int col, int wallsRemaining, boolean human, AILevel aiLevel) {
            this.id = id; this.row = row; this.col = col;
            this.wallsRemaining = wallsRemaining; this.human = human; this.aiLevel = aiLevel;
        }
    }

    public static class WallRecord {
        public int row, col;
        public Orientation orientation;

        public WallRecord() {}
        public WallRecord(int row, int col, Orientation orientation) {
            this.row = row; this.col = col; this.orientation = orientation;
        }
    }
}
