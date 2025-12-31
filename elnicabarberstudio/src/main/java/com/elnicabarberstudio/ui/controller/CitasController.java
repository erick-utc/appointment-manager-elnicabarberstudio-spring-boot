package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Citas;
import com.elnicabarberstudio.service.CitasService;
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
import javafx.concurrent.Task;
import javafx.application.Platform;
import javafx.scene.Node;
import com.elnicabarberstudio.ui.util.UIUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Controller;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Controller
@Slf4j
public class CitasController {

    @Autowired
    private CitasService citasService;

    @Autowired
    private ApplicationContext applicationContext;

    @FXML
    private TableView<Citas> citasTable;

    @FXML
    private TableColumn<Citas, Long> idColumn;

    @FXML
    private TableColumn<Citas, String> clienteColumn;

    @FXML
    private TableColumn<Citas, String> barberoColumn;

    @FXML
    private TableColumn<Citas, String> paqueteColumn;

    @FXML
    private TableColumn<Citas, String> precioColumn;

    @FXML
    private TableColumn<Citas, String> fechaHoraColumn;

    @FXML
    private TableColumn<Citas, Void> actionsColumn;

    @FXML
    private TextField searchField;

    @FXML
    private Button addButton;

    @FXML
    private Button backButton;

    @FXML
    private Button refreshButton;

    @FXML
    private Button calendarButton;

    @FXML
    private Label statusLabel;

    @FXML
    private Button prevPageButton;

    @FXML
    private Button nextPageButton;

    @FXML
    private Label pageInfoLabel;

    private ObservableList<Citas> masterList;
    private ObservableList<Citas> filteredList;
    private ObservableList<Citas> pagedList;

    private final int pageSize = 25;
    private int currentPage = 1;
    private int totalPages = 1;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @FXML
    public void initialize() {
        log.info("Initializing Citas Controller");
        setupColumns();
        loadCitasAsync();
    }

