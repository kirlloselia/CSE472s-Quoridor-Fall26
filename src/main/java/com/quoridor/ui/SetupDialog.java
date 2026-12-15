package com.quoridor.ui;

import com.quoridor.ai.AILevel;
import com.quoridor.model.GameConfig;
import com.quoridor.model.GameMode;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Spinner;
import javafx.scene.layout.GridPane;

/**
 * Modal dialog for configuring a new match:
 * <ul>
 *   <li>Game Mode (HvH, HvAI, AIvAI, Bonus 4-Player)</li>
 *   <li>AI Difficulty (Easy Random, Easy Greedy, Medium, Hard, Bonus MCTS)</li>
 *   <li>Bonus Custom Board Size (5, 7, 9, 11) and Custom Wall Count</li>
 * </ul>
 * <p>
 * Assigned to: <b>Andro</b>
 */
public class SetupDialog extends Dialog<GameConfig> {

    private final ComboBox<GameMode> modeCombo = new ComboBox<>();
    private final ComboBox<AILevel> aiLevelCombo = new ComboBox<>();
    private final ComboBox<Integer> boardSizeCombo = new ComboBox<>();
    private final Spinner<Integer> wallCountSpinner = new Spinner<>(0, 20, GameConfig.DEFAULT_TWO_PLAYER_WALLS);

    public SetupDialog() {
        setTitle("New Quoridor Match");
        setHeaderText("Configure Game Mode, AI Difficulty & Board Settings");
        initializeControls();
        buildResultConverter();
    }

    private void initializeControls() {
        // TODO(Andro):
        //  1. Populate modeCombo (GameMode.values()), aiLevelCombo (AILevel.values()),
        //     boardSizeCombo (5, 7, 9, 11).
        //  2. Adjust default wallCountSpinner automatically when switching 2P (10) vs 4P (5).
        //  3. Disable aiLevelCombo when GameMode == HUMAN_VS_HUMAN.
        //  4. Arrange labels and controls cleanly in a GridPane.
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
    }

    private void buildResultConverter() {
        // TODO(Andro): Convert ButtonType.OK into a validated GameConfig instance.
        setResultConverter(button -> {
            if (button == ButtonType.OK) {
                return GameConfig.standardTwoPlayer(GameMode.HUMAN_VS_AI, AILevel.MEDIUM);
            }
            return null;
        });
    }
}
