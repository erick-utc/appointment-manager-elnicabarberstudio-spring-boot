package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.service.AuthenticationService;
import com.elnicabarberstudio.ui.util.IconUtil;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.elnicabarberstudio.ui.util.UIUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

/**
 * Controller for login screen.
 */
@Controller
@Slf4j
public class LoginController {

    @Autowired
    private AuthenticationService authenticationService;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private CheckBox rememberMeCheckBox;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    /**
     * Initialize the controller
     */
    @FXML
    public void initialize() {
        // Set focus to email field
        Platform.runLater(() -> emailField.requestFocus());
        
        // Add enter key handler to password field
        passwordField.setOnAction(event -> handleLogin());
    }

    /**
     * Handle login button click
     */
    @FXML
    public void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        // Validate input
        if (email.isEmpty()) {
            showError("Por favor ingresa tu correo electrónico");
            emailField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            showError("Por favor ingresa tu contraseña");
            passwordField.requestFocus();
            return;
        }

        // Disable login button during authentication
        loginButton.setDisable(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        final Parent root = loginButton.getScene() != null ? loginButton.getScene().getRoot() : null;
        final Node overlay = root != null ? UIUtils.showLoading(root, "Autenticando...") : null;

        // Perform authentication in background
        new Thread(() -> {
            try {
                boolean success = authenticationService.login(email, password);

                Platform.runLater(() -> {
                    if (root != null) UIUtils.hideLoading(root, overlay);
                    if (success) {
                        log.info("Login successful for user: {}", email);
                        openDashboard();
                    } else {
                        showError("Correo o contraseña incorrectos");
                        passwordField.clear();
                        passwordField.requestFocus();
                        loginButton.setDisable(false);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (root != null) UIUtils.hideLoading(root, overlay);
                    log.error("Login error", e);
                    showError("Error al iniciar sesión: " + e.getMessage());
                    loginButton.setDisable(false);
                });
            }
        }).start();
    }

    /**
     * Handle forgot password link
     */
    @FXML
    public void handleForgotPassword() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Recuperar Contraseña");
        alert.setHeaderText("Recuperación de Contraseña");
        alert.setContentText("Por favor contacta al administrador del sistema para restablecer tu contraseña.");
        alert.showAndWait();
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    /**
     * Open dashboard window
     */
    private void openDashboard() {
        try {
            // Load dashboard FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            loader.setControllerFactory(SpringContext.getApplicationContext()::getBean);
            Parent root = loader.load();

            // Get current stage
            Stage stage = (Stage) loginButton.getScene().getWindow();
            
            // Set new scene
            Scene scene = new Scene(root, 1200, 800);
            stage.setScene(scene);
            stage.setTitle("El Nica Barber Studio - Dashboard");
            
            // Set icon for stage
            IconUtil.setStageIcon(stage);
            
            stage.centerOnScreen();
            
            log.info("Dashboard opened successfully");
        } catch (Exception e) {
            log.error("Error opening dashboard", e);
            showError("Error al abrir el panel principal");
            loginButton.setDisable(false);
        }
    }
}