    private void setupColumns() {
        // ID column
        idColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));

        // Cliente column (nombre, primerApellido, segundoApellido)
        clienteColumn.setCellValueFactory(c -> {
            if (c.getValue().getCliente() != null) {
                String clienteName = c.getValue().getCliente().getNombre() + " " +
                        (c.getValue().getCliente().getPrimerApellido() != null ? c.getValue().getCliente().getPrimerApellido() : "") + " " +
                        (c.getValue().getCliente().getSegundoApellido() != null ? c.getValue().getCliente().getSegundoApellido() : "");
                return new javafx.beans.property.SimpleStringProperty(clienteName.trim());
            }
            return new javafx.beans.property.SimpleStringProperty("---");
        });

        // Barbero column (nombre, primerApellido)
        barberoColumn.setCellValueFactory(c -> {
            if (c.getValue().getBarbero() != null) {
                String barberoName = c.getValue().getBarbero().getNombre() + " " +
                        (c.getValue().getBarbero().getPrimerApellido() != null ? c.getValue().getBarbero().getPrimerApellido() : "");
                return new javafx.beans.property.SimpleStringProperty(barberoName.trim());
            }
            return new javafx.beans.property.SimpleStringProperty("---");
        });

        // Paquete column (nombre)
        paqueteColumn.setCellValueFactory(c -> {
            if (c.getValue().getPaquete() != null) {
                return new javafx.beans.property.SimpleStringProperty(c.getValue().getPaquete().getNombre());
            }
            return new javafx.beans.property.SimpleStringProperty("---");
        });

        // Precio column
        precioColumn.setCellValueFactory(c -> {
            if (c.getValue().getPaquete() != null && c.getValue().getPaquete().getPrecio() != null) {
                return new javafx.beans.property.SimpleStringProperty("₡" + c.getValue().getPaquete().getPrecio());
            }
            return new javafx.beans.property.SimpleStringProperty("---");
        });

        // Fecha y Hora column
        fechaHoraColumn.setCellValueFactory(c -> {
            if (c.getValue().getFecha() != null && c.getValue().getHora() != null) {
                String dayName = c.getValue().getDia();
                String capitalizedDay = dayName != null && !dayName.isEmpty() ? 
                    dayName.substring(0, 1).toUpperCase() + dayName.substring(1).toLowerCase() : "";
                String fechaHora = capitalizedDay + ", " +
                        c.getValue().getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " " +
                        c.getValue().getHora().format(DateTimeFormatter.ofPattern("HH:mm"));
                return new javafx.beans.property.SimpleStringProperty(fechaHora);
            }
            return new javafx.beans.property.SimpleStringProperty("---");
        });

        // Actions column (Edit and Delete buttons)
        actionsColumn.setCellFactory(param -> new TableCell<Citas, Void>() {
            private final Button editBtn = new Button("Editar");
            private final Button deleteBtn = new Button("Eliminar");
            private final HBox hbox = new HBox(5);

            {
                editBtn.setStyle("-fx-font-size: 10; -fx-padding: 4 8;");
                deleteBtn.setStyle("-fx-font-size: 10; -fx-padding: 4 8;");
                hbox.setStyle("-fx-alignment: CENTER;");
                hbox.getChildren().addAll(editBtn, deleteBtn);

                editBtn.setOnAction(event -> {
                    Citas cita = getTableView().getItems().get(getIndex());
                    handleEditCita(cita);
                });

                deleteBtn.setOnAction(event -> {
                    Citas cita = getTableView().getItems().get(getIndex());
                    handleDeleteCita(cita);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(hbox);
                }
            }
        });
    }

    private void loadCitasAsync() {
        final Parent root = citasTable.getScene() != null ? citasTable.getScene().getRoot() : null;
        final Node overlay = root != null ? UIUtils.showLoading(root, "Cargando citas...") : null;

        Task<List<Citas>> task = new Task<>() {
            @Override
            protected List<Citas> call() throws Exception {
                return citasService.getAllCitas();
            }
        };

        task.setOnSucceeded(evt -> {
            List<Citas> items = task.getValue();
            // Sort by ID descending to show newest citas first
            items.sort((a, b) -> b.getId().compareTo(a.getId()));
            masterList = FXCollections.observableArrayList(items);
            filteredList = FXCollections.observableArrayList(masterList);
            pagedList = FXCollections.observableArrayList();
            citasTable.setItems(pagedList);
            currentPage = 1;
            updatePagination();
            statusLabel.setText("Loaded " + items.size() + " citas");
            if (root != null) UIUtils.hideLoading(root, overlay);
        });

        task.setOnFailed(evt -> {
            Throwable e = task.getException();
            log.error("Error loading citas", e);
            statusLabel.setText("Error loading citas: " + (e == null ? "" : e.getMessage()));
            if (root != null) UIUtils.hideLoading(root, overlay);
            showAlert("Error", "Failed to load citas", e == null ? "" : e.getMessage());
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
            return;
        }

        String lowerTerm = term.toLowerCase();
        List<Citas> filtered = masterList.stream()
                .filter(c -> {
                    // Search by cliente name
                    if (c.getCliente() != null) {
                        String clientName = (c.getCliente().getNombre() + " " +
                                (c.getCliente().getPrimerApellido() != null ? c.getCliente().getPrimerApellido() : ""))
                                .toLowerCase();
                        if (clientName.contains(lowerTerm)) return true;
                    }
                    // Search by barbero name
                    if (c.getBarbero() != null) {
                        String barberoName = (c.getBarbero().getNombre() + " " +
                                (c.getBarbero().getPrimerApellido() != null ? c.getBarbero().getPrimerApellido() : ""))
                                .toLowerCase();
                        if (barberoName.contains(lowerTerm)) return true;
                    }
                    // Search by paquete name
                    if (c.getPaquete() != null && c.getPaquete().getNombre().toLowerCase().contains(lowerTerm)) {
                        return true;
                    }
                    // Search by date
                    if (c.getFecha() != null && c.getFecha().toString().contains(lowerTerm)) {
                        return true;
                    }
                    return false;
                })
                .collect(Collectors.toList());

        filteredList.setAll(filtered);
        currentPage = 1;
        updatePagination();
    }

    private void updatePagination() {
        totalPages = (int) Math.ceil((double) filteredList.size() / pageSize);
        if (totalPages == 0) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, filteredList.size());

        pagedList.setAll(filteredList.subList(start, end));
        pageInfoLabel.setText("Page " + currentPage + " of " + totalPages);

        prevPageButton.setDisable(currentPage == 1);
        nextPageButton.setDisable(currentPage >= totalPages);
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
    public void handleAddCita() {
        openCitaForm(null);
    }

    private void handleEditCita(Citas cita) {
        openCitaForm(cita);
    }

    private void handleDeleteCita(Citas cita) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar");
        alert.setHeaderText("¿Desea eliminar esta cita?");
        alert.setContentText("Cliente: " + (cita.getCliente() != null ? cita.getCliente().getNombre() : "---") +
                "\nFecha: " + (cita.getFecha() != null ? cita.getFecha() : "---"));

        if (alert.showAndWait().get() == ButtonType.OK) {
            try {
                citasService.deleteCita(cita.getId());
                statusLabel.setText("Cita eliminada exitosamente");
                refreshCitas();
            } catch (Exception e) {
                log.error("Error deleting cita", e);
                showAlert("Error", "No se pudo eliminar la cita", e.getMessage());
            }
        }
    }

    private void openCitaForm(Citas cita) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/citas-form.fxml"));
            loader.setControllerFactory(applicationContext::getBean);
            Parent formRoot = loader.load();

            CitasFormController controller = loader.getController();
            controller.setParentController(this);
            controller.loadCita(cita);

            Stage stage = new Stage();
            stage.setTitle(cita == null ? "Nueva Cita" : "Editar Cita");
            stage.setScene(new Scene(formRoot, 600, 750));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception e) {
            log.error("Error opening cita form", e);
            showAlert("Error", "No se pudo abrir el formulario", e.getMessage());
        }
    }

    public void refreshCitas() {
        loadCitasAsync();
    }

    @FXML
    public void handleViewCalendar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/citas-calendar.fxml"));
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            Stage stage = (Stage) calendarButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1400, 700));
            stage.setTitle("Calendario de Citas");
        } catch (Exception e) {
            log.error("Error opening calendar view", e);
            showAlert("Error", "No se pudo abrir el calendario", e.getMessage());
        }
    }

    @FXML
    public void handleRefresh() {
        refreshCitas();
        statusLabel.setText("Vista actualizada");
    }

    private String getCapitalizedDayName(String dayName) {
        if (dayName == null || dayName.isEmpty()) {
            return "";
        }
        return dayName.substring(0, 1).toUpperCase() + dayName.substring(1).toLowerCase();
    }

    @FXML
    public void handleBack() {
        Stage stage = (Stage) backButton.getScene().getWindow();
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
