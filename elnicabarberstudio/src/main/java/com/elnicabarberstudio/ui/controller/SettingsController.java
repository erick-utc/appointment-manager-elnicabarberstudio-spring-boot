package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.service.LaravelClientService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
public class SettingsController {
    
    private final LaravelClientService laravelClientService;
    
    @FXML
    private TextField laravelUrlField;
    
    @FXML
    private Label connectionStatusLabel;
    
    @FXML
    private Button testConnectionButton;
    
    @FXML
    private Button saveSettingsButton;
    
    public SettingsController(LaravelClientService laravelClientService) {
        this.laravelClientService = laravelClientService;
    }
    
    @FXML
    public void initialize() {
        // Load current Laravel URL
        laravelUrlField.setText(laravelClientService.getLaravelAppUrl());
        updateConnectionStatus();
        
        // Test connection button
        testConnectionButton.setOnAction(e -> testConnection());
        
        // Save settings button
        saveSettingsButton.setOnAction(e -> saveSettings());
    }
    
    /**
     * Test connection to Laravel app
     */
    @FXML
    private void testConnection() {
        String url = laravelUrlField.getText().trim();
        
        if (url.isEmpty()) {
            connectionStatusLabel.setStyle("-fx-text-fill: red;");
            connectionStatusLabel.setText("❌ URL cannot be empty");
            return;
        }
        
        connectionStatusLabel.setStyle("-fx-text-fill: #4CAF50;");
        connectionStatusLabel.setText("⏳ Testing connection...");
        
        // Test in background thread
        new Thread(() -> {
            laravelClientService.setLaravelAppUrl(url);
            boolean isReachable = laravelClientService.isLaravelAppReachable();
            
            Platform.runLater(() -> {
                if (isReachable) {
                    connectionStatusLabel.setStyle("-fx-text-fill: #4CAF50;");
                    connectionStatusLabel.setText("✓ ¡Conectado exitosamente!");
                } else {
                    connectionStatusLabel.setStyle("-fx-text-fill: red;");
                    connectionStatusLabel.setText("❌ No se puede conectar a la aplicación Laravel");
                }
            });
        }).start();
    }
    
    /**
     * Save settings
     */
    @FXML
    private void saveSettings() {
        String url = laravelUrlField.getText().trim();
        
        if (url.isEmpty()) {
            showAlert("Error", "La URL de Laravel no puede estar vacía");
            return;
        }
        
        laravelClientService.setLaravelAppUrl(url);
        showAlert("Éxito", "¡Configuración guardada exitosamente!");
        updateConnectionStatus();
    }
    
    /**
     * Update connection status display
     */
    private void updateConnectionStatus() {
        new Thread(() -> {
            boolean isConnected = laravelClientService.isLaravelAppReachable();
            Platform.runLater(() -> {
                if (isConnected) {
                    connectionStatusLabel.setStyle("-fx-text-fill: #4CAF50;");
                    connectionStatusLabel.setText("✓ Conectado a Laravel");
                } else {
                    connectionStatusLabel.setStyle("-fx-text-fill: #FF9800;");
                    connectionStatusLabel.setText("⚠ No conectado a Laravel");
                }
            });
        }).start();
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
