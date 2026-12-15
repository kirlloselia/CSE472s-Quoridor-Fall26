package com.quoridor.persistence;

import com.quoridor.ai.AILevel;
import com.quoridor.model.GameMode;
import com.quoridor.model.Orientation;
import com.quoridor.model.PlayerId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Bonus Save/Load DTO serialized to/from JSON by {@link GameSerializer} via Gson (Section 5).
 * Uses plain fields and simple nested records/classes for clean Gson compatibility.
 * <p>
 * Assigned to: <b>Mark</b>
 */
public class SaveData {

    public int schemaVersion = 1;
    public String savedAtIso;
    public int boardSize;
    public int playerCount;
    public int wallsPerPlayer;
    public GameMode gameMode;
    public Map<PlayerId, AILevel> aiLevels;
    public int currentPlayerIndex;
    public int turnCount;
    public PlayerId winner;
    public List<PlayerRecord> players = new ArrayList<>();
    public List<WallRecord> placedWalls = new ArrayList<>();

    public static class PlayerRecord {
        public PlayerId id;
        public int row;
        public int col;
        public int wallsRemaining;
        public boolean human;
        public AILevel aiLevel;
    }

    public static class WallRecord {
        public int row;
        public int col;
        public Orientation orientation;
    }
}
