package com.quoridor.ui;

import com.quoridor.model.GameState;
import com.quoridor.model.Move;
import com.quoridor.model.Orientation;
import com.quoridor.model.Player;
import com.quoridor.model.PlayerId;
import com.quoridor.model.Position;
import com.quoridor.model.Wall;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Custom JavaFX {@link Canvas} rendering the Quoridor board, pawns, walls,
 * legal pawn move highlights, and interactive wall hover previews.
 * @author Andro
 */
public class BoardCanvas extends Canvas {

    public enum InteractionMode { MOVE_PAWN, PLACE_WALL }

    private GameState gameState;
    private List<Position> legalPawnMoves = Collections.emptyList();
    private InteractionMode interactionMode = InteractionMode.MOVE_PAWN;
    private Orientation wallOrientation = Orientation.HORIZONTAL;
    private Wall hoveredWall;
    private boolean hoveredWallValid;
    private double lastMouseX = -1, lastMouseY = -1;
    private Consumer<Move> onMoveSelected;
    private Predicate<Wall> wallValidityChecker = w -> true;
    private Consumer<Orientation> onOrientationChanged;

    public BoardCanvas(double size) {
        super(size, size);
        setupMouseHandlers();
    }

    public void setOnMoveSelected(Consumer<Move> cb) { this.onMoveSelected = cb; }
    public void setWallValidityChecker(Predicate<Wall> checker) { this.wallValidityChecker = checker != null ? checker : w -> true; }
    public void setOnOrientationChanged(Consumer<Orientation> cb) { this.onOrientationChanged = cb; }
    public void setInteractionMode(InteractionMode mode) { this.interactionMode = mode; this.hoveredWall = null; redraw(); }

    public void toggleWallOrientation() {
        this.wallOrientation = this.wallOrientation.opposite();
        if (onOrientationChanged != null) onOrientationChanged.accept(wallOrientation);
        if (interactionMode == InteractionMode.PLACE_WALL && gameState != null) {
            if (hoveredWall != null) {
                hoveredWall = new Wall(hoveredWall.row(), hoveredWall.col(), wallOrientation);
                hoveredWallValid = wallValidityChecker.test(hoveredWall);
            } else if (lastMouseX >= 0) {
                updateHoverPreview(lastMouseX, lastMouseY);
            }
        }
        redraw();
    }

    public void updateState(GameState state, List<Position> legalPawnMoves) {
        this.gameState = state;
        this.legalPawnMoves = legalPawnMoves == null ? Collections.emptyList() : legalPawnMoves;
        this.hoveredWall = null;
        redraw();
    }

    private void setupMouseHandlers() {
        setOnMouseMoved(e -> {
            lastMouseX = e.getX();
            lastMouseY = e.getY();
            if (interactionMode == InteractionMode.PLACE_WALL && gameState != null && !gameState.isTerminal()) {
                updateHoverPreview(e.getX(), e.getY());
                redraw();
            }
        });
        setOnMouseExited(e -> { hoveredWall = null; redraw(); });
        setOnMouseClicked(e -> {
            if (gameState == null || gameState.isTerminal() || onMoveSelected == null) return;
            if (e.getButton() == MouseButton.SECONDARY) { toggleWallOrientation(); return; }
            if (e.getButton() != MouseButton.PRIMARY) return;
            BoardCoordinateMapper m = mapper();
            if (interactionMode == InteractionMode.MOVE_PAWN) {
                m.pixelToCell(e.getX(), e.getY()).ifPresent(pos -> onMoveSelected.accept(Move.pawnMove(pos)));
            } else {
                m.pixelToWall(e.getX(), e.getY(), wallOrientation).ifPresent(w -> onMoveSelected.accept(Move.wallPlacement(w)));
            }
        });
    }

    private BoardCoordinateMapper mapper() {
        return new BoardCoordinateMapper(Math.min(getWidth(), getHeight()), gameState.getBoard().getSize());
    }

    private void updateHoverPreview(double x, double y) {
        hoveredWall = mapper().pixelToWall(x, y, wallOrientation).orElse(null);
        hoveredWallValid = hoveredWall != null && wallValidityChecker.test(hoveredWall);
    }

