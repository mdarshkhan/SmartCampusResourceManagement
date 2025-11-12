package com.smartcampus.ui;

import com.smartcampus.models.Booking;
import com.smartcampus.models.Resource;
import com.smartcampus.models.User;
import com.smartcampus.services.BookingService;
import com.smartcampus.services.ResourceService;
import com.smartcampus.util.AlertUtils;
import com.smartcampus.util.SceneManager;
import com.smartcampus.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public class StudentDashboardController {

    @FXML
    private TableView<Resource> availableResourcesTable;

    @FXML
    private TableColumn<Resource, String> availableNameColumn;

    @FXML
    private TableColumn<Resource, String> availableDescriptionColumn;

    @FXML
    private TableColumn<Resource, Integer> availableQuantityColumn;

    @FXML
    private TableView<Booking> bookingsTable;

    @FXML
    private TableColumn<Booking, Integer> bookingResourceIdColumn;

    @FXML
    private TableColumn<Booking, String> bookingStartColumn;

    @FXML
    private TableColumn<Booking, String> bookingEndColumn;

    @FXML
    private TableColumn<Booking, String> bookingStatusColumn;

    @FXML
    private DatePicker bookingDatePicker;

    @FXML
    private TextField startTimeField;

    @FXML
    private TextField durationHoursField;

    private final ResourceService resourceService;
    private final BookingService bookingService;

    private final ObservableList<Resource> availableResources = FXCollections.observableArrayList();
    private final ObservableList<Booking> bookings = FXCollections.observableArrayList();

    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public StudentDashboardController(ResourceService resourceService, BookingService bookingService) {
        this.resourceService = resourceService;
        this.bookingService = bookingService;
    }

    @FXML
    private void initialize() {
        availableNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        availableDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        availableQuantityColumn.setCellValueFactory(new PropertyValueFactory<>("availableQuantity"));
        availableResourcesTable.setItems(availableResources);

        bookingResourceIdColumn.setCellValueFactory(new PropertyValueFactory<>("resourceId"));
        bookingStartColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getStartTime().format(dateTimeFormatter)));
        bookingEndColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getEndTime().format(dateTimeFormatter)));
        bookingStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        bookingsTable.setItems(bookings);

        bookingDatePicker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : date.toString();
            }

            @Override
            public LocalDate fromString(String string) {
                return (string == null || string.isBlank()) ? null : LocalDate.parse(string);
            }
        });

        bookingDatePicker.setValue(LocalDate.now());
        startTimeField.setText("09:00");
        durationHoursField.setText("2");

        refreshAvailableResources();
        refreshBookings();
    }

    @FXML
    private void handleRequestBooking() {
        Resource selected = availableResourcesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtils.showWarning("Selection Required", "Please select a resource to book.");
            return;
        }
        LocalDate date = bookingDatePicker.getValue();
        if (date == null) {
            AlertUtils.showWarning("Validation Error", "Please choose a booking date.");
            return;
        }

        LocalTime startTime;
        try {
            startTime = LocalTime.parse(startTimeField.getText(), timeFormatter);
        } catch (DateTimeParseException e) {
            AlertUtils.showWarning("Validation Error", "Start time must be in HH:mm format.");
            return;
        }

        int durationHours;
        try {
            durationHours = Integer.parseInt(durationHoursField.getText());
        } catch (NumberFormatException e) {
            AlertUtils.showWarning("Validation Error", "Duration must be a valid number of hours.");
            return;
        }

        if (durationHours <= 0) {
            AlertUtils.showWarning("Validation Error", "Duration must be greater than zero.");
            return;
        }

        LocalDateTime startDateTime = LocalDateTime.of(date, startTime);
        LocalDateTime endDateTime = startDateTime.plusHours(durationHours);

        User currentUser = SessionManager.getInstance()
                .getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("No user in session"));

        try {
            boolean created = bookingService.createBooking(
                    currentUser.getId(),
                    selected.getId(),
                    startDateTime,
                    endDateTime,
                    "PENDING"
            );
            if (created) {
                AlertUtils.showInfo("Booking Requested", "Your booking request has been registered.");
                refreshAvailableResources();
                refreshBookings();
            } else {
                AlertUtils.showWarning("Unavailable", "The selected resource is no longer available.");
            }
        } catch (IllegalStateException e) {
            AlertUtils.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        refreshAvailableResources();
        refreshBookings();
    }

    @FXML
    private void handleLogout() {
        SceneManager.logout();
    }

    private void refreshAvailableResources() {
        availableResources.setAll(resourceService.getAvailableResources());
    }

    private void refreshBookings() {
        User user = SessionManager.getInstance()
                .getCurrentUser()
                .orElse(null);
        if (Objects.isNull(user)) {
            bookings.clear();
        } else {
            bookings.setAll(bookingService.getBookingsForUser(user.getId()));
        }
    }
}

