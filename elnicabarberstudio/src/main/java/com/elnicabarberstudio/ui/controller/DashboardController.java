package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.model.Citas;
import com.elnicabarberstudio.security.SessionManager;
import com.elnicabarberstudio.service.AuthenticationService;
import com.elnicabarberstudio.service.CitasService;
import com.elnicabarberstudio.service.UserService;
import com.elnicabarberstudio.event.CitaChangedEvent;
import com.elnicabarberstudio.event.UserChangedEvent;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.elnicabarberstudio.ui.util.UIUtils;
import javafx.stage.Stage;
import javafx.stage.Modality;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Controller for main dashboard.
 */
@Controller
@Slf4j
public class DashboardController {

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private SessionManager sessionManager;

    @Autowired
    private CitasService citasService;

    @Autowired
    private UserService userService;

    @FXML
    private Label userNameLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Label dateTimeLabel;

    @FXML
    private Label todayAppointmentsLabel;

    @FXML
    private Label totalClientsLabel;

    @FXML
    private Label totalBarbersLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Menu adminMenu;

    @FXML
    private StackPane contentArea;

    @FXML
    private TableView<Citas> dashboardAppointmentsTable;

    @FXML
    private TableColumn<Citas, String> citaFechaColumn;

    @FXML
    private TableColumn<Citas, String> citaHoraColumn;

    @FXML
    private TableColumn<Citas, String> citaClienteColumn;

    @FXML
    private TableColumn<Citas, String> citaBarberoColumn;

    @FXML
    private TableColumn<Citas, String> citaServicioColumn;

    private Timer dateTimeTimer;

    /**
     * Initialize the controller
     */
    @FXML
    public void initialize() {
        initializeTableColumns();
        loadUserInfo();
        loadStatisticsWithLoading();
        startDateTimeUpdater();
        configureMenuAccess();
    }

