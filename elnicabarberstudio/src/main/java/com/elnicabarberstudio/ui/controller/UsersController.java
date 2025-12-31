package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Role;
import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.service.RoleService;
import com.elnicabarberstudio.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import javafx.concurrent.Task;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import com.elnicabarberstudio.ui.util.UIUtils;

@Controller
@Slf4j
public class UsersController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @FXML
    private TableView<User> usersTable;

    @FXML
    private TableColumn<User, Long> idColumn;

    @FXML
    private TableColumn<User, String> nombreColumn;

    @FXML
    private TableColumn<User, String> primerApellidoColumn;

    @FXML
    private TableColumn<User, String> segundoApellidoColumn;

    @FXML
    private TableColumn<User, String> telefonoColumn;

    @FXML
    private TableColumn<User, String> correoColumn;

    @FXML
    private TableColumn<User, String> rolColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button editButton;

    @FXML
    private Button backButton;

    @FXML
    private Label statusLabel;

    @FXML
    private Button prevPageButton;

    @FXML
    private Button nextPageButton;

    @FXML
    private HBox paginationHBox;

    @FXML
    private Label pageInfoLabel;

    private ObservableList<User> masterList;
    private ObservableList<User> filteredList;
    private ObservableList<User> pagedList;

    private final int pageSize = 10;
    private int currentPage = 1;
    private int totalPages = 1;

    @FXML
    public void initialize() {
        log.info("Initializing Users Controller");
        setupColumns();
        loadUsersAsync();
    }

    private void setupColumns() {
        idColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        nombreColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNombre()));
        primerApellidoColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPrimerApellido()));
        segundoApellidoColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getSegundoApellido()));
        telefonoColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTelefono()));
        correoColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCorreo()));
        rolColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getRoles().stream().map(Role::getName).collect(Collectors.joining(", "))));
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private void loadUsersAsync() {
        final Parent root = usersTable.getScene() != null ? usersTable.getScene().getRoot() : null;
        final Node overlay = root != null ? UIUtils.showLoading(root, "Cargando usuarios...") : null;

        Task<List<User>> task = new Task<>() {
            @Override
            protected List<User> call() throws Exception {
                return userService.getAllUsers();
            }
        };

        task.setOnSucceeded(evt -> {
            List<User> users = task.getValue();
            masterList = FXCollections.observableArrayList(users);
            filteredList = FXCollections.observableArrayList(masterList);
            pagedList = FXCollections.observableArrayList();
            usersTable.setItems(pagedList);
            currentPage = 1;
            updatePagination();
            statusLabel.setText("Loaded " + users.size() + " users");
            if (root != null) UIUtils.hideLoading(root, overlay);
        });

        task.setOnFailed(evt -> {
            Throwable e = task.getException();
            log.error("Error loading users", e);
            statusLabel.setText("Error loading users: " + e.getMessage());
            if (root != null) UIUtils.hideLoading(root, overlay);
            showAlert("Error", "Failed to load users", e == null ? "" : e.getMessage());
        });

        executor.submit(task);
    }

    @FXML
    public void handleSearch(KeyEvent event) {
        String term = searchField.getText();
        applyFilter(term);
    }

    private void applyFilter(String term) {
        if (term == null || term.isBlank()) {
            filteredList.setAll(masterList);
            currentPage = 1;
            updatePagination();
            statusLabel.setText("Showing all users");
            return;
        }

        final String q = term.toLowerCase(Locale.ROOT);
        filteredList.setAll(masterList.stream().filter(u -> {
            if (u.getNombre() != null && u.getNombre().toLowerCase(Locale.ROOT).contains(q)) return true;
            if (u.getPrimerApellido() != null && u.getPrimerApellido().toLowerCase(Locale.ROOT).contains(q)) return true;
            if (u.getSegundoApellido() != null && u.getSegundoApellido().toLowerCase(Locale.ROOT).contains(q)) return true;
            if (u.getTelefono() != null && u.getTelefono().toLowerCase(Locale.ROOT).contains(q)) return true;
            if (u.getCorreo() != null && u.getCorreo().toLowerCase(Locale.ROOT).contains(q)) return true;
            // roles
            if (u.getRoles() != null && u.getRoles().stream().anyMatch(r -> r.getName() != null && r.getName().toLowerCase(Locale.ROOT).contains(q))) return true;
            return false;
        }).collect(Collectors.toList()));
        currentPage = 1;
        updatePagination();
        statusLabel.setText("Showing " + filteredList.size() + " results");
    }

    private void updatePagination() {
        int size = filteredList.size();
        totalPages = Math.max(1, (int) Math.ceil((double) size / pageSize));
        if (currentPage < 1) currentPage = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, size);

        pagedList.setAll(filteredList.subList(start, end));

        if (prevPageButton != null) prevPageButton.setDisable(currentPage <= 1);
        if (nextPageButton != null) nextPageButton.setDisable(currentPage >= totalPages);

        if (paginationHBox != null) updatePaginationButtons();
        if (pageInfoLabel != null) pageInfoLabel.setText("Página " + currentPage + " de " + totalPages);
    }

    private void updatePaginationButtons() {
        paginationHBox.getChildren().clear();
        int maxButtons = 7;
        int start = Math.max(1, currentPage - maxButtons / 2);
        int end = Math.min(totalPages, start + maxButtons - 1);
        if (end - start + 1 < maxButtons) {
            start = Math.max(1, end - maxButtons + 1);
        }

        for (int i = start; i <= end; i++) {
            final int page = i;
            Button b = new Button(String.valueOf(i));
            b.setOnAction(evt -> {
                currentPage = page;
                updatePagination();
            });
            if (i == currentPage) {
                b.setStyle("-fx-font-weight: bold; -fx-background-color: #e0e0e0;");
            }
            paginationHBox.getChildren().add(b);
        }
    }

    @FXML
    public void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            updatePagination();
        }
    }

    @FXML
    public void handleNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            updatePagination();
        }
    }

    @FXML
    public void handleEdit() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a user to edit", "");
            return;
        }

        openUserForm(selected);
    }

    private void openUserForm(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/user-form.fxml"));
            loader.setControllerFactory(SpringContext.getApplicationContext()::getBean);
            Parent root = loader.load();

            UserFormController controller = loader.getController();
            controller.setParentController(this);
            controller.loadUser(user);

            Stage stage = new Stage();
            stage.setTitle("Editar Usuario");
            stage.setScene(new Scene(root, 600, 700));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(usersTable.getScene().getWindow());
            stage.showAndWait();

            loadUsers();
        } catch (Exception e) {
            log.error("Error opening user form", e);
            showAlert("Error", "Error opening user form", e.getMessage());
        }
    }

    @FXML
    public void handleBackToDashboard() {
        Stage stage = (Stage) usersTable.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Backwards-compatible synchronous wrapper used by other controllers
    public void loadUsers() {
        loadUsersAsync();
    }
}
