package com.eventms.view;

import com.eventms.controller.LoginController;
import com.eventms.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * FXML Controller for Login.fxml
 */
public class LoginFXMLController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private final LoginController controller = new LoginController();

    @FXML
    private void handleLogin() {
        errorLabel.setText("");
        String error = controller.login(usernameField.getText(), passwordField.getText());
        if (error != null) {
            errorLabel.setText("⚠ " + error);
        } else {
            DashboardFXMLController dash = SceneManager.goToDashboard();
            dash.init(Session.getCurrentUser());
        }
    }

    @FXML
    private void handleRegister() {
        SceneManager.goToRegister();
    }
}