    /**
     * Initialize table columns for appointments display
     */
    private void initializeTableColumns() {
        citaFechaColumn.setCellValueFactory(cellData -> {
            Citas cita = cellData.getValue();
            if (cita.getFecha() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                );
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        citaHoraColumn.setCellValueFactory(cellData -> {
            Citas cita = cellData.getValue();
            if (cita.getHora() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm"))
                );
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        citaClienteColumn.setCellValueFactory(cellData -> {
            Citas cita = cellData.getValue();
            if (cita.getCliente() != null) {
                return new javafx.beans.property.SimpleStringProperty(cita.getCliente().getNombre());
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        citaBarberoColumn.setCellValueFactory(cellData -> {
            Citas cita = cellData.getValue();
            if (cita.getBarbero() != null) {
                return new javafx.beans.property.SimpleStringProperty(cita.getBarbero().getNombre());
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        citaServicioColumn.setCellValueFactory(cellData -> {
            Citas cita = cellData.getValue();
            if (cita.getPaquete() != null) {
                return new javafx.beans.property.SimpleStringProperty(cita.getPaquete().getNombre());
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
    }

    /**
     * Load current user information
     */
    private void loadUserInfo() {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser != null) {
            userNameLabel.setText(currentUser.getFullName());
            
            // Get all role names
            String roleNames = currentUser.getRoles().stream()
                .map(role -> role.getName())
                .collect(java.util.stream.Collectors.joining(", "));
            roleLabel.setText(roleNames.isEmpty() ? "Sin rol" : roleNames.toUpperCase());
        }
    }

    /**
     * Load dashboard statistics with loading overlay
     */
    private void loadStatisticsWithLoading() {
        Parent root = contentArea.getScene() != null ? contentArea.getScene().getRoot() : contentArea;
        final Node overlay = root != null ? UIUtils.showLoading(root instanceof Parent ? (Parent) root : contentArea, "Cargando estadísticas del dashboard...") : null;

        new Thread(() -> {
            try {
                // Get today's appointments
                long todayCount = citasService.getCitasByFecha(LocalDate.now()).size();
                
                // Get total clients
                long clientsCount = userService.getAllClients().size();
                
                // Get total barbers
                long barbersCount = userService.getAllBarbers().size();
                
                // Get upcoming appointments (today onwards, sorted by date and time)
                LocalDate today = LocalDate.now();
                LocalDate endDate = today.plusDays(7); // Show next 7 days
                List<Citas> upcomingAppointments = citasService.getCitasByFechaRange(today, endDate);

                Platform.runLater(() -> {
                    todayAppointmentsLabel.setText(String.valueOf(todayCount));
                    totalClientsLabel.setText(String.valueOf(clientsCount));
                    totalBarbersLabel.setText(String.valueOf(barbersCount));
                    
                    // Load appointments into table
                    ObservableList<Citas> appointmentsList = FXCollections.observableArrayList(upcomingAppointments);
                    dashboardAppointmentsTable.setItems(appointmentsList);
                    
                    // Hide loading overlay
                    if (root != null && overlay != null) {
                        UIUtils.hideLoading(root instanceof Parent ? (Parent) root : contentArea, overlay);
                    }
                });
            } catch (Exception e) {
                log.error("Error loading statistics", e);
                Platform.runLater(() -> {
                    statusLabel.setText("Error loading statistics: " + e.getMessage());
                    // Hide loading overlay on error
                    if (root != null && overlay != null) {
                        UIUtils.hideLoading(root instanceof Parent ? (Parent) root : contentArea, overlay);
                    }
                });
            }
        }).start();
    }

    /**
     * Refresh dashboard statistics (can be called from other controllers)
     */
    public void refreshDashboard() {
        loadStatistics();
    }

    /**
     * Load dashboard statistics (for manual refresh)
     */
    private void loadStatistics() {
        new Thread(() -> {
            try {
                // Get today's appointments
                long todayCount = citasService.getCitasByFecha(LocalDate.now()).size();
                
                // Get total clients
                long clientsCount = userService.getAllClients().size();
                
                // Get total barbers
                long barbersCount = userService.getAllBarbers().size();

                Platform.runLater(() -> {
                    todayAppointmentsLabel.setText(String.valueOf(todayCount));
                    totalClientsLabel.setText(String.valueOf(clientsCount));
                    totalBarbersLabel.setText(String.valueOf(barbersCount));
                });
            } catch (Exception e) {
                log.error("Error loading statistics", e);
            }
        }).start();
    }

    /**
     * Listen for Cita change events and refresh dashboard
     */
    @EventListener
    public void onCitaChanged(CitaChangedEvent event) {
        log.info("Cita {} event received: {}", event.getChangeType(), event.getCita().getId());
        // Refresh dashboard on JavaFX thread
        Platform.runLater(() -> {
            log.info("Refreshing dashboard due to cita change");
            loadStatistics();
        });
    }

    /**
     * Listen for User change events and refresh dashboard
     */
    @EventListener
    public void onUserChanged(UserChangedEvent event) {
        log.info("User {} event received: {}", event.getChangeType(), event.getUser().getId());
        // Refresh dashboard on JavaFX thread
        Platform.runLater(() -> {
            log.info("Refreshing dashboard due to user change");
            loadStatistics();
        });
    }

    /**
     * Start date/time updater
     */
    private void startDateTimeUpdater() {
        dateTimeTimer = new Timer(true);
        dateTimeTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    dateTimeLabel.setText(LocalDateTime.now().format(formatter));
                });
            }
        }, 0, 1000);
    }

    /**
     * Configure menu access based on user roles
     */
    private void configureMenuAccess() {
        if (!sessionManager.isAdmin()) {
            adminMenu.setVisible(false);
        }
    }

    // Menu Handlers
    @FXML
    public void handleDashboard() {
        statusLabel.setText("Dashboard");
        refreshDashboard();
    }

    @FXML
    public void handleNewCita() {
        statusLabel.setText("Nova Cita");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/citas-form.fxml"));
            loader.setControllerFactory(SpringContext.getApplicationContext()::getBean);
            Parent formRoot = loader.load();
            
            CitasFormController controller = loader.getController();
            controller.setParentController(null);
            controller.loadCita(null);

            Stage stage = new Stage();
            stage.setTitle("Nueva Cita");
            stage.setScene(new Scene(formRoot, 600, 750));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception e) {
            log.error("Error opening cita form", e);
            showAlert("Error", "No se pudo abrir el formulario", e.getMessage());
        }
    }

    @FXML
    public void handleViewCitas() {
        statusLabel.setText("Ver Citas");
        openViewWithLoading("/fxml/citas.fxml", "Gestión de Citas", 1200, 700);
    }

    @FXML
    public void handleCalendar() {
        statusLabel.setText("Calendario");
        showAlert("Información", "Funcionalidad en desarrollo", "El calendario de citas estará disponible próximamente.");
    }

    @FXML
    public void handlePaquetes() {
        statusLabel.setText("Gestión de Paquetes");
        openViewWithLoading("/fxml/paquetes.fxml", "Gestión de Paquetes", 1000, 700);
    }

    @FXML
    public void handleHorarios() {
        statusLabel.setText("Gestión de Horarios");
        openViewWithLoading("/fxml/horarios.fxml", "Gestión de Horarios", 1000, 700);
    }

    @FXML
    public void handleDescansos() {
        statusLabel.setText("Gestión de Descansos");
        openViewWithLoading("/fxml/descansos.fxml", "Gestión de Descansos", 1000, 700);
    }

    @FXML
    public void handleUsuarios() {
        statusLabel.setText("Gestión de Usuarios");
        openViewWithLoading("/fxml/users.fxml", "Gestión de Usuarios", 900, 700);
    }

    @FXML
    public void handleRoles() {
        statusLabel.setText("Gestión de Roles");
        openViewWithLoading("/fxml/roles.fxml", "Gestión de Roles", 900, 700);
    }

    @FXML
    public void handlePermisos() {
        statusLabel.setText("Gestión de Permisos");
        openViewWithLoading("/fxml/permissions.fxml", "Gestión de Permisos", 900, 700);
    }

    private void openViewWithLoading(String fxmlPath, String title, int width, int height) {
        final Parent sceneRoot = userNameLabel.getScene() != null ? userNameLabel.getScene().getRoot() : null;
        final Node overlay = sceneRoot != null ? UIUtils.showLoading(sceneRoot, "Cargando...") : null;

        PauseTransition pause = new PauseTransition(Duration.millis(80));
        pause.setOnFinished(ev -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                loader.setControllerFactory(SpringContext.getApplicationContext()::getBean);
                Parent root = loader.load();

                Stage stage = new Stage();
                Scene scene = new Scene(root, width, height);
                stage.setTitle(title);
                stage.setScene(scene);
                stage.show();
                log.info("Opened view: {}", title);
            } catch (Exception e) {
                log.error("Error opening view {}", title, e);
                showAlert("Error", "Error al abrir " + title, e.getMessage());
            } finally {
                if (sceneRoot != null) UIUtils.hideLoading(sceneRoot, overlay);
            }
        });
        pause.play();
    }

    @FXML
    public void handleBitacora() {
        statusLabel.setText("Bitácora de Eventos");
        showAlert("Información", "Funcionalidad en desarrollo", "La bitácora estará disponible próximamente.");
    }

    @FXML
    public void handleReporteCitas() {
        statusLabel.setText("Reporte de Citas");
        showAlert("Información", "Funcionalidad en desarrollo", "Los reportes estarán disponibles próximamente.");
    }

    @FXML
    public void handleReporteGanancias() {
        statusLabel.setText("Reporte de Ganancias");
        showAlert("Información", "Funcionalidad en desarrollo", "Los reportes estarán disponibles próximamente.");
    }

    @FXML
    public void handleReporteClientes() {
        statusLabel.setText("Reporte de Clientes");
        showAlert("Información", "Funcionalidad en desarrollo", "Los reportes estarán disponibles próximamente.");
    }

    @FXML
    public void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Acerca de");
        alert.setHeaderText("El Nica Barber Studio v1.0.0");
        alert.setContentText("Sistema de Gestión de Citas para Barbería\n\n" +
                "© 2024 El Nica Barber Studio\n" +
                "Desarrollado con Spring Boot y JavaFX");
        alert.showAndWait();
    }

    @FXML
    public void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cerrar Sesión");
        alert.setHeaderText("¿Deseas cerrar sesión?");
        alert.setContentText("Se cerrará tu sesión actual.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Stop timer
            if (dateTimeTimer != null) {
                dateTimeTimer.cancel();
            }

            // Logout
            authenticationService.logout();

            // Return to login screen
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
                loader.setControllerFactory(SpringContext.getApplicationContext()::getBean);
                Parent root = loader.load();

                Stage stage = (Stage) userNameLabel.getScene().getWindow();
                Scene scene = new Scene(root, 500, 700);
                stage.setScene(scene);
                stage.setTitle("El Nica Barber Studio - Login");
                stage.centerOnScreen();
            } catch (Exception e) {
                log.error("Error returning to login", e);
            }
        }
    }

    @FXML
    public void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir");
        alert.setHeaderText("¿Deseas salir de la aplicación?");
        alert.setContentText("Se cerrará la aplicación.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (dateTimeTimer != null) {
                dateTimeTimer.cancel();
            }
            authenticationService.logout();
            Platform.exit();
        }
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleSettings() {
        log.info("Opening Settings window");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/settings.fxml"));
            loader.setControllerFactory(SpringContext.getApplicationContext()::getBean);
            
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Configuración");
            stage.setScene(new Scene(root, 600, 400));
            stage.setResizable(false);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (Exception e) {
            log.error("Failed to open Settings window", e);
            showAlert("Error", "Error al abrir configuración", e.getMessage());
        }
    }

    @FXML
    private void handleOpenWebsite() {
        log.info("Opening website: https://elnicabarberstudio.com");
        new Thread(() -> {
            try {
                String websiteUrl = "https://elnicabarberstudio.com";
                if (java.awt.Desktop.isDesktopSupported()) {
                    java.awt.Desktop.getDesktop().browse(new java.net.URI(websiteUrl));
                    log.info("Website opened successfully");
                } else {
                    log.warn("Desktop is not supported");
                }
            } catch (Exception e) {
                log.error("Failed to open website: {}", e.getMessage());
                Platform.runLater(() -> 
                    showAlert("Error", "No se pudo abrir el sitio web", e.getMessage())
                );
            }
        }).start();
    }
}
