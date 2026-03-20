package com.eventms.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * SceneManager — centralises all scene/FXML loading and navigation.
 * Keeps a single Stage reference and swaps scenes on demand.
 */
public class SceneManager {

    private static Stage primaryStage;

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getStage() {
        return primaryStage;
    }

    /** Load an FXML and switch the primary stage scene. Returns the controller. */
    public static <T> T switchScene(String fxmlName, String title,
                                    double width, double height) {
        try {
            FXMLLoader loader = new FXMLLoader(
                SceneManager.class.getResource("/com/eventms/fxml/" + fxmlName));
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);
            primaryStage.setTitle("EventMS — " + title);
            primaryStage.setScene(scene);
            primaryStage.show();
            return loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load FXML: " + fxmlName, e);
        }
    }

    /** Load an FXML into an existing Parent node (for panels inside dashboard). */
    public static <T> LoadResult<T> loadPanel(String fxmlName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                SceneManager.class.getResource("/com/eventms/fxml/" + fxmlName));
            Parent root = loader.load();
            return new LoadResult<>(root, loader.getController());
        } catch (IOException e) {
            throw new RuntimeException("Failed to load panel: " + fxmlName, e);
        }
    }

    // ── Convenience navigation methods ──────────────────────────────────────

    public static void goToLogin() {
        switchScene("Login.fxml", "Login", 950, 620);
    }

    public static DashboardFXMLController goToDashboard() {
        return switchScene("Dashboard.fxml", "Dashboard", 1150, 720);
    }

    public static void goToRegister() {
        switchScene("Register.fxml", "Register", 950, 680);
    }

    // ── Inner record ────────────────────────────────────────────────────────

    public record LoadResult<T>(Parent root, T controller) {}
}
