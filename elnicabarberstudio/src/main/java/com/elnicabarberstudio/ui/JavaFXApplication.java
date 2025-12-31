package com.elnicabarberstudio.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import com.elnicabarberstudio.ui.util.IconUtil;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * JavaFX Application class that integrates with Spring Boot.
 * This class manages the JavaFX lifecycle and Spring context.
 */
public class JavaFXApplication extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        // Initialize Spring Boot context
        String[] args = getParameters().getRaw().toArray(new String[0]);
        this.springContext = new SpringApplicationBuilder()
                .sources(com.elnicabarberstudio.AppointmentManagerApplication.class)
                .run(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load FXML with Spring-managed controllers
        // Start with login view (flow: login -> dashboard -> other views)
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        fxmlLoader.setControllerFactory(springContext::getBean);
        
        Parent root = fxmlLoader.load();
        
        Scene scene = new Scene(root, 500, 700);
        
        primaryStage.setTitle("El Nica Barber Studio - Appointment Manager");
        
        // Set application icon for window and taskbar
        IconUtil.setStageIcon(primaryStage);
        
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(event -> {
            Platform.exit();
            springContext.close();
        });
        
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Close Spring context when JavaFX application stops
        springContext.close();
        Platform.exit();
    }
}
