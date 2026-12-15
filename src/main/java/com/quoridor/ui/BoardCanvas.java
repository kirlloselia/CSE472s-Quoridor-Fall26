package com.quoridor.ui;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import javafx.scene.canvas.Canvas;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Custom JavaFX {@link Canvas} rendering the Quoridor board, pawns, walls,
 * legal pawn move highlights, and interactive wall hover previews (Section 3.2).
 * <p>
 * Assigned to: <b>Andro</b>
 */
public class BoardCanvas extends Canvas {

    public enum InteractionMode {
        MOVE_PAWN,
        PLACE_WALL
    }

    private GameState gameState;
    private List<Position> legalPawnMoves = Collections.emptyList();
    private InteractionMode interactionMode = InteractionMode.MOVE_PAWN;
    private Orientation wallOrientation = Orientation.HORIZONTAL;
    private Wall hoveredWall;
    private boolean hoveredWallValid;
    private Consumer<Move> onMoveSelected;

    public BoardCanvas(double size) {
        super(size, size);
        setupMouseHandlers();
    }

    public void setOnMoveSelected(Consumer<Move> onMoveSelected) {
        this.onMoveSelected = onMoveSelected;
    }

    public void setInteractionMode(InteractionMode mode) {
        this.interactionMode = mode;
        this.hoveredWall = null;
        redraw();
    }

    public InteractionMode getInteractionMode() {
        return interactionMode;
    }

    public Orientation getWallOrientation() {
        return wallOrientation;
    }

    public void toggleWallOrientation() {
        this.wallOrientation = this.wallOrientation.opposite();
        redraw();
    }

    /**
     * Updates the rendered state and highlights legal pawn moves for the active human player.
     */
    public void updateState(GameState state, List<Position> legalPawnMoves) {
        this.gameState = state;
        this.legalPawnMoves = legalPawnMoves == null ? Collections.emptyList() : legalPawnMoves;
        redraw();
    }

    private void setupMouseHandlers() {
        // TODO(Andro):
        //  1. setOnMouseMoved: when interactionMode == PLACE_WALL, compute hoveredWall via BoardCoordinateMapper,
        //     check validity, and call redraw() to show green/red preview.
        //  2. setOnMouseClicked:
        //     - Right-click (Secondary button) toggles wall orientation.
        //     - Left-click in MOVE_PAWN mode emits Move.pawnMove(pos) via onMoveSelected if clicked on a cell.
        //     - Left-click in PLACE_WALL mode emits Move.wallPlacement(wall) via onMoveSelected.
    }

    /**
     * Renders the board squares, goal-edge indicators, placed walls, legal-move dots,
     * hovered wall preview, and pawns (2P or 4P).
     */
    public void redraw() {
        // TODO(Andro): Implement GraphicsContext2D rendering using BoardCoordinateMapper:
        //  1. Clear background & draw board frame.
        //  2. Draw N x N cells with subtle goal-row/col tinting for P1..P4.
        //  3. Highlight legalPawnMoves for the active human player.
        //  4. Draw all placed walls from gameState.getBoard().getPlacedWalls().
        //  5. Draw hoveredWall preview (semi-transparent green if valid, red if illegal).
        //  6. Draw pawns with distinct colors/initials for P1, P2, P3, P4 and active turn ring.
    }
}
