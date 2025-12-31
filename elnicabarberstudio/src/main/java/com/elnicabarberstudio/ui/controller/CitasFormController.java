package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.*;
import com.elnicabarberstudio.service.*;
import com.elnicabarberstudio.security.SessionManager;
import com.elnicabarberstudio.ui.util.UIUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Locale;

@Controller
@Slf4j
public class CitasFormController {

    @Autowired
    private CitasService citasService;

    @Autowired
    private UserService userService;

    @Autowired
    private PaquetesService paquetesService;

    @Autowired
    private HorariosService horariosService;

    @Autowired
    private DescansosService descansosService;

    @Autowired
    private SessionManager sessionManager;

    @FXML
    private Label titleLabel;

    @FXML
    private Label clienteLabel;

    @FXML
    private ComboBox<User> barberoCombo;

    @FXML
    private ComboBox<Paquetes> paqueteCombo;

    @FXML
    private Label paqueteDescLabel;

    @FXML
    private Label paquetePrecioLabel;

    @FXML
    private DatePicker fechaPicker;

    @FXML
    private ComboBox<String> duracionCombo;

    @FXML
    private ComboBox<String> horaCombo;

    @FXML
    private Label dateWarningLabel;

    @FXML
    private Label timeInfoLabel;

    @FXML
    private Label summaryClienteLabel;

    @FXML
    private Label summaryBarberoLabel;

    @FXML
    private Label summaryPaqueteLabel;

    @FXML
    private Label summaryFechaHoraLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Label statusLabel;

    private Citas currentCita;
    private CitasController parentController;
    private User loggedUser;
    private int appointmentDurationMinutes = 30; // Default 30 minutes

    public void setParentController(CitasController parent) {
        this.parentController = parent;
    }

