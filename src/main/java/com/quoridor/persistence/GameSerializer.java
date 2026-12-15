package com.quoridor.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.quoridor.model.GameState;

/**
 * Converts {@link GameState} to and from formatted JSON strings using Gson (Section 5).
 * <p>
 * Assigned to: <b>Mark</b>
 */
public class GameSerializer {

    private final Gson gson;

    public GameSerializer() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * Serializes {@code state} into a JSON string.
     */
    public String toJson(GameState state) {
        // TODO(Mark):
        //  1. Map GameState -> SaveData (config, players, placedWalls, currentPlayerIndex, turnCount, winner, timestamp).
        //  2. Return gson.toJson(saveData).
        throw new UnsupportedOperationException("TODO(Mark): Implement GameSerializer.toJson");
    }

    /**
     * Deserializes a JSON string back into a validated {@link GameState}.
     */
    public GameState fromJson(String json) {
        // TODO(Mark):
        //  1. Parse SaveData via gson.fromJson(json, SaveData.class).
        //  2. Validate non-null fields, schemaVersion, boardSize, players, and placedWalls.
        //  3. Reconstruct GameConfig, Board, List<Player>, and GameState.
        throw new UnsupportedOperationException("TODO(Mark): Implement GameSerializer.fromJson");
    }
}
