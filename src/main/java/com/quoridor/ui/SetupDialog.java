package com.quoridor.ui;

import com.quoridor.ai.AILevel;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import com.quoridor.model.PlayerId;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.EnumMap;
import java.util.Map;

/**
 * Modal dialog configuring Game Mode (HvH, HvAI, AIvAI, 4-Player), AI difficulty,
 * 4-Player Human/AI lineup, First Turn, Board Size (5, 7, 9, 11), and Wall Count (0–20).
 * @author Andro
 */
public class SetupDialog extends Dialog<GameConfig> {

    private record LineupOption(String label, int aiCount) {
        @Override public String toString() { return label; }
    }

    private static final String FIRST_HUMAN = "Player 1 (P1)";
    private static final String FIRST_AI = "AI / Player 2";

    private final ComboBox<GameMode> modeCombo = new ComboBox<>();
    private final Label aiLevelLabel = new Label("AI Difficulty:");
    private final ComboBox<AILevel> aiLevelCombo = new ComboBox<>();
    private final ComboBox<String> firstTurnCombo = new ComboBox<>();
    private final ComboBox<Integer> boardSizeCombo = new ComboBox<>();
    private final Spinner<Integer> wallCountSpinner = new Spinner<>(0, 20, GameConfig.DEFAULT_TWO_PLAYER_WALLS);
    private final Label extraRowLabel = new Label("4-Player Lineup:");
    private final ComboBox<LineupOption> fourPlayerLineupCombo = new ComboBox<>();
    private final ComboBox<AILevel> p2AiLevelCombo = new ComboBox<>();

    public SetupDialog() {
        setTitle("New Quoridor Match");
        setHeaderText("Configure Game Mode, AI Difficulty & Board Settings");
        setResizable(true);
        initializeControls();
        buildResultConverter();
    }

