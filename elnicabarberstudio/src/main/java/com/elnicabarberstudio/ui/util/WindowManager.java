package com.elnicabarberstudio.ui.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WindowManager {
    
    private final ApplicationContext applicationContext;
    
    public WindowManager(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
    
    /**
     * Open a new window with the given FXML
     */
    public void openWindow(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource(fxmlPath));
            loader.setControllerFactory(applicationContext::getBean);
            
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.setWidth(600);
            stage.setHeight(400);
            stage.setResizable(false);
            stage.show();
            
            log.info("Opened window: {}", title);
        } catch (Exception e) {
            log.error("Failed to open window: {}", fxmlPath, e);
        }
    }
    
    /**
     * Open Settings window
     */
    public void openSettingsWindow() {
        openWindow("/fxml/settings.fxml", "Configuración");
    }
}
