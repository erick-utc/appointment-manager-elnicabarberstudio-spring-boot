package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Role;
import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.service.AuthenticationService;
import com.elnicabarberstudio.service.RoleService;
import com.elnicabarberstudio.service.UserService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@Slf4j
public class UserFormController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private AuthenticationService authenticationService;

    @FXML
    private TextField nombreField;

    @FXML
    private TextField primerApellidoField;

    @FXML
    private TextField segundoApellidoField;

    @FXML
    private TextField telefonoField;

    @FXML
    private TextField correoField;

    @FXML
    private ComboBox<Role> roleCombo;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField passwordConfirmField;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Label statusLabel;

    private User currentUser;
    private UsersController parentController;

    @FXML
    public void initialize() {
        roleCombo.setCellFactory(param -> new ListCell<>(){
            @Override
            protected void updateItem(Role item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        roleCombo.setButtonCell(new ListCell<>(){
            @Override
            protected void updateItem(Role item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
    }

    public void setParentController(UsersController parent) {
        this.parentController = parent;
    }

    public void loadUser(User user) {
        this.currentUser = user;
        if (user == null) return;

        nombreField.setText(user.getNombre());
        primerApellidoField.setText(user.getPrimerApellido());
        segundoApellidoField.setText(user.getSegundoApellido());
        telefonoField.setText(user.getTelefono());
        correoField.setText(user.getCorreo());

        List<Role> roles = roleService.getAllRoles();
        roleCombo.getItems().setAll(roles);

        // select first role if user has roles
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            Role r = user.getRoles().iterator().next();
            roleCombo.getSelectionModel().select(r);
        }

        statusLabel.setText("Ready");
    }

    @FXML
    public void handleSave() {
        try {
            if (currentUser == null) return;

            String nombre = nombreField.getText().trim();
            String primer = primerApellidoField.getText().trim();
            String segundo = segundoApellidoField.getText().trim();
            String telefono = telefonoField.getText().trim();
            String correo = correoField.getText().trim();

            Role selectedRole = roleCombo.getSelectionModel().getSelectedItem();

            User userDetails = new User();
            userDetails.setNombre(nombre);
            userDetails.setPrimerApellido(primer);
            userDetails.setSegundoApellido(segundo);
            userDetails.setTelefono(telefono);
            userDetails.setCorreo(correo);
            userDetails.setDesabilitado(currentUser.getDesabilitado());

            // assign role if selected
            if (selectedRole != null) {
                userDetails.getRoles().clear();
                userDetails.addRole(selectedRole);
            }

            // update non-password fields
            userService.updateUser(currentUser.getId(), userDetails);

            // update password if provided
            String pw = passwordField.getText();
            String pw2 = passwordConfirmField.getText();
            if (pw != null && !pw.isBlank()) {
                if (!pw.equals(pw2)) {
                    showAlert("Validation", "Las contraseñas no coinciden", "");
                    return;
                }
                authenticationService.resetPassword(currentUser.getId(), pw);
            }

            statusLabel.setText("Usuario guardado");
            // close dialog
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(400));
            pause.setOnFinished(e -> closeDialog());
            pause.play();
        } catch (Exception e) {
            log.error("Error saving user", e);
            showAlert("Error", "No se pudo guardar el usuario", e.getMessage());
        }
    }

    @FXML
    public void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) nombreField.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
