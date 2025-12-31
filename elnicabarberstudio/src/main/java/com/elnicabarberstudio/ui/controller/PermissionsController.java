package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Permission;
import com.elnicabarberstudio.service.PermissionService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * Controller for Permissions management view.
 * Displays all permissions in a paginated table (read-only).
 */
@Controller
@Slf4j
public class PermissionsController {

    @Autowired
    private PermissionService permissionService;

    @FXML
    private TableView<Permission> permissionsTable;

    @FXML
    private TableColumn<Permission, Long> idColumn;

    @FXML
    private TableColumn<Permission, String> nameColumn;

    @FXML
    private TableColumn<Permission, String> guardNameColumn;

    @FXML
    private Label statusLabel;

    @FXML
    private HBox paginationBox;

    @FXML
    private Label pageInfoLabel;

    private ObservableList<Permission> permissionsList;
    private List<Permission> allPermissions;
    private static final int ITEMS_PER_PAGE = 10;
    private int currentPage = 0;

    /**
     * Initialize the controller
     */
    @FXML
    public void initialize() {
        log.info("Initializing Permissions Controller");
        setupTableColumns();
        loadPermissions();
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
     * Load all permissions and display first page
     */
    private void loadPermissions() {
        try {
            log.info("Loading permissions from database");
            allPermissions = permissionService.getAllPermissions();
            currentPage = 0;
            displayPage(currentPage);
            updatePaginationControls();
            statusLabel.setText("Loaded " + allPermissions.size() + " permissions");
        } catch (Exception e) {
            log.error("Error loading permissions", e);
            statusLabel.setText("Error loading permissions: " + e.getMessage());
            showAlert("Error", "Failed to load permissions", e.getMessage());
        }
    }

    /**
     * Display a specific page of permissions
     */
    private void displayPage(int page) {
        int totalPages = (int) Math.ceil((double) allPermissions.size() / ITEMS_PER_PAGE);

        if (page < 0 || page >= totalPages) {
            return;
        }

        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, allPermissions.size());

        List<Permission> pageData = allPermissions.subList(startIndex, endIndex);
        permissionsList = FXCollections.observableArrayList(pageData);
        permissionsTable.setItems(permissionsList);

        updatePageInfo();
    }

    /**
     * Update pagination information and controls
     */
    private void updatePaginationControls() {
        paginationBox.getChildren().clear();

        int totalPages = (int) Math.ceil((double) allPermissions.size() / ITEMS_PER_PAGE);

        // Previous button
        Button prevButton = new Button("← Previous");
        prevButton.setStyle("-fx-padding: 8; -fx-font-size: 12;");
        prevButton.setDisable(currentPage == 0);
        prevButton.setOnAction(e -> {
            if (currentPage > 0) {
                currentPage--;
                displayPage(currentPage);
            }
        });
        paginationBox.getChildren().add(prevButton);

        // Page buttons
        for (int i = 0; i < totalPages; i++) {
            final int page = i;
            Button pageButton = new Button(String.valueOf(i + 1));
            pageButton.setStyle("-fx-padding: 8; -fx-font-size: 12; -fx-min-width: 40;");
            if (i == currentPage) {
                pageButton.setStyle("-fx-padding: 8; -fx-font-size: 12; -fx-min-width: 40; -fx-font-weight: bold; -fx-background-color: #3498db; -fx-text-fill: white;");
            }
            pageButton.setOnAction(e -> {
                currentPage = page;
                displayPage(currentPage);
                updatePaginationControls();
            });
            paginationBox.getChildren().add(pageButton);
        }

        // Next button
        Button nextButton = new Button("Next →");
        nextButton.setStyle("-fx-padding: 8; -fx-font-size: 12;");
        nextButton.setDisable(currentPage >= totalPages - 1);
        nextButton.setOnAction(e -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                displayPage(currentPage);
            }
        });
        paginationBox.getChildren().add(nextButton);
    }

    /**
     * Update page information label
     */
    private void updatePageInfo() {
        int totalPages = (int) Math.ceil((double) allPermissions.size() / ITEMS_PER_PAGE);
        int itemsOnPage = permissionsList != null ? permissionsList.size() : 0;
        pageInfoLabel.setText("Page " + (currentPage + 1) + " of " + totalPages + 
                            " | Showing " + itemsOnPage + " items");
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

    /**
     * Refresh permissions data
     */
    @FXML
    public void handleRefresh() {
        log.info("Refreshing permissions");
        loadPermissions();
    }

    /**
     * Close this window and return to dashboard
     */
    @FXML
    public void handleBackToDashboard() {
        log.info("Closing permissions view");
        javafx.stage.Stage stage = (javafx.stage.Stage) permissionsTable.getScene().getWindow();
        stage.close();
    }
}