    @FXML
    public void initialize() {
        log.info("Initializing CitasFormController");
        
        // Setup listeners
        barberoCombo.setOnAction(e -> onBarberoSelected());
        paqueteCombo.setOnAction(e -> onPaqueteSelected());
        duracionCombo.setOnAction(e -> onDuracionSelected());
        fechaPicker.setOnAction(e -> onFechaSelected());
        horaCombo.setOnAction(e -> updateSummary());
        
        // Setup date picker - disable past dates
        fechaPicker.setDayCellFactory(picker -> new javafx.scene.control.DateCell() {
            @Override
            public void updateItem(java.time.LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setPrefHeight(40);
                if (date != null && date.isBefore(java.time.LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #f0f0f0;");
                }
            }
        });

        loadInitialData();
    }

    private void loadInitialData() {
        try {
            // Get logged user (cliente)
            loggedUser = sessionManager.getCurrentUser();
            if (loggedUser != null) {
                String clienteFullName = loggedUser.getNombre() + " " + 
                                        (loggedUser.getPrimerApellido() != null ? loggedUser.getPrimerApellido() : "") + " " +
                                        (loggedUser.getSegundoApellido() != null ? loggedUser.getSegundoApellido() : "");
                clienteLabel.setText(clienteFullName.trim());
            }

            // Load barberos (users with 'barbero' role)
            loadBarberos();

            // Load paquetes
            loadPaquetes();
            
            // Load duration options
            loadDuracionOptions();
        } catch (Exception e) {
            log.error("Error loading initial data", e);
            statusLabel.setText("Error loading data: " + e.getMessage());
        }
    }

    private void loadBarberos() {
        try {
            List<User> allUsers = userService.getAllUsers();
            List<User> barberos = allUsers.stream()
                    .filter(user -> user.getRoles() != null && 
                            user.getRoles().stream().anyMatch(r -> "barbero".equalsIgnoreCase(r.getName())))
                    .collect(Collectors.toList());

            ObservableList<User> barberoList = FXCollections.observableArrayList(barberos);
            barberoCombo.setItems(barberoList);

            // Custom cell factory to display barber name
            barberoCombo.setCellFactory(param -> new ListCell<User>() {
                @Override
                protected void updateItem(User item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getNombre() + " " + 
                               (item.getPrimerApellido() != null ? item.getPrimerApellido() : ""));
                    }
                }
            });

            barberoCombo.setButtonCell(new ListCell<User>() {
                @Override
                protected void updateItem(User item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getNombre() + " " + 
                               (item.getPrimerApellido() != null ? item.getPrimerApellido() : ""));
                    }
                }
            });
        } catch (Exception e) {
            log.error("Error loading barberos", e);
        }
    }

    private void loadPaquetes() {
        try {
            List<Paquetes> paquetes = paquetesService.getAllPaquetes();
            ObservableList<Paquetes> paqueteList = FXCollections.observableArrayList(paquetes);
            paqueteCombo.setItems(paqueteList);

            // Custom cell factory to display package info
            paqueteCombo.setCellFactory(param -> new ListCell<Paquetes>() {
                @Override
                protected void updateItem(Paquetes item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getNombre() + " - ₡" + item.getPrecio());
                    }
                }
            });

            paqueteCombo.setButtonCell(new ListCell<Paquetes>() {
                @Override
                protected void updateItem(Paquetes item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getNombre() + " - ₡" + item.getPrecio());
                    }
                }
            });
        } catch (Exception e) {
            log.error("Error loading paquetes", e);
        }
    }

    private void loadDuracionOptions() {
        try {
            ObservableList<String> duraciones = FXCollections.observableArrayList("30 minutos", "1 hora");
            duracionCombo.setItems(duraciones);
            duracionCombo.setValue("30 minutos");
            appointmentDurationMinutes = 30;
        } catch (Exception e) {
            log.error("Error loading duration options", e);
        }
    }

    private void onBarberoSelected() {
        horaCombo.getItems().clear();
        horaCombo.setValue(null);
        dateWarningLabel.setText("");
        if (fechaPicker.getValue() != null) {
            onFechaSelected();
        }
        updateSummary();
    }

    private void onDuracionSelected() {
        String selected = duracionCombo.getValue();
        if (selected != null) {
            if (selected.equals("30 minutos")) {
                appointmentDurationMinutes = 30;
            } else if (selected.equals("1 hora")) {
                appointmentDurationMinutes = 60;
            }
            timeInfoLabel.setText(selected);
            // Refresh available hours with new duration
            if (fechaPicker.getValue() != null) {
                onFechaSelected();
            }
        }
    }

    private void onPaqueteSelected() {
        Paquetes selected = paqueteCombo.getValue();
        if (selected != null) {
            paqueteDescLabel.setText(selected.getDescripcion() != null ? selected.getDescripcion() : "");
            paquetePrecioLabel.setText("₡" + selected.getPrecio());
        } else {
            paqueteDescLabel.setText("---");
            paquetePrecioLabel.setText("---");
        }
        updateSummary();
    }

    private void onFechaSelected() {
        final LocalDate selectedDate = fechaPicker.getValue();
        final User selectedBarbero = barberoCombo.getValue();

        horaCombo.getItems().clear();
        horaCombo.setValue(null);
        dateWarningLabel.setText("");

        if (selectedDate == null || selectedBarbero == null) {
            return;
        }

        try {
            // Get day of week in Spanish (to match database values)
            String dayName = getDayNameInSpanish(selectedDate);
            log.debug("Selected date: {}, Day name: {}", selectedDate, dayName);

            // Check if barber has working hours on this day
            List<Horarios> barberoHorarios = horariosService.getHorariosByUserId(selectedBarbero.getId());
            log.debug("Barber horarios count: {}", barberoHorarios.size());
            
            Horarios workingHours = barberoHorarios.stream()
                    .filter(h -> h.getDias() != null && h.getDias().stream()
                            .anyMatch(d -> d.toLowerCase().equals(dayName.toLowerCase())))
                    .findFirst()
                    .orElse(null);

            if (workingHours == null) {
                dateWarningLabel.setText("⚠️ El barbero no está disponible este día");
                horaCombo.setDisable(true);
                return;
            }

            horaCombo.setDisable(false);

            // Get breaks for this barber on this date
            List<Descansos> barberoDescansos = descansosService.getDescansosByUserId(selectedBarbero.getId());
            Set<LocalTime> breakTimes = new HashSet<>();
            
            for (Descansos descanso : barberoDescansos) {
                if (descanso.getDias() != null && descanso.getDias().stream()
                        .anyMatch(d -> d.toLowerCase().equals(dayName))) {
                    // Add all 30-min intervals that fall within this break
                    LocalTime breakStart = descanso.getInicio();
                    LocalTime breakEnd = descanso.getFin();
                    LocalTime current = breakStart;
                    while (!current.isAfter(breakEnd) && current.isBefore(breakEnd)) {
                        breakTimes.add(current);
                        current = current.plusMinutes(30);
                    }
                }
            }

            // Get all booked appointments for this barber on this date
            List<Citas> bookedAppointments = citasService.getCitasByBarberoId(selectedBarbero.getId()).stream()
                    .filter(c -> c.getFecha().equals(selectedDate))
                    .collect(Collectors.toList());
            
            Set<LocalTime> bookedTimes = new HashSet<>();
            for (Citas cita : bookedAppointments) {
                LocalTime appointmentStart = cita.getHora();
                LocalTime appointmentEnd = appointmentStart.plusMinutes(30); // Existing appointments assume 30min
                
                // Mark all 30-min slots that conflict with this appointment
                LocalTime current = appointmentStart;
                while (current.isBefore(appointmentEnd)) {
                    bookedTimes.add(current);
                    current = current.plusMinutes(30);
                }
            }

            // Generate available time slots with duration consideration
            LocalTime startTime = workingHours.getInicio();
            LocalTime endTime = workingHours.getFin();
            List<String> availableSlots = new ArrayList<>();
            LocalTime current = startTime;
            
            // Get current time if today
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime minBookingTime = now.plusMinutes(30); // At least 30 min in advance

            while (current.isBefore(endTime)) {
                final LocalTime timeSlot = current;
                LocalTime appointmentEnd = timeSlot.plusMinutes(appointmentDurationMinutes);
                
                // Check if appointment fits within working hours
                if (appointmentEnd.isAfter(endTime)) {
                    break;
                }
                
                // Check if any slot conflicts with breaks
                boolean conflictsWithBreak = false;
                LocalTime checkTime = timeSlot;
                while (checkTime.isBefore(appointmentEnd)) {
                    if (breakTimes.contains(checkTime)) {
                        conflictsWithBreak = true;
                        break;
                    }
                    checkTime = checkTime.plusMinutes(30);
                }
                
                // Check if any slot is already booked
                boolean isBooked = false;
                checkTime = timeSlot;
                while (checkTime.isBefore(appointmentEnd)) {
                    if (bookedTimes.contains(checkTime)) {
                        isBooked = true;
                        break;
                    }
                    checkTime = checkTime.plusMinutes(30);
                }
                
                // Check if booking is at least 30 minutes in advance (only for today)
                boolean tooSoon = false;
                if (selectedDate.equals(LocalDate.now())) {
                    LocalDateTime appointmentDateTime = LocalDateTime.of(selectedDate, timeSlot);
                    if (appointmentDateTime.isBefore(minBookingTime)) {
                        tooSoon = true;
                    }
                }

                if (!conflictsWithBreak && !isBooked && !tooSoon) {
                    availableSlots.add(timeSlot.format(DateTimeFormatter.ofPattern("HH:mm")));
                }

                current = current.plusMinutes(30);
            }

            if (availableSlots.isEmpty()) {
                dateWarningLabel.setText("⚠️ No hay horas disponibles este día");
                horaCombo.setDisable(true);
            } else {
                horaCombo.setItems(FXCollections.observableArrayList(availableSlots));
                horaCombo.setDisable(false);
            }

        } catch (Exception e) {
            log.error("Error loading available hours", e);
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    private void updateSummary() {
        // Cliente
        if (loggedUser != null) {
            String clienteFullName = loggedUser.getNombre() + " " + 
                                    (loggedUser.getPrimerApellido() != null ? loggedUser.getPrimerApellido() : "") + " " +
                                    (loggedUser.getSegundoApellido() != null ? loggedUser.getSegundoApellido() : "");
            summaryClienteLabel.setText(clienteFullName.trim());
        }

        // Barbero
        User selectedBarbero = barberoCombo.getValue();
        if (selectedBarbero != null) {
            String barberoFullName = selectedBarbero.getNombre() + " " + 
                                    (selectedBarbero.getPrimerApellido() != null ? selectedBarbero.getPrimerApellido() : "");
            summaryBarberoLabel.setText(barberoFullName.trim());
        } else {
            summaryBarberoLabel.setText("---");
        }

        // Paquete
        Paquetes selectedPaquete = paqueteCombo.getValue();
        if (selectedPaquete != null) {
            summaryPaqueteLabel.setText(selectedPaquete.getNombre() + " (₡" + selectedPaquete.getPrecio() + ")");
        } else {
            summaryPaqueteLabel.setText("---");
        }

        // Fecha y Hora
        LocalDate selectedDate = fechaPicker.getValue();
        String selectedTime = horaCombo.getValue();
        if (selectedDate != null && selectedTime != null) {
            String dayName = getDayNameInSpanish(selectedDate);
            String capitalizedDay = dayName.substring(0, 1).toUpperCase() + dayName.substring(1);
            String fechaHoraText = capitalizedDay + ", " + selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " " + selectedTime;
            summaryFechaHoraLabel.setText(fechaHoraText);
        } else {
            summaryFechaHoraLabel.setText("---");
        }
    }

    public void loadCita(Citas cita) {
        this.currentCita = cita;
        if (cita == null) {
            titleLabel.setText("Nueva Cita");
            return;
        }

        titleLabel.setText("Editar Cita");

        // Set barber - if barbero object is null, find it by ID
        if (cita.getBarbero() != null) {
            barberoCombo.setValue(cita.getBarbero());
        } else if (cita.getBarberoId() != null) {
            // Find barbero by ID from the combo items
            for (User user : barberoCombo.getItems()) {
                if (user.getId().equals(cita.getBarberoId())) {
                    barberoCombo.setValue(user);
                    break;
                }
            }
        }

        // Set package - if paquete object is null, find it by ID
        if (cita.getPaquete() != null) {
            paqueteCombo.setValue(cita.getPaquete());
            onPaqueteSelected();
        } else if (cita.getPaqueteId() != null) {
            // Find paquete by ID from the combo items
            for (Paquetes pkg : paqueteCombo.getItems()) {
                if (pkg.getId().equals(cita.getPaqueteId())) {
                    paqueteCombo.setValue(pkg);
                    onPaqueteSelected();
                    break;
                }
            }
        }

        // Set date
        if (cita.getFecha() != null) {
            fechaPicker.setValue(cita.getFecha());
        }

        // Set time
        if (cita.getHora() != null) {
            horaCombo.setValue(cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")));
        }

        updateSummary();
    }

    @FXML
    public void handleSave() {
        try {
            // Validate inputs
            if (barberoCombo.getValue() == null) {
                showAlert("Validación", "Seleccione un barbero", "");
                return;
            }
            if (paqueteCombo.getValue() == null) {
                showAlert("Validación", "Seleccione un paquete", "");
                return;
            }
            if (fechaPicker.getValue() == null) {
                showAlert("Validación", "Seleccione una fecha", "");
                return;
            }
            if (horaCombo.getValue() == null) {
                showAlert("Validación", "Seleccione una hora", "");
                return;
            }

            // Show loading overlay
            Parent root = titleLabel.getScene() != null ? titleLabel.getScene().getRoot() : null;
            final Node overlay = root != null ? UIUtils.showLoading(root instanceof Parent ? (Parent) root : (Parent) titleLabel.getParent(), "Guardando cita...") : null;

            // Create or update cita
            if (currentCita == null) {
                currentCita = new Citas();
            }

            currentCita.setClienteId(loggedUser.getId());
            currentCita.setBarberoId(barberoCombo.getValue().getId());
            currentCita.setPaqueteId(paqueteCombo.getValue().getId());
            currentCita.setFecha(fechaPicker.getValue());
            currentCita.setHora(LocalTime.parse(horaCombo.getValue(), DateTimeFormatter.ofPattern("HH:mm")));
            
            // Set día (day of week) in Spanish
            String dayName = getDayNameInSpanish(fechaPicker.getValue());
            currentCita.setDia(dayName);

            // Save in background thread
            new Thread(() -> {
                try {
                    if (currentCita.getId() == null) {
                        citasService.createCita(currentCita);
                    } else {
                        citasService.updateCita(currentCita.getId(), currentCita);
                    }
                    
                    javafx.application.Platform.runLater(() -> {
                        if (currentCita.getId() == null) {
                            statusLabel.setText("Cita creada exitosamente");
                        } else {
                            statusLabel.setText("Cita actualizada exitosamente");
                        }
                        
                        // Hide loading overlay
                        if (overlay != null && root != null) {
                            UIUtils.hideLoading(root instanceof Parent ? (Parent) root : (Parent) titleLabel.getParent(), overlay);
                        }
                        
                        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
                        pause.setOnFinished(e -> {
                            if (parentController != null) {
                                parentController.refreshCitas();
                            }
                            closeDialog();
                        });
                        pause.play();
                    });
                } catch (Exception e) {
                    log.error("Error saving cita", e);
                    javafx.application.Platform.runLater(() -> {
                        statusLabel.setText("Error: " + e.getMessage());
                        // Hide loading overlay on error
                        if (overlay != null && root != null) {
                            UIUtils.hideLoading(root instanceof Parent ? (Parent) root : (Parent) titleLabel.getParent(), overlay);
                        }
                        showAlert("Error", "No se pudo guardar la cita", e.getMessage());
                    });
                }
            }).start();

        } catch (Exception e) {
            log.error("Error saving cita", e);
            statusLabel.setText("Error: " + e.getMessage());
            showAlert("Error", "No se pudo guardar la cita", e.getMessage());
        }
    }

    @FXML
    public void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Convert LocalDate to Spanish day name (lunes, martes, etc.)
     * @param date LocalDate to convert
     * @return Spanish day name (without accents)
     */
    private String getDayNameInSpanish(LocalDate date) {
        // Map DayOfWeek to Spanish day names
        java.time.DayOfWeek dayOfWeek = date.getDayOfWeek();
        String dayName = switch(dayOfWeek) {
            case MONDAY -> "lunes";
            case TUESDAY -> "martes";
            case WEDNESDAY -> "miercoles";
            case THURSDAY -> "jueves";
            case FRIDAY -> "viernes";
            case SATURDAY -> "sabado";
            case SUNDAY -> "domingo";
        };
        return dayName;
    }
}
