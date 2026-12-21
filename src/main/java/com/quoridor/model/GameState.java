package com.quoridor.model;

import com.quoridor.ai.AILevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Complete mutable snapshot of a Quoridor match (2P, 4P, and custom board sizes).
 * @author Kirllos
 */
public class GameState {

    private final GameConfig config;
    private final Board board;
    private final List<Player> players;
    private int currentPlayerIndex, turnCount;
    private PlayerId winner;

    public GameState(GameConfig config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
        this.board = new Board(config.getBoardSize());
        this.players = new ArrayList<>(config.getPlayerCount());
        this.currentPlayerIndex = config.getStartingPlayerIndex();
        int size = config.getBoardSize();
        for (int i = 0; i < config.getPlayerCount(); i++) {
            PlayerId id = PlayerId.forIndex(i);
            AILevel ai = config.getAiLevels().get(id);
            players.add(new Player(id, id.startingPosition(size), config.getWallsPerPlayer(), ai == null, ai));
        }
    }

    /** Copy/deserialization constructor used by {@link #copy()} and {@code GameSerializer}. */
    public GameState(GameConfig config, Board board, List<Player> players,
                     int currentPlayerIndex, int turnCount, PlayerId winner) {
        this.config = Objects.requireNonNull(config);
        this.board = Objects.requireNonNull(board);
        this.players = new ArrayList<>(Objects.requireNonNull(players));
        this.currentPlayerIndex = currentPlayerIndex;
        this.turnCount = turnCount;
        this.winner = winner;
    }

    public GameConfig getConfig() { return config; }
    public Board getBoard() { return board; }
    public List<Player> getAllPlayers() { return Collections.unmodifiableList(players); }
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public int getTurnCount() { return turnCount; }
    public Player getCurrentPlayer() { return players.get(currentPlayerIndex); }
    public boolean isTerminal() { return winner != null; }
    public PlayerId getWinner() { return winner; }

    public Player getPlayer(PlayerId id) {
        for (Player p : players) if (p.getId() == id) return p;
        throw new IllegalArgumentException("Player not found in this game: " + id);
    }

    public Player getOpponent(PlayerId id) {
        if (players.size() != 2) throw new IllegalStateException("getOpponent is only valid for 2-player games");
        return players.get(0).getId() == id ? players.get(1) : players.get(0);
    }

    public GameState applyMove(Move move) {
        Objects.requireNonNull(move, "move must not be null");
        if (isTerminal()) throw new IllegalStateException("Cannot apply move after game is already over");
        Player current = getCurrentPlayer();
        if (move.isPawnMove()) {
            Position target = move.getTargetPosition();
            current.moveTo(target);
            if (current.getId().isGoal(target, board.getSize())) winner = current.getId();
        } else {
            board.placeWall(move.getWall());
            current.decrementWalls();
        }
        turnCount++;
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        return this;
    }

    /** Reverts the last applied move in place so AI search avoids cloning at every node. */
    public void undoMove(Move move, Position previousPosition, PlayerId previousWinner) {
        Objects.requireNonNull(move, "move must not be null");
        currentPlayerIndex = (currentPlayerIndex - 1 + players.size()) % players.size();
        turnCount--;
        winner = previousWinner;
        Player prev = players.get(currentPlayerIndex);
        if (move.isPawnMove()) prev.moveTo(previousPosition);
        else { board.removeWall(move.getWall()); prev.incrementWalls(); }
    }

    public GameState copy() {
        List<Player> copied = new ArrayList<>(players.size());
        for (Player p : players) copied.add(p.copy());
        return new GameState(config, board.copy(), copied, currentPlayerIndex, turnCount, winner);
    }
}
