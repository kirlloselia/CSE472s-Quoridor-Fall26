package com.quoridor.model;

import com.quoridor.ai.AILevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Complete mutable snapshot of a Quoridor match at a given ply.
 * Supports 2-player and bonus 4-player modes plus custom board sizes.
 * @author Kirllos
 */
public class GameState {

    private final GameConfig config;
    private final Board board;
    private final List<Player> players;
    private int currentPlayerIndex;
    private int turnCount;
    private PlayerId winner;

    public GameState(GameConfig config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
        this.board = new Board(config.getBoardSize());
        this.players = new ArrayList<>(config.getPlayerCount());
        this.currentPlayerIndex = config.getStartingPlayerIndex();
        this.turnCount = 0;
        this.winner = null;
        initializePlayers(config);
    }

    /**
     * Copy/deserialization constructor used by {@link #copy()} and {@code GameSerializer}.
     */
    public GameState(
            GameConfig config,
            Board board,
            List<Player> players,
            int currentPlayerIndex,
            int turnCount,
            PlayerId winner) {
        this.config = Objects.requireNonNull(config);
        this.board = Objects.requireNonNull(board);
        this.players = new ArrayList<>(Objects.requireNonNull(players));
        this.currentPlayerIndex = currentPlayerIndex;
        this.turnCount = turnCount;
        this.winner = winner;
    }

    private void initializePlayers(GameConfig config) {
        int size = config.getBoardSize();
        // A player is human unless an AI level was explicitly assigned to their slot.
        for (int i = 0; i < config.getPlayerCount(); i++) {
            PlayerId id = PlayerId.forIndex(i);
            AILevel aiLevel = config.getAiLevels().get(id);
            boolean human = (aiLevel == null);
            players.add(new Player(id, id.startingPosition(size), config.getWallsPerPlayer(), human, aiLevel));
        }
    }

    public GameConfig getConfig() {
        return config;
    }

    public Board getBoard() {
        return board;
    }

    public List<Player> getAllPlayers() {
        return Collections.unmodifiableList(players);
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public int getTurnCount() {
        return turnCount;
    }

    /**
     * Returns the {@link Player} whose turn it currently is.
     */
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    /**
     * Looks up a player by {@link PlayerId}.
     */
    public Player getPlayer(PlayerId id) {
        for (Player player : players) {
            if (player.getId() == id) {
                return player;
            }
        }
        throw new IllegalArgumentException("Player not found in this game: " + id);
    }

    /**
     * Convenience helper for 2-player AI code: returns the opposing {@link Player}.
     */
    public Player getOpponent(PlayerId id) {
        if (players.size() != 2) {
            throw new IllegalStateException("getOpponent is only valid for 2-player games");
        }
        return players.get(0).getId() == id ? players.get(1) : players.get(0);
    }

    /**
     * Applies an already-validated {@link Move} to this state and returns {@code this}.
     */
    public GameState applyMove(Move move) {
        Objects.requireNonNull(move, "move must not be null");
        if (isTerminal()) {
            throw new IllegalStateException("Cannot apply move after game is already over");
        }
        Player current = getCurrentPlayer();
        if (move.isPawnMove()) {
            Position target = move.getTargetPosition();
            current.moveTo(target);
            if (current.getId().isGoal(target, board.getSize())) {
                winner = current.getId();
            }
        } else {
            board.placeWall(move.getWall());
            current.decrementWalls();
        }
        turnCount++;
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        return this;
    }

    /**
     * Reverts the last applied {@link Move} in place so AI search can avoid cloning states at every node.
     */
    public void undoMove(Move move, Position previousPosition, PlayerId previousWinner) {
        Objects.requireNonNull(move, "move must not be null");
        currentPlayerIndex = (currentPlayerIndex - 1 + players.size()) % players.size();
        turnCount--;
        winner = previousWinner;
        Player prevPlayer = players.get(currentPlayerIndex);
        if (move.isPawnMove()) {
            prevPlayer.moveTo(previousPosition);
        } else {
            board.removeWall(move.getWall());
            prevPlayer.incrementWalls();
        }
    }

    public boolean isTerminal() {
        return winner != null;
    }

    public PlayerId getWinner() {
        return winner;
    }

    /**
     * Creates a completely independent deep copy of this {@link GameState}.
     */
    public GameState copy() {
        List<Player> copiedPlayers = new ArrayList<>(players.size());
        for (Player p : players) {
            copiedPlayers.add(p.copy());
        }
        return new GameState(config, board.copy(), copiedPlayers, currentPlayerIndex, turnCount, winner);
    }
}
