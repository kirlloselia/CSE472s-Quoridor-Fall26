package com.quoridor.ui;

import com.quoridor.controller.GameController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * JavaFX Application entry point.
 * @author Andro
 */
public class QuoridorApp extends Application {

    private GameController controller;

    @Override
    public void start(Stage primaryStage) {
        controller = new GameController();
        MainWindow root = new MainWindow(controller);
        Scene scene = new Scene(root, 980, 680);
        URL cssUrl = getClass().getResource("/styles/theme.css");
        if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());
        root.registerShortcuts(scene);
        primaryStage.setTitle("CSE472s Quoridor — Classical AI (Fall 2026)");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(640);
        primaryStage.show();
        Platform.runLater(root::showStartupMenu);
    }

    @Override
    public void stop() {
        if (controller != null) controller.shutdown();
    }

    public static void main(String[] args) { launch(args); }
}
