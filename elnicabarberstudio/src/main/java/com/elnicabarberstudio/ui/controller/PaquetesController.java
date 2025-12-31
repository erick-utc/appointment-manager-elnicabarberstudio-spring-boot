package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Paquetes;
import com.elnicabarberstudio.service.PaquetesService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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
public class PaquetesController {

    @Autowired
    private PaquetesService paquetesService;

    @FXML
    private TableView<Paquetes> paquetesTable;

    @FXML
    private TableColumn<Paquetes, Long> idColumn;

    @FXML
    private TableColumn<Paquetes, String> nombreColumn;

    @FXML
    private TableColumn<Paquetes, String> precioColumn;

    @FXML
    private TableColumn<Paquetes, String> descripcionColumn;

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

    private ObservableList<Paquetes> masterList;
    private ObservableList<Paquetes> filteredList;
    private ObservableList<Paquetes> pagedList;

    private final int pageSize = 10;
    private int currentPage = 1;
    private int totalPages = 1;

    @FXML
    public void initialize() {
        log.info("Initializing Paquetes Controller");
        setupColumns();
        loadPaquetesAsync();
    }

    private void setupColumns() {
        idColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        nombreColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNombre()));
        precioColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPrecioColones()));
        descripcionColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDescripcion() == null ? "" : (c.getValue().getDescripcion().length() > 80 ? c.getValue().getDescripcion().substring(0, 80) + "..." : c.getValue().getDescripcion())));
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private void loadPaquetesAsync() {
        final Parent root = paquetesTable.getScene() != null ? paquetesTable.getScene().getRoot() : null;
        final Node overlay = root != null ? UIUtils.showLoading(root, "Cargando paquetes...") : null;

        Task<List<Paquetes>> task = new Task<>() {
            @Override
            protected List<Paquetes> call() throws Exception {
                return paquetesService.getAllPaquetes();
            }
        };

        task.setOnSucceeded(evt -> {
            List<Paquetes> items = task.getValue();
            masterList = FXCollections.observableArrayList(items);
            filteredList = FXCollections.observableArrayList(masterList);
            pagedList = FXCollections.observableArrayList();
            paquetesTable.setItems(pagedList);
            currentPage = 1;
            updatePagination();
            statusLabel.setText("Loaded " + items.size() + " paquetes");
            if (root != null) UIUtils.hideLoading(root, overlay);
        });

        task.setOnFailed(evt -> {
            Throwable e = task.getException();
            log.error("Error loading paquetes", e);
            statusLabel.setText("Error loading paquetes: " + (e == null ? "" : e.getMessage()));
            if (root != null) UIUtils.hideLoading(root, overlay);
            showAlert("Error", "Failed to load paquetes", e == null ? "" : e.getMessage());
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
            statusLabel.setText("Showing all paquetes");
            return;
        }

        String q = term.toLowerCase(Locale.ROOT);
        filteredList.setAll(masterList.stream().filter(p -> {
            if (p.getNombre() != null && p.getNombre().toLowerCase(Locale.ROOT).contains(q)) return true;
            if (p.getDescripcion() != null && p.getDescripcion().toLowerCase(Locale.ROOT).contains(q)) return true;
            if (p.getPrecio() != null && p.getPrecio().toString().toLowerCase(Locale.ROOT).contains(q)) return true;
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
        Paquetes selected = paquetesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a paquete to edit", "");
            return;
        }

        openPaqueteForm(selected);
    }

    private void openPaqueteForm(Paquetes paquete) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/paquete-form.fxml"));
            loader.setControllerFactory(SpringContext.getApplicationContext()::getBean);
            Parent root = loader.load();

            PaqueteFormController controller = loader.getController();
            controller.setParentController(this);
            controller.loadPaquete(paquete);

            Stage stage = new Stage();
            stage.setTitle("Editar Paquete");
            stage.setScene(new Scene(root, 500, 420));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(paquetesTable.getScene().getWindow());
            stage.showAndWait();

            loadPaquetes();
        } catch (Exception e) {
            log.error("Error opening paquete form", e);
            showAlert("Error", "Error opening paquete form", e.getMessage());
        }
    }

    @FXML
    public void handleBackToDashboard() {
        Stage stage = (Stage) paquetesTable.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String header, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Backwards-compatible wrapper for callers expecting loadPaquetes()
    public void loadPaquetes() {
        loadPaquetesAsync();
    }
}
