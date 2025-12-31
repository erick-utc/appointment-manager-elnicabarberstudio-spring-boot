package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Paquetes;
import com.elnicabarberstudio.service.PaquetesService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;

@Controller
@Slf4j
public class PaqueteFormController {

    @Autowired
    private PaquetesService paquetesService;

    @FXML
    private Label nombreLabel;

    @FXML
    private TextArea descripcionArea;

    @FXML
    private TextField precioField;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Label statusLabel;

    private Paquetes current;
    private PaquetesController parentController;

    public void setParentController(PaquetesController parent) {
        this.parentController = parent;
    }

    public void loadPaquete(Paquetes paquete) {
        this.current = paquete;
        if (paquete == null) return;
        nombreLabel.setText(paquete.getNombre());
        descripcionArea.setText(paquete.getDescripcion());
        precioField.setText(paquete.getPrecio() == null ? "" : paquete.getPrecio().toPlainString());
        statusLabel.setText("Ready");
    }

    @FXML
    public void handleSave() {
        try {
            if (current == null) return;
            String p = precioField.getText().trim();
            if (p.isEmpty()) {
                showAlert("Validación", "El precio es requerido", "");
                return;
            }
            BigDecimal price = new BigDecimal(p);

            // fetch current from DB to preserve fields
            Paquetes paquete = paquetesService.getPaqueteById(current.getId())
                    .orElseThrow(() -> new RuntimeException("Paquete no encontrado"));
            paquete.setPrecio(price);

            paquetesService.updatePaquete(paquete.getId(), paquete);
            statusLabel.setText("Precio actualizado");

            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(400));
            pause.setOnFinished(e -> closeDialog());
            pause.play();
        } catch (Exception e) {
            log.error("Error saving paquete price", e);
            showAlert("Error", "No se pudo actualizar el precio", e.getMessage());
        }
    }

    @FXML
    public void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) nombreLabel.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String header, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