    private void initializeControls() {
        modeCombo.getItems().addAll(GameMode.values());
        modeCombo.setValue(GameMode.HUMAN_VS_AI);
        aiLevelCombo.getItems().addAll(AILevel.values());
        aiLevelCombo.setValue(AILevel.MEDIUM);
        p2AiLevelCombo.getItems().addAll(AILevel.values());
        p2AiLevelCombo.setValue(AILevel.HARD);
        firstTurnCombo.getItems().addAll(FIRST_HUMAN, FIRST_AI);
        firstTurnCombo.setValue(FIRST_HUMAN);
        boardSizeCombo.getItems().addAll(5, 7, 9, 11);
        boardSizeCombo.setValue(GameConfig.DEFAULT_BOARD_SIZE);
        wallCountSpinner.setEditable(true);

        fourPlayerLineupCombo.getItems().addAll(
                new LineupOption("1 Human vs 3 AI (P1 Human; P2-P4 AI)", 3),
                new LineupOption("2 Human vs 2 AI (P1-P2 Human; P3-P4 AI)", 2),
                new LineupOption("3 Human vs 1 AI (P1-P3 Human; P4 AI)", 1),
                new LineupOption("4 Human (Hotseat, 0 AI)", 0),
                new LineupOption("0 Human vs 4 AI (Watch Match)", 4));
        fourPlayerLineupCombo.setValue(fourPlayerLineupCombo.getItems().get(0));

        modeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            wallCountSpinner.getValueFactory().setValue(
                    newVal == GameMode.FOUR_PLAYER ? GameConfig.DEFAULT_FOUR_PLAYER_WALLS : GameConfig.DEFAULT_TWO_PLAYER_WALLS);
            updateControlStates();
            if (getDialogPane().getScene() != null && getDialogPane().getScene().getWindow() != null) {
                getDialogPane().getScene().getWindow().sizeToScene();
            }
        });
        fourPlayerLineupCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateControlStates());
        updateControlStates();

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        // Stack 4P lineup and P2 AI selector in row 5 so the dialog never shifts or clips OK/Cancel.
        StackPane extraRowControl = new StackPane(fourPlayerLineupCombo, p2AiLevelCombo);
        StackPane.setAlignment(fourPlayerLineupCombo, Pos.CENTER_LEFT);
        StackPane.setAlignment(p2AiLevelCombo, Pos.CENTER_LEFT);

        addRow(grid, 0, new Label("Game Mode:"), modeCombo);
        addRow(grid, 1, aiLevelLabel, aiLevelCombo);
        addRow(grid, 2, new Label("First Turn:"), firstTurnCombo);
        addRow(grid, 3, new Label("Board Size:"), boardSizeCombo);
        addRow(grid, 4, new Label("Walls Per Player:"), wallCountSpinner);
        addRow(grid, 5, extraRowLabel, extraRowControl);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        getDialogPane().setMinWidth(Region.USE_PREF_SIZE);
        getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
    }

    private static void addRow(GridPane grid, int row, Node label, Node control) {
        grid.add(label, 0, row);
        grid.add(control, 1, row);
    }

    private void updateControlStates() {
        GameMode mode = modeCombo.getValue();
        boolean isFourPlayer = (mode == GameMode.FOUR_PLAYER), isAiVsAi = (mode == GameMode.AI_VS_AI);
        aiLevelLabel.setText(isAiVsAi ? "P1 AI (Bottom):" : "AI Difficulty:");
        extraRowLabel.setText(isAiVsAi ? "P2 AI (Top):" : "4-Player Lineup:");
        extraRowLabel.setVisible(isFourPlayer || isAiVsAi);
        extraRowLabel.setDisable(!(isFourPlayer || isAiVsAi));
        fourPlayerLineupCombo.setVisible(isFourPlayer);
        fourPlayerLineupCombo.setDisable(!isFourPlayer);
        p2AiLevelCombo.setVisible(isAiVsAi);
        p2AiLevelCombo.setDisable(!isAiVsAi);

        int fourPlayerAiCount = fourPlayerLineupCombo.getValue().aiCount();
        aiLevelCombo.setDisable(!(mode == GameMode.HUMAN_VS_AI || isAiVsAi || (isFourPlayer && fourPlayerAiCount > 0)));
        boolean allowFirstTurn = (mode == GameMode.HUMAN_VS_AI || isAiVsAi
                || (isFourPlayer && fourPlayerAiCount >= 1 && fourPlayerAiCount <= 3));
        firstTurnCombo.setDisable(!allowFirstTurn);
        if (!allowFirstTurn) firstTurnCombo.setValue(FIRST_HUMAN);
    }

    private void buildResultConverter() {
        setResultConverter(button -> {
            if (button != ButtonType.OK) return null;
            wallCountSpinner.increment(0); // Commit manually typed text in the editable spinner.
            GameMode mode = modeCombo.getValue();
            AILevel aiLevel = aiLevelCombo.getValue();
            int boardSize = boardSizeCombo.getValue(), walls = wallCountSpinner.getValue();
            boolean aiFirst = (!firstTurnCombo.isDisabled() && FIRST_AI.equals(firstTurnCombo.getValue()));
            Map<PlayerId, AILevel> levels = new EnumMap<>(PlayerId.class);
            switch (mode) {
                case HUMAN_VS_HUMAN -> {}
                case HUMAN_VS_AI -> levels.put(PlayerId.P2, aiLevel);
                case AI_VS_AI -> { levels.put(PlayerId.P1, aiLevel); levels.put(PlayerId.P2, p2AiLevelCombo.getValue()); }
                case FOUR_PLAYER -> {
                    int aiCount = fourPlayerLineupCombo.getValue().aiCount(), humanCount = 4 - aiCount;
                    for (int i = humanCount; i < 4; i++) levels.put(PlayerId.forIndex(i), aiLevel);
                    return GameConfig.standardFourPlayer(boardSize, walls, levels,
                            (aiFirst && aiCount >= 1 && aiCount <= 3) ? humanCount : 0);
                }
            }
            return new GameConfig(boardSize, 2, walls, mode, levels, aiFirst ? 1 : 0);
        });
    }
}
