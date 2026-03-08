package com.yourcompany.etlide.controllers;

import com.yourcompany.etlide.db.DBConnectionTest;
import com.yourcompany.etlide.db.DBType;
import com.yourcompany.etlide.services.ConnectionService;
import com.yourcompany.etlide.storage.DBConfigStore;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ConnectionController {

    @FXML private ComboBox<DBType> dbTypeCombo;
    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private TextField dbNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ListView<String> savedConnectionsList;

    private final ConnectionService service = new ConnectionService();

    @FXML
    public void initialize() {
        dbTypeCombo.getItems().addAll(DBType.values());
        savedConnectionsList.getItems().addAll(DBConfigStore.loadSavedNames());
    }

    @FXML
    public void onTestConnection() {
        try {
            String status = DBConnectionTest.test(
                    dbTypeCombo.getValue(),
                    hostField.getText(),
                    portField.getText(),
                    dbNameField.getText(),
                    usernameField.getText(),
                    passwordField.getText()
            );
            showAlert("Connection Status", status);
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    @FXML
    public void onSaveConnection() {
        service.saveConnection(
                dbTypeCombo.getValue(),
                hostField.getText(),
                portField.getText(),
                dbNameField.getText(),
                usernameField.getText(),
                passwordField.getText()
        );
        savedConnectionsList.getItems().setAll(DBConfigStore.loadSavedNames());
        showAlert("Success", "Connection Saved!");
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(title);
        a.setContentText(msg);
        a.show();
    }
}