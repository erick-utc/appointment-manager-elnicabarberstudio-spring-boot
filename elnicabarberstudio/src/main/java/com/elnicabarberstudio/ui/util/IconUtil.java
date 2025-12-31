package com.elnicabarberstudio.ui.util;

import javafx.scene.image.Image;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;

/**
 * Utility class for managing application icons and window styling
 */
@Slf4j
public class IconUtil {
    
    /**
     * Set the application icon for a stage (window)
     * This icon will appear in the window title bar and taskbar
     */
    public static void setStageIcon(Stage stage) {
        try {
            String iconPath = IconUtil.class.getResource("/logo.png").toExternalForm();
            Image appIcon = new Image(iconPath);
            
            if (!appIcon.isError()) {
                stage.getIcons().add(appIcon);
                log.info("Stage icon set successfully");
            } else {
                log.warn("Image loaded but contains error data");
            }
        } catch (NullPointerException e) {
            log.error("Logo file not found at /logo.png");
        } catch (Exception e) {
            log.error("Failed to set stage icon", e);
        }
    }
}
