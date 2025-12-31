package com.elnicabarberstudio;

import com.elnicabarberstudio.ui.JavaFXApplication;
import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the El Nica Barber Studio Appointment Manager application.
 * This class initializes both Spring Boot and JavaFX frameworks.
 */
@SpringBootApplication
@EnableScheduling
public class AppointmentManagerApplication {

    public static void main(String[] args) {
        // Launch JavaFX application which will initialize Spring context
        Application.launch(JavaFXApplication.class, args);
    }
}
