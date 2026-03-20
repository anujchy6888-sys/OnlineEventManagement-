package com.eventms.view;

import com.eventms.database.DatabaseManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * MainApp — JavaFX Application entry point.
 * Initialises the DB and shows the Login screen via SceneManager.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialise SQLite database (creates tables + seeds demo data)
        DatabaseManager.getInstance();

        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setResizable(true);

        // Register stage with central manager
        SceneManager.init(primaryStage);

        // Show login screen
        SceneManager.goToLogin();

        // Clean shutdown
        primaryStage.setOnCloseRequest(e -> {
            DatabaseManager.getInstance().closeConnection();
            Platform.exit();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
