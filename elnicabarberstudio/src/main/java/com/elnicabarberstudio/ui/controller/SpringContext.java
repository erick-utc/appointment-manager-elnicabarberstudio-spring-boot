package com.elnicabarberstudio.ui.controller;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * Helper class to access Spring application context from JavaFX controllers.
 */
@Component
public class SpringContext {

    private static ApplicationContext applicationContext;

    public SpringContext(ApplicationContext context) {
        applicationContext = context;
    }

    public static ApplicationContext getApplicationContext() {
        return applicationContext;
    }
}
