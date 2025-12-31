package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Permission;
import com.elnicabarberstudio.model.Role;
import com.elnicabarberstudio.service.PermissionService;
import com.elnicabarberstudio.service.RoleService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller for role create/edit form dialog.
 * Displays role name field and permission checkboxes.
 */
@Slf4j
@Controller
public class RoleFormController {

    @FXML
    private TextField roleNameField;

    @FXML
    private ScrollPane permissionsScroll;

    @FXML
    private VBox permissionsVBox;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Label statusLabel;

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;
    private RolesController parentController;
    private Role currentRole;
    private Map<Long, CheckBox> permissionCheckboxes;

    /**
     * Initialize the controller
     */
    @FXML
    public void initialize() {
        log.info("Initializing Role Form Controller");
        permissionCheckboxes = new HashMap<>();
        setupScrollPane();
    }

    /**
     * Setup scroll pane properties
     */
    private void setupScrollPane() {
        permissionsScroll.setFitToWidth(true);
        permissionsVBox.setPadding(new Insets(10));
        permissionsVBox.setSpacing(8);
    }

    // Services are injected by Spring

    /**
     * Set the parent controller (for refresh callback)
     */
    public void setParentController(RolesController parentController) {
        this.parentController = parentController;
    }

    /**
     * Load role for editing or initialize for creation
     */
    public void loadRole(Role role) {
        log.info("Loading role for form: {}", role == null ? "NEW" : role.getName());
        this.currentRole = role;

        if (role != null) {
            roleNameField.setText(role.getName());
        }

        loadPermissionsCheckboxes();
    }

    /**
     * Load all permissions and create checkboxes
     */
    private void loadPermissionsCheckboxes() {
        try {
            log.info("Loading permissions for checkboxes");
            permissionsVBox.getChildren().clear();
            permissionCheckboxes.clear();

            List<Permission> allPermissions = permissionService.getAllPermissions();
            Set<Long> rolePermissionIds = currentRole != null
                ? currentRole.getPermissions().stream().map(Permission::getId).collect(Collectors.toSet())
                : new HashSet<>();

            for (Permission permission : allPermissions) {
                CheckBox checkBox = new CheckBox(permission.getName() + " (" + permission.getGuardName() + ")");
                checkBox.setStyle("-fx-font-size: 12;");

                // Check if this permission belongs to the role
                if (rolePermissionIds.contains(permission.getId())) {
                    checkBox.setSelected(true);
                }

                permissionCheckboxes.put(permission.getId(), checkBox);
                permissionsVBox.getChildren().add(checkBox);
            }

            statusLabel.setText("Ready");
        } catch (Exception e) {
            log.error("Error loading permissions", e);
            statusLabel.setText("Error loading permissions: " + e.getMessage());
            showAlert("Error", "Failed to load permissions", e.getMessage());
        }
    }

    /**
     * Handle save button click
     */
    @FXML
    public void handleSave() {
        try {
            String roleName = roleNameField.getText().trim();

            if (roleName.isEmpty()) {
                showAlert("Validation Error", "Role name is required", "");
                return;
            }

            // Get selected permission IDs
            Set<Long> selectedPermissionIds = permissionCheckboxes.entrySet()
                .stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

            log.info("Saving role: {} with {} permissions", roleName, selectedPermissionIds.size());

            if (currentRole == null) {
                // Create new role
                Role newRole = new Role();
                newRole.setName(roleName);
                newRole.setGuardName(roleName.toUpperCase().replace(" ", "_"));

                // Get permission objects and add to role
                List<Permission> permissions = permissionService.getPermissionsByIds(selectedPermissionIds);
                for (Permission permission : permissions) {
                    newRole.addPermission(permission);
                }

                roleService.saveRole(newRole);
                statusLabel.setText("Role created successfully");
                log.info("Role created: {}", roleName);
            } else {
                // Update existing role
                currentRole.setName(roleName);

                // Clear existing permissions
                List<Permission> currentPermissions = new ArrayList<>(currentRole.getPermissions());
                for (Permission permission : currentPermissions) {
                    currentRole.removePermission(permission);
                }

                // Add selected permissions
                List<Permission> permissions = permissionService.getPermissionsByIds(selectedPermissionIds);
                for (Permission permission : permissions) {
                    currentRole.addPermission(permission);
                }

                roleService.saveRole(currentRole);
                statusLabel.setText("Role updated successfully");
                log.info("Role updated: {}", roleName);
            }

            // Close dialog after successful save
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
            pause.setOnFinished(e -> closeDialog());
            pause.play();
        } catch (Exception e) {
            log.error("Error saving role", e);
            statusLabel.setText("Error: " + e.getMessage());
            showAlert("Error", "Failed to save role", e.getMessage());
        }
    }

    /**
     * Handle cancel button click
     */
    @FXML
    public void handleCancel() {
        log.info("Cancel clicked");
        closeDialog();
    }

    /**
     * Close the dialog
     */
    private void closeDialog() {
        Stage stage = (Stage) roleNameField.getScene().getWindow();
        stage.close();
    }

    /**
     * Show alert dialog
     */
    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
