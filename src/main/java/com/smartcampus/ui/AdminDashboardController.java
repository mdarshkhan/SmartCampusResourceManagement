package com.smartcampus.ui;

import com.smartcampus.models.Resource;
import com.smartcampus.services.ResourceService;
import com.smartcampus.util.AlertUtils;
import com.smartcampus.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdminDashboardController {

    @FXML
    private TableView<Resource> resourceTable;

    @FXML
    private TableColumn<Resource, Integer> idColumn;

    @FXML
    private TableColumn<Resource, String> nameColumn;

    @FXML
    private TableColumn<Resource, String> descriptionColumn;

    @FXML
    private TableColumn<Resource, Integer> totalColumn;

    @FXML
    private TableColumn<Resource, Integer> availableColumn;

    @FXML
    private TextField nameField;

    @FXML
    private TextArea descriptionField;

    @FXML
    private TextField totalField;

    @FXML
    private TextField availableField;

    @FXML
    private Button saveButton;

    private final ResourceService resourceService;
    private final ObservableList<Resource> resources = FXCollections.observableArrayList();

    private Resource selectedResource;

    public AdminDashboardController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalQuantity"));
        availableColumn.setCellValueFactory(new PropertyValueFactory<>("availableQuantity"));

        resourceTable.setItems(resources);
        resourceTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedResource = newSelection;
            populateForm(newSelection);
            saveButton.setText(newSelection == null ? "Create" : "Update");
        });

        refreshResources();
    }

    @FXML
    private void handleSave() {
        String name = nameField.getText();
        String description = descriptionField.getText();

        Integer totalQuantity = parseInteger(totalField.getText(), "Total Quantity");
        Integer availableQuantity = parseInteger(availableField.getText(), "Available Quantity");

        if (name == null || name.isBlank()) {
            AlertUtils.showWarning("Validation Error", "Resource name is required.");
            return;
        }
        if (totalQuantity == null || availableQuantity == null) {
            return;
        }
        if (availableQuantity > totalQuantity) {
            AlertUtils.showWarning("Validation Error", "Available quantity cannot exceed total quantity.");
            return;
        }

        try {
            if (selectedResource == null) {
                resourceService.createResource(name, description, totalQuantity, availableQuantity);
                AlertUtils.showInfo("Resource Created", "Resource has been created successfully.");
            } else {
                resourceService.updateResource(selectedResource.getId(), name, description, totalQuantity, availableQuantity);
                AlertUtils.showInfo("Resource Updated", "Resource has been updated successfully.");
            }
            clearForm();
            refreshResources();
        } catch (IllegalStateException e) {
            AlertUtils.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedResource == null) {
            AlertUtils.showWarning("Selection Required", "Please select a resource to delete.");
            return;
        }
        try {
            resourceService.deleteResource(selectedResource.getId());
            AlertUtils.showInfo("Resource Deleted", "Resource has been deleted successfully.");
            clearForm();
            refreshResources();
        } catch (IllegalStateException e) {
            AlertUtils.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        refreshResources();
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void handleLogout() {
        SceneManager.logout();
    }

    private void refreshResources() {
        resources.setAll(resourceService.getAllResources());
    }

    private void populateForm(Resource resource) {
        if (resource == null) {
            clearForm();
            return;
        }
        nameField.setText(resource.getName());
        descriptionField.setText(resource.getDescription());
        totalField.setText(String.valueOf(resource.getTotalQuantity()));
        availableField.setText(String.valueOf(resource.getAvailableQuantity()));
    }

    private void clearForm() {
        resourceTable.getSelectionModel().clearSelection();
        selectedResource = null;
        nameField.clear();
        descriptionField.clear();
        totalField.clear();
        availableField.clear();
        saveButton.setText("Create");
    }

    private Integer parseInteger(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            AlertUtils.showWarning("Validation Error", fieldName + " is required.");
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            AlertUtils.showWarning("Validation Error", fieldName + " must be a number.");
            return null;
        }
    }
}

