package com.unifiedteststudio.integrations.providers;

import com.unifiedteststudio.integrations.ConfigurableIntegration;
import com.unifiedteststudio.integrations.IntegrationStatus;
import com.unifiedteststudio.integrations.IntegrationType;
import com.unifiedteststudio.integrations.UnifiedSettingsManager;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

public class BrowserStackIntegration implements ConfigurableIntegration {

    private final ObjectProperty<IntegrationStatus> status = new SimpleObjectProperty<>(IntegrationStatus.INACTIVE);
    private final UnifiedSettingsManager settingsManager = UnifiedSettingsManager.getInstance();

    @Override
    public String getIntegrationName() {
        return "BrowserStack";
    }

    @Override
    public String getIntegrationDescription() {
        return "Run your Selenium tests on the BrowserStack cloud grid.";
    }

    @Override
    public IntegrationType getIntegrationType() {
        return IntegrationType.CLOUD_GRID;
    }

    @Override
    public Node getConfigurationNode() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        Label userLabel = new Label("BrowserStack Username:");
        TextField userField = new TextField(settingsManager.getSetting("browserstack.username", ""));
        Label keyLabel = new Label("BrowserStack Access Key:");
        PasswordField keyField = new PasswordField();
        keyField.setText(settingsManager.getSetting("browserstack.key", ""));

        userField.textProperty().addListener((obs, oldVal, newVal) -> {
            settingsManager.setSetting("browserstack.username", newVal);
            updateStatus(newVal, keyField.getText());
        });

        keyField.textProperty().addListener((obs, oldVal, newVal) -> {
            settingsManager.setSetting("browserstack.key", newVal);
            updateStatus(userField.getText(), newVal);
        });

        grid.add(userLabel, 0, 0);
        grid.add(userField, 1, 0);
        grid.add(keyLabel, 0, 1);
        grid.add(keyField, 1, 1);

        updateStatus(userField.getText(), keyField.getText());

        return grid;
    }

    private void updateStatus(String username, String key) {
        if (username != null && !username.isEmpty() && key != null && !key.isEmpty()) {
            status.set(IntegrationStatus.ACTIVE);
        } else {
            status.set(IntegrationStatus.INACTIVE);
        }
    }

    @Override
    public ReadOnlyObjectProperty<IntegrationStatus> getStatusProperty() {
        return status;
    }
}