package com.elnicabarberstudio.ui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import org.springframework.stereotype.Controller;

@Controller
public class LoadingOverlayController {

    @FXML
    public ProgressIndicator progress;

    @FXML
    public Label messageLabel;

    public void setMessage(String msg) {
        if (messageLabel != null) messageLabel.setText(msg);
    }
}
