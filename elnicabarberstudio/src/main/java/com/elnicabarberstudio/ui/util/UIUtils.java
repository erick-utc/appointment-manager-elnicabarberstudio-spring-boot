package com.elnicabarberstudio.ui.util;

import com.elnicabarberstudio.ui.controller.LoadingOverlayController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Region;

public class UIUtils {

    private static final String OVERLAY_FXML = "/fxml/loading-overlay.fxml";

    public static Node showLoading(Parent root, String message) {
        try {
            FXMLLoader loader = new FXMLLoader(UIUtils.class.getResource(OVERLAY_FXML));
            loader.setControllerFactory(clazz -> new LoadingOverlayController());
            Parent overlay = loader.load();
            LoadingOverlayController controller = loader.getController();
            controller.setMessage(message == null ? "Cargando..." : message);

            if (root instanceof Pane) {
                Pane pane = (Pane) root;
                // Add overlay as a top child and bind to fill parent so we don't alter existing layout
                pane.getChildren().add(overlay);
                if (overlay instanceof Region) {
                    Region r = (Region) overlay;
                    r.prefWidthProperty().bind(pane.widthProperty());
                    r.prefHeightProperty().bind(pane.heightProperty());
                }
            } else {
                // if not a Pane (unlikely), attempt to add overlay to scene root pane
                if (root.getScene() != null && root.getScene().getRoot() instanceof Pane) {
                    Pane pane = (Pane) root.getScene().getRoot();
                    pane.getChildren().add(overlay);
                    if (overlay instanceof Region) {
                        Region r = (Region) overlay;
                        r.prefWidthProperty().bind(pane.widthProperty());
                        r.prefHeightProperty().bind(pane.heightProperty());
                    }
                }
            }
            return overlay;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void hideLoading(Parent root, Node overlay) {
        if (overlay == null) return;
        try {
            if (root instanceof Pane) {
                Pane pane = (Pane) root;
                if (pane.getChildren().remove(overlay)) return;
                // search recursively one level deep
                for (Node child : pane.getChildren()) {
                    if (child instanceof Pane) {
                        ((Pane) child).getChildren().remove(overlay);
                    }
                }
            } else if (root.getScene() != null && root.getScene().getRoot() instanceof Pane) {
                Pane pane = (Pane) root.getScene().getRoot();
                if (pane.getChildren().remove(overlay)) return;
                for (Node child : pane.getChildren()) {
                    if (child instanceof Pane) {
                        ((Pane) child).getChildren().remove(overlay);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }
}