    public void redraw() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth(), h = getHeight();
        gc.setFill(Color.web("#161b22"));
        gc.fillRect(0, 0, w, h);
        if (gameState == null) {
            gc.setFill(Color.web("#8b949e"));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", 16));
            gc.fillText("Start a game to display the board", w / 2.0, h / 2.0);
            return;
        }
        int boardSize = gameState.getBoard().getSize();
        BoardCoordinateMapper m = mapper();
        double cell = m.getCellSize(), pad = m.getPadding(), frame = Math.min(w, h) - 2 * (pad - 10);
        gc.setFill(Color.web("#232b35"));
        gc.fillRoundRect(pad - 10, pad - 10, frame, frame, 12, 12);

        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                gc.setFill(cellColor(r, c, boardSize));
                gc.fillRoundRect(m.cellX(c), m.cellY(r), cell, cell, 6, 6);
            }
        }
        if (interactionMode == InteractionMode.MOVE_PAWN) {
            for (Position pos : legalPawnMoves) {
                double x = m.cellX(pos.col()), y = m.cellY(pos.row()), dotR = Math.max(5.0, cell * 0.14);
                gc.setFill(Color.web("#10b981", 0.28));
                gc.fillRoundRect(x, y, cell, cell, 6, 6);
                gc.setStroke(Color.web("#34d399"));
                gc.setLineWidth(2.0);
                gc.strokeRoundRect(x + 1, y + 1, cell - 2, cell - 2, 6, 6);
                gc.setFill(Color.web("#6ee7b7"));
                gc.fillOval(m.cellCenterX(pos) - dotR, m.cellCenterY(pos) - dotR, dotR * 2, dotR * 2);
            }
        }
        for (Wall wall : gameState.getBoard().getPlacedWalls()) {
            drawWall(gc, m, wall, Color.web("#f59e0b"), Color.web("#b45309"));
        }
        if (hoveredWall != null && interactionMode == InteractionMode.PLACE_WALL) {
            drawWall(gc, m, hoveredWall,
                    Color.web(hoveredWallValid ? "#22c55e" : "#ef4444", 0.72),
                    Color.web(hoveredWallValid ? "#86efac" : "#fca5a5"));
        }
        PlayerId activeId = gameState.isTerminal() ? null : gameState.getCurrentPlayer().getId();
        for (Player player : gameState.getAllPlayers()) drawPawn(gc, m, player, player.getId() == activeId);
    }

    private Color cellColor(int r, int c, int boardSize) {
        if (gameState.getConfig().getPlayerCount() == 4) {
            if (c == boardSize - 1) return Color.web("#2b3f36"); // P3 goal edge (East)
            if (c == 0) return Color.web("#3f3828");             // P4 goal edge (West)
        }
        if (r == 0) return Color.web("#2a3c4a");                 // P1 goal edge (North)
        if (r == boardSize - 1) return Color.web("#423034");     // P2 goal edge (South)
        return Color.web("#323d4a");
    }

    private void drawWall(GraphicsContext gc, BoardCoordinateMapper m, Wall wall, Color fill, Color stroke) {
        double cell = m.getCellSize(), gap = m.getGapSize(), span = 2 * cell + gap;
        boolean horiz = wall.orientation() == Orientation.HORIZONTAL;
        double x = m.cellX(wall.col()) + (horiz ? 0 : cell), y = m.cellY(wall.row()) + (horiz ? cell : 0);
        double rectW = horiz ? span : gap, rectH = horiz ? gap : span;
        gc.setFill(fill);
        gc.fillRoundRect(x, y, rectW, rectH, 4, 4);
        gc.setStroke(stroke);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x, y, rectW, rectH, 4, 4);
    }

    private void drawPawn(GraphicsContext gc, BoardCoordinateMapper m, Player player, boolean active) {
        double cx = m.cellCenterX(player.getPosition()), cy = m.cellCenterY(player.getPosition());
        double r = m.getCellSize() * 0.34;
        Color baseColor = switch (player.getId()) {
            case P1 -> Color.web("#38bdf8");
            case P2 -> Color.web("#fb7185");
            case P3 -> Color.web("#34d399");
            case P4 -> Color.web("#facc15");
        };
        if (active) {
            gc.setStroke(Color.web("#ffffff", 0.9));
            gc.setLineWidth(3.0);
            gc.strokeOval(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2);
        }
        gc.setFill(baseColor);
        gc.fillOval(cx - r, cy - r, r * 2, r * 2);
        gc.setStroke(Color.web("#0f172a"));
        gc.setLineWidth(2.0);
        gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
        gc.setFill(Color.web("#0f172a"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, Math.max(10, r * 0.72)));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(player.getId().name(), cx, cy + r * 0.25);
    }
}
