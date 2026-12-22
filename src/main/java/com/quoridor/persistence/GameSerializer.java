package com.quoridor.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.quoridor.model.Board;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameState;
import com.quoridor.model.Player;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Converts {@link GameState} to and from formatted JSON strings using Gson.
 * @author George
 */
public class GameSerializer {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public String toJson(GameState state) {
        Objects.requireNonNull(state, "state must not be null");
        SaveData data = new SaveData();
        GameConfig cfg = state.getConfig();
        data.schemaVersion = 1;
        data.savedAtIso = Instant.now().toString();
        data.boardSize = cfg.getBoardSize();
        data.playerCount = cfg.getPlayerCount();
        data.wallsPerPlayer = cfg.getWallsPerPlayer();
        data.gameMode = cfg.getGameMode();
        data.aiLevels = cfg.getAiLevels();
        data.startingPlayerIndex = cfg.getStartingPlayerIndex();
        data.currentPlayerIndex = state.getCurrentPlayerIndex();
        data.turnCount = state.getTurnCount();
        data.winner = state.getWinner();
        for (Player p : state.getAllPlayers()) {
            data.players.add(new SaveData.PlayerRecord(p.getId(), p.getPosition().row(), p.getPosition().col(),
                    p.getWallsRemaining(), p.isHuman(), p.getAiLevel()));
        }
        for (Wall w : state.getBoard().getPlacedWalls()) {
            data.placedWalls.add(new SaveData.WallRecord(w.row(), w.col(), w.orientation()));
        }
        return gson.toJson(data);
    }

    public GameState fromJson(String json) {
        require(json != null && !json.isBlank(), "Save JSON is empty");
        SaveData data = gson.fromJson(json, SaveData.class);
        require(data != null, "Failed to parse SaveData JSON");
        require(data.schemaVersion == 1, "Unsupported save schemaVersion: " + data.schemaVersion);
        require(data.gameMode != null, "Missing gameMode in save data");
        require(data.players != null && data.players.size() == data.playerCount, "Invalid players list in save data");
        require(data.currentPlayerIndex >= 0 && data.currentPlayerIndex < data.playerCount,
                "Invalid currentPlayerIndex: " + data.currentPlayerIndex);

        int startIdx = (data.startingPlayerIndex >= 0 && data.startingPlayerIndex < data.playerCount) ? data.startingPlayerIndex : 0;
        GameConfig config = new GameConfig(data.boardSize, data.playerCount, data.wallsPerPlayer, data.gameMode, data.aiLevels, startIdx);
        Board board = new Board(data.boardSize);
        if (data.placedWalls != null) {
            for (SaveData.WallRecord wr : data.placedWalls) {
                require(wr != null && wr.orientation != null, "Invalid wall record in save data");
                board.placeWall(new Wall(wr.row, wr.col, wr.orientation));
            }
        }
        List<Player> players = new ArrayList<>(data.playerCount);
        for (SaveData.PlayerRecord pr : data.players) {
            require(pr != null && pr.id != null, "Invalid player record in save data");
            Position pos = new Position(pr.row, pr.col);
            require(board.isWithinBounds(pos), "Player position out of bounds: " + pos);
            players.add(new Player(pr.id, pos, pr.wallsRemaining, pr.human, pr.aiLevel));
        }
        return new GameState(config, board, players, data.currentPlayerIndex, data.turnCount, data.winner);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalArgumentException(message);
    }
}
