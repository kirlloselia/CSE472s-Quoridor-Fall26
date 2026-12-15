package com.quoridor.ui;

import com.quoridor.controller.GameController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * JavaFX Application entry point.
 * <p>
 * Assigned to: <b>Andro</b>
 */
public class QuoridorApp extends Application {

    private GameController controller;

    @Override
    public void start(Stage primaryStage) {
        this.controller = new GameController();
        MainWindow root = new MainWindow(controller);

        Scene scene = new Scene(root, 980, 700);
        URL cssUrl = getClass().getResource("/styles/theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("CSE472s Quoridor — Classical AI (Fall 2026)");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(640);
        primaryStage.show();

        // TODO(Andro): Call root.startDefaultMatch() once Kirllos & Mark complete initial state logic.
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
