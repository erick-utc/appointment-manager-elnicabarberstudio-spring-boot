package com.elnicabarberstudio.ui.controller;

import com.elnicabarberstudio.model.Citas;
import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.service.CitasService;
import com.elnicabarberstudio.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.application.Platform;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@Slf4j
public class CitasCalendarController {

    @Autowired
    private CitasService citasService;

    @Autowired
    private UserService userService;

    @Autowired
    private ApplicationContext applicationContext;

    @FXML
    private Label weekLabel;

    @FXML
    private ComboBox<User> barberoCombo;

    @FXML
    private Label statusLabel;

    @FXML
    private VBox calendarContainer;

    @FXML
    private Button prevWeekButton;

    @FXML
    private Button nextWeekButton;

    @FXML
    private Button backButton;

    private LocalDate weekStart;
    private User selectedBarbero;
    private List<Citas> allCitas;

    private final int START_HOUR = 8;  // 8 AM
    private final int END_HOUR = 18;   // 6 PM
    private final int SLOT_MINUTES = 30;

    @FXML
    public void initialize() {
        log.info("Initializing Citas Calendar Controller");
        weekStart = getWeekStart(LocalDate.now());
        loadBarberos();
        loadCalendar();
    }

    private void loadBarberos() {
        try {
            List<User> barberos = userService.getAllBarbers();
            ObservableList<User> barberoList = FXCollections.observableArrayList(barberos);
            
            // Add "Todos" option
            User todosOption = new User();
            todosOption.setId(-1L);
            todosOption.setNombre("Todos los Barberos");
            barberoList.add(0, todosOption);
            
            barberoCombo.setItems(barberoList);
            barberoCombo.setCellFactory(param -> new ListCell<User>() {
                @Override
                protected void updateItem(User item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getNombre() + " " + (item.getPrimerApellido() != null ? item.getPrimerApellido() : ""));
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
                        setText(item.getNombre() + " " + (item.getPrimerApellido() != null ? item.getPrimerApellido() : ""));
                    }
                }
            });
            barberoCombo.setValue(barberoList.get(0));
        } catch (Exception e) {
            log.error("Error loading barberos", e);
            statusLabel.setText("Error loading barberos");
        }
    }

    private void loadCalendar() {
        try {
            allCitas = citasService.getAllCitas();
            renderCalendar();
        } catch (Exception e) {
            log.error("Error loading calendar", e);
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    private void renderCalendar() {
        calendarContainer.getChildren().clear();

        // Update week label
        LocalDate weekEnd = weekStart.plusDays(6);
        weekLabel.setText("Semana del " + weekStart.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + 
                         " al " + weekEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        // Create header with days
        HBox headerBox = createDayHeader();
        calendarContainer.getChildren().add(headerBox);

        // Create time grid
        for (int hour = START_HOUR; hour < END_HOUR; hour++) {
            for (int slot = 0; slot < 60; slot += SLOT_MINUTES) {
                LocalTime slotTime = LocalTime.of(hour, slot);
                HBox timeSlotBox = createTimeSlot(slotTime);
                calendarContainer.getChildren().add(timeSlotBox);
            }
        }

        statusLabel.setText("Showing week: " + weekStart.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

    private HBox createDayHeader() {
        HBox header = new HBox(1);
        header.setStyle("-fx-border-color: #ccc; -fx-border-width: 0 0 2 0; -fx-padding: 10;");

        // Time column
        VBox timeCol = new VBox();
        timeCol.setPrefWidth(100);
        timeCol.setMinWidth(100);
        timeCol.setMaxWidth(100);
        timeCol.setStyle("-fx-alignment: center; -fx-font-weight: bold;");
        timeCol.getChildren().add(new Label("Hora"));
        HBox.setHgrow(timeCol, Priority.NEVER);

        header.getChildren().add(timeCol);

        // Day columns
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            VBox dayCol = new VBox();
            dayCol.setPrefWidth(170);
            dayCol.setMinWidth(170);
            dayCol.setMaxWidth(170);
            dayCol.setStyle("-fx-alignment: center; -fx-font-weight: bold; -fx-border-color: #ddd; -fx-border-width: 0 1 0 0;");
            
            String dayName = getDayNameInSpanish(day);
            String capitalizedDay = dayName.substring(0, 1).toUpperCase() + dayName.substring(1);
            Label dayLabel = new Label(capitalizedDay);
            dayLabel.setStyle("-fx-font-weight: bold;");
            
            Label dateLabel = new Label(day.format(DateTimeFormatter.ofPattern("dd/MM")));
            dateLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #666;");
            
            dayCol.getChildren().addAll(dayLabel, dateLabel);
            HBox.setHgrow(dayCol, Priority.NEVER);
            header.getChildren().add(dayCol);
        }

        return header;
    }

    private HBox createTimeSlot(LocalTime time) {
        HBox slotBox = new HBox(1);
        slotBox.setStyle("-fx-border-color: #eee; -fx-border-width: 0 0 1 0; -fx-padding: 5;");
        slotBox.setMinHeight(40);

        // Time label
        VBox timeCol = new VBox();
        timeCol.setPrefWidth(100);
        timeCol.setMinWidth(100);
        timeCol.setMaxWidth(100);
        timeCol.setAlignment(Pos.CENTER_LEFT);
        timeCol.setStyle("-fx-padding: 5; -fx-border-color: #ddd; -fx-border-width: 0 1 0 0;");
        Label timeLabel = new Label(time.format(DateTimeFormatter.ofPattern("HH:mm")));
        timeLabel.setStyle("-fx-font-size: 10;");
        timeCol.getChildren().add(timeLabel);
        HBox.setHgrow(timeCol, Priority.NEVER);
        slotBox.getChildren().add(timeCol);

        // Day cells
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            VBox dayCell = new VBox();
            dayCell.setPrefWidth(170);
            dayCell.setMinWidth(170);
            dayCell.setMaxWidth(170);
            dayCell.setStyle("-fx-border-color: #ddd; -fx-border-width: 0 1 0 0; -fx-padding: 2;");
            dayCell.setAlignment(Pos.TOP_LEFT);

            // Get citas for this day and time
            List<Citas> dayTimeCitas = filterCitasForSlot(day, time);
            
            for (Citas cita : dayTimeCitas) {
                Label citaLabel = createCitaLabel(cita);
                dayCell.getChildren().add(citaLabel);
            }

            HBox.setHgrow(dayCell, Priority.NEVER);
            slotBox.getChildren().add(dayCell);
        }

        return slotBox;
    }

    private List<Citas> filterCitasForSlot(LocalDate day, LocalTime slotTime) {
        List<Citas> citasForSlot = allCitas.stream()
                .filter(c -> c.getFecha() != null && c.getFecha().equals(day))
                .filter(c -> c.getHora() != null && c.getHora().equals(slotTime))
                .collect(Collectors.toList());

        // Apply barbero filter if selected
        User selectedBarbero = barberoCombo.getValue();
        if (selectedBarbero != null && selectedBarbero.getId() != -1) {
            citasForSlot = citasForSlot.stream()
                    .filter(c -> c.getBarbero() != null && c.getBarbero().getId().equals(selectedBarbero.getId()))
                    .collect(Collectors.toList());
        }

        return citasForSlot;
    }

    private Label createCitaLabel(Citas cita) {
        String text = "";
        if (cita.getCliente() != null) {
            text += cita.getCliente().getNombre();
        }
        if (cita.getBarbero() != null) {
            text += " (" + cita.getBarbero().getNombre() + ")";
        }

        Label label = new Label(text);
        label.setStyle("-fx-font-size: 9; -fx-padding: 2; -fx-background-color: #e3f2fd; " +
                      "-fx-border-color: #2196f3; -fx-border-width: 1; -fx-border-radius: 2; " +
                      "-fx-text-wrap: true;");
        label.setWrapText(true);
        label.setMaxWidth(140);
        return label;
    }

    @FXML
    public void handlePrevWeek() {
        weekStart = weekStart.minusWeeks(1);
        renderCalendar();
    }

    @FXML
    public void handleNextWeek() {
        weekStart = weekStart.plusWeeks(1);
        renderCalendar();
    }

    @FXML
    public void handleBarberoFilter() {
        renderCalendar();
    }

    @FXML
    public void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/citas.fxml"));
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 600));
            stage.setTitle("Citas");
        } catch (Exception e) {
            log.error("Error navigating back", e);
        }
    }

    private LocalDate getWeekStart(LocalDate date) {
        return date.minusDays(date.getDayOfWeek().getValue() - 1);
    }

    private String getDayNameInSpanish(LocalDate date) {
        java.time.DayOfWeek dayOfWeek = date.getDayOfWeek();
        return switch(dayOfWeek) {
            case MONDAY -> "lunes";
            case TUESDAY -> "martes";
            case WEDNESDAY -> "miercoles";
            case THURSDAY -> "jueves";
            case FRIDAY -> "viernes";
            case SATURDAY -> "sabado";
            case SUNDAY -> "domingo";
        };
    }
}
