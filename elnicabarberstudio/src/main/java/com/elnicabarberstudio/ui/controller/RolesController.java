package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Role;
import com.elnicabarberstudio.service.RoleService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javafx.concurrent.Task;
import javafx.scene.Node;
import javafx.scene.Parent;
import com.elnicabarberstudio.ui.util.UIUtils;

/**
 * Controller for Roles management view.
 * Displays all roles in a table, allows create and update (no delete).
 */
@Controller
@Slf4j
public class RolesController {

    @Autowired
    private RoleService roleService;

    @FXML
    private TableView<Role> rolesTable;

    @FXML
    private TableColumn<Role, Long> idColumn;

    @FXML
    private TableColumn<Role, String> nameColumn;

    @FXML
    private TableColumn<Role, String> guardNameColumn;

    @FXML
    private Label statusLabel;

    @FXML
    private Button createButton;

    @FXML
    private Button editButton;

    @FXML
    private Button backButton;

    private ObservableList<Role> rolesList;

    /**
     * Initialize the controller
     */
    @FXML
    public void initialize() {
        log.info("Initializing Roles Controller");
        setupTableColumns();
        loadRolesAsync();
    }

    /**
     * Setup table column cell value factories
     */
    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));

        nameColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));

        guardNameColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGuardName()));
    }

    /**
     * Load all roles from database
     */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private void loadRolesAsync() {
        final Parent root = rolesTable.getScene() != null ? rolesTable.getScene().getRoot() : null;
        final Node overlay = root != null ? UIUtils.showLoading(root, "Cargando roles...") : null;

        Task<List<Role>> task = new Task<>() {
            @Override
            protected List<Role> call() throws Exception {
                return roleService.getAllRoles();
            }
        };

        task.setOnSucceeded(evt -> {
            List<Role> roles = task.getValue();
            rolesList = FXCollections.observableArrayList(roles);
            rolesTable.setItems(rolesList);
            statusLabel.setText("Loaded " + roles.size() + " roles");
            if (root != null) UIUtils.hideLoading(root, overlay);
        });

        task.setOnFailed(evt -> {
            Throwable e = task.getException();
            log.error("Error loading roles", e);
            statusLabel.setText("Error loading roles: " + (e == null ? "" : e.getMessage()));
            if (root != null) UIUtils.hideLoading(root, overlay);
            showAlert("Error", "Failed to load roles", e == null ? "" : e.getMessage());
        });

        executor.submit(task);
    }

    /**
     * Handle create new role
     */
    @FXML
    public void handleCreate() {
        log.info("Create role button clicked");
        openRoleForm(null);
    }

    /**
     * Handle update role
     */
    @FXML
    public void handleEdit() {
        Role selected = rolesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a role to edit", "");
            return;
        }
        log.info("Edit role button clicked for role: {}", selected.getName());
        openRoleForm(selected);
    }

    /**
     * Open role form dialog (create/edit)
     */
    private void openRoleForm(Role role) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/role-form.fxml"));
            loader.setControllerFactory(SpringContext.getApplicationContext()::getBean);
            Parent root = loader.load();

            RoleFormController controller = loader.getController();
            controller.setParentController(this);
            controller.loadRole(role);

            Stage stage = new Stage();
            stage.setTitle(role == null ? "Create Role" : "Edit Role");
            stage.setScene(new Scene(root, 600, 700));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(rolesTable.getScene().getWindow());
            stage.showAndWait();

            loadRoles();
        } catch (Exception e) {
            log.error("Error opening role form", e);
            showAlert("Error", "Error opening role form", e.getMessage());
        }
    }

    /**
     * Handle refresh
     */
    @FXML
    public void handleRefresh() {
        log.info("Refreshing roles");
        loadRoles();
    }

    /**
     * Handle back to dashboard
     */
    @FXML
    public void handleBackToDashboard() {
        log.info("Closing roles view");
        Stage stage = (Stage) rolesTable.getScene().getWindow();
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

    // Backwards-compatible wrapper for callers expecting loadRoles()
    public void loadRoles() {
        loadRolesAsync();
    }
}
