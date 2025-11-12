package com.smartcampus.ui;

import com.smartcampus.MainApp;
import com.smartcampus.models.User;
import com.smartcampus.services.AuthService;
import com.smartcampus.util.AlertUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    @FXML
    private void initialize() {
        errorLabel.setText("");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        try {
            Optional<User> userOpt = authService.authenticate(username, password);
            if (userOpt.isPresent()) {
                errorLabel.setText("");
                MainApp.getInstance().handlePostLogin(userOpt.get());
            } else {
                errorLabel.setText("Invalid username or password.");
            }
        } catch (IOException e) {
            AlertUtils.showError("Navigation Error", "Unable to load dashboard view.");
        } catch (IllegalStateException e) {
            AlertUtils.showError("Authentication Error", e.getMessage());
        }
    }
}

