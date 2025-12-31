package com.elnicabarberstudio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Main application class for El Nica Barber Studio.
 * Combines Spring Boot with JavaFX.
 */
@SpringBootApplication
@Slf4j
public class MainApplication extends Application {

    private ConfigurableApplicationContext springContext;

    /**
     * Main method - entry point
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Initialize Spring Boot context before JavaFX starts
     */
    @Override
    public void init() {
        SpringApplication app = new SpringApplication(MainApplication.class);

        String active = System.getProperty("spring.profiles.active");
        if (active == null || active.isBlank()) {
            active = System.getenv("SPRING_PROFILES_ACTIVE");
        }

        if (active == null || active.isBlank()) {
            Map<String, Object> defaults = new HashMap<>();
            defaults.put("spring.profiles.active", "production");
            app.setDefaultProperties(defaults);
        }

        springContext = app.run();
    }

    /**
     * Start JavaFX application
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Load login screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();

            // Create scene
            Scene scene = new Scene(root, 500, 700);
            
            // Configure stage
            primaryStage.setTitle("El Nica Barber Studio - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            
            // Show stage
            primaryStage.show();
            
            log.info("Application started successfully");
        } catch (Exception e) {
            log.error("Error starting application", e);
            throw new RuntimeException("Failed to start application", e);
        }
    }

    /**
     * Stop Spring Boot context when JavaFX closes
     */
    @Override
    public void stop() {
        springContext.close();
        log.info("Application closed");
    }
}
