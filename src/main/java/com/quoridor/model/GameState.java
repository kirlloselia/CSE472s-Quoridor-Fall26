package com.quoridor.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Complete mutable snapshot of a Quoridor match at a given ply.
 * Supports 2-player and bonus 4-player modes plus custom board sizes.
 * <p>
 * Assigned to: <b>Kirllos</b>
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
        this.players = new ArrayList<>();
        this.currentPlayerIndex = 0;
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
        // TODO(Kirllos): Initialize 2 players (P1, P2) or 4 players (P1..P4) using
        //  PlayerId.forIndex(i), startingPosition(config.getBoardSize()),
        //  config.getWallsPerPlayer(), human vs AI flags from config.getGameMode() & config.getAiLevels().
        throw new UnsupportedOperationException("TODO(Kirllos): Implement GameState.initializePlayers");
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
        // TODO(Kirllos): Return players.get(currentPlayerIndex).
        throw new UnsupportedOperationException("TODO(Kirllos): Implement GameState.getCurrentPlayer");
    }

    /**
     * Looks up a player by {@link PlayerId}.
     */
    public Player getPlayer(PlayerId id) {
        // TODO(Kirllos): Find and return matching Player, or throw IllegalArgumentException.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement GameState.getPlayer");
    }

    /**
     * Convenience helper for 2-player AI code: returns the opposing {@link Player}.
     */
    public Player getOpponent(PlayerId id) {
        // TODO(Kirllos): For 2-player games return the other player (P1 <-> P2).
        throw new UnsupportedOperationException("TODO(Kirllos): Implement GameState.getOpponent");
    }

    /**
     * Applies an already-validated {@link Move} to this state (or returns a new state; keep contract consistent).
     * This method mutates {@code this} and returns {@code this} for fluent chaining on {@link #copy()}.
     *
     * @param move a legal move
     * @return this updated GameState
     */
    public GameState applyMove(Move move) {
        // TODO(Kirllos):
        //  1. Reject if isTerminal() is already true.
        //  2. If move.isPawnMove(): move current player's pawn to move.getTargetPosition();
        //     if currentPlayer.getId().isGoal(target, board.getSize()), set winner = currentPlayer.getId().
        //  3. If move.isWallPlacement(): board.placeWall(move.getWall()) and currentPlayer.decrementWalls().
        //  4. Increment turnCount and advance currentPlayerIndex = (currentPlayerIndex + 1) % players.size().
        //  5. Return this.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement GameState.applyMove");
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
        // TODO(Kirllos): Deep-copy board and every Player in players, then construct a new GameState.
        throw new UnsupportedOperationException("TODO(Kirllos): Implement GameState.copy");
    }
}
