package com.eventms.view;

import com.eventms.controller.UserController;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * FXML Controller for Register.fxml
 */
public class RegisterFXMLController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private TextField     emailField;
    @FXML private TextField     phoneField;
    @FXML private TextField     cityField;
    @FXML private Label         errorLabel;

    private final UserController controller = new UserController();

    @FXML
    private void handleRegister() {
        errorLabel.setText("");
        String error = controller.register(
            usernameField.getText(),
            passwordField.getText(),
            confirmField.getText(),
            emailField.getText(),
            phoneField.getText(),
            cityField.getText()
        );
        if (error != null) {
            errorLabel.setText("⚠ " + error);
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Account Created!");
            alert.setContentText("You can now log in with your credentials.");
            alert.showAndWait();
            SceneManager.goToLogin();
        }
    }

    @FXML
    private void handleBack() {
        SceneManager.goToLogin();
    }
}
