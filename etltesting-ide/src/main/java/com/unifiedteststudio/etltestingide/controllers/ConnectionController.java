package com.unifiedteststudio.etltestingide.controllers;

import com.unifiedteststudio.etltestingide.models.ConnectionDetails;
import com.unifiedteststudio.etltestingide.models.CsvConnectionDetails;
import com.unifiedteststudio.etltestingide.models.DatabaseConnectionDetails;
import com.unifiedteststudio.etltestingide.services.ConnectionStorageService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;

public class ConnectionController {

    // Left Pane
    @FXML
    private ListView<ConnectionDetails> savedConnectionsList;

    // Right Pane - Common
    @FXML
    private TextField connectionNameField;
    @FXML
    private ComboBox<String> connectionTypeCombo;

    // Right Pane - Database Fields
    @FXML
    private VBox dbFieldsBox;
    @FXML
    private ComboBox<String> dbTypeCombo;
    @FXML
    private TextField hostField;
    @FXML
    private TextField portField;
    @FXML
    private TextField dbNameField;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    // Right Pane - CSV Fields
    @FXML
    private VBox csvFieldsBox;
    @FXML
    private TextField filePathField;
    @FXML
    private Button browseButton;

    // Buttons
    @FXML
    private Button testButton;
    @FXML
    private Button saveButton;

    private final ObservableList<ConnectionDetails> savedConnections = FXCollections.observableArrayList();
    private ConnectionStorageService storageService;

    @FXML
    private void initialize() {
        storageService = new ConnectionStorageService();

        // Initialize the ListView
        savedConnectionsList.setItems(savedConnections);

        // Load saved connections
        loadConnections();

        // Initialize ComboBoxes
        connectionTypeCombo.setItems(FXCollections.observableArrayList("Database", "CSV File"));
        dbTypeCombo.setItems(FXCollections.observableArrayList("MySQL", "PostgreSQL", "SQL Server", "Oracle"));

        // Add a listener to the connection type combo box
        connectionTypeCombo.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if (newValue == null) return;
            switch (newValue) {
                case "Database":
                    dbFieldsBox.setVisible(true);
                    dbFieldsBox.setManaged(true);
                    csvFieldsBox.setVisible(false);
                    csvFieldsBox.setManaged(false);
                    break;
                case "CSV File":
                    csvFieldsBox.setVisible(true);
                    csvFieldsBox.setManaged(true);
                    dbFieldsBox.setVisible(false);
                    dbFieldsBox.setManaged(false);
                    break;
            }
        });
        
        // Set initial state
        connectionTypeCombo.getSelectionModel().select("Database");
        
        // Setup browse button action
        browseButton.setOnAction(event -> onBrowseFile());
    }

    @FXML
    private void onTestConnection() {
        // Logic to test the connection will be implemented here
        System.out.println("Testing connection...");
        showAlert("Test Connection", "This feature is not yet implemented.", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void onSaveConnection() {
        String connectionName = connectionNameField.getText();
        if (connectionName == null || connectionName.trim().isEmpty()) {
            showAlert("Save Error", "Connection Name cannot be empty.", Alert.AlertType.ERROR);
            return;
        }

        String connectionType = connectionTypeCombo.getValue();
        ConnectionDetails newConnection = null;

        if ("Database".equals(connectionType)) {
            newConnection = new DatabaseConnectionDetails(
                connectionName,
                dbTypeCombo.getValue(),
                hostField.getText(),
                portField.getText(),
                dbNameField.getText(),
                usernameField.getText(),
                passwordField.getText() // Warning: Storing passwords in plaintext is insecure
            );
        } else if ("CSV File".equals(connectionType)) {
            String filePath = filePathField.getText();
            if (filePath == null || filePath.trim().isEmpty()) {
                showAlert("Save Error", "File Path cannot be empty for a CSV connection.", Alert.AlertType.ERROR);
                return;
            }
            newConnection = new CsvConnectionDetails(connectionName, filePath);
        }

        if (newConnection != null) {
            savedConnections.add(newConnection);
            try {
                storageService.saveConnections(savedConnections);
                showAlert("Success", "Connection saved successfully!", Alert.AlertType.INFORMATION);
                clearForm();
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Save Error", "Failed to save connections to file.", Alert.AlertType.ERROR);
            }
        }
    }
    
    private void loadConnections() {
        try {
            savedConnections.setAll(storageService.loadConnections());
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Load Error", "Failed to load connections from file.", Alert.AlertType.ERROR);
        }
    }
    
    private void clearForm() {
        connectionNameField.clear();
        dbTypeCombo.getSelectionModel().clearSelection();
        hostField.clear();
        portField.clear();
        dbNameField.clear();
        usernameField.clear();
        passwordField.clear();
        filePathField.clear();
    }
    
    private void showAlert(String title, String content, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void onBrowseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open CSV File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
                new FileChooser.ExtensionFilter("All Files", "*.*"));
        File selectedFile = fileChooser.showOpenDialog(browseButton.getScene().getWindow());
        if (selectedFile != null) {
            filePathField.setText(selectedFile.getAbsolutePath());
        }
    }
}
