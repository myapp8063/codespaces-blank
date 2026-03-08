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

public class JiraIntegration implements ConfigurableIntegration {

    private final ObjectProperty<IntegrationStatus> status = new SimpleObjectProperty<>(IntegrationStatus.INACTIVE);
    private final UnifiedSettingsManager settingsManager = UnifiedSettingsManager.getInstance();

    @Override
    public String getIntegrationName() {
        return "Jira";
    }

    @Override
    public String getIntegrationDescription() {
        return "Connect to Jira for defect tracking and test management.";
    }

    @Override
    public IntegrationType getIntegrationType() {
        return IntegrationType.ALM;
    }

    @Override
    public Node getConfigurationNode() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        
        Label urlLabel = new Label("Jira URL:");
        TextField urlField = new TextField(settingsManager.getSetting("jira.url", ""));
        Label userLabel = new Label("Jira Username:");
        TextField userField = new TextField(settingsManager.getSetting("jira.username", ""));
        Label tokenLabel = new Label("Jira API Token:");
        PasswordField tokenField = new PasswordField();
        tokenField.setText(settingsManager.getSetting("jira.token", ""));

        urlField.textProperty().addListener((obs, oldVal, newVal) -> {
            settingsManager.setSetting("jira.url", newVal);
            updateStatus(newVal, userField.getText(), tokenField.getText());
        });

        userField.textProperty().addListener((obs, oldVal, newVal) -> {
            settingsManager.setSetting("jira.username", newVal);
            updateStatus(urlField.getText(), newVal, tokenField.getText());
        });

        tokenField.textProperty().addListener((obs, oldVal, newVal) -> {
            settingsManager.setSetting("jira.token", newVal);
            updateStatus(urlField.getText(), userField.getText(), newVal);
        });

        grid.add(urlLabel, 0, 0);
        grid.add(urlField, 1, 0);
        grid.add(userLabel, 0, 1);
        grid.add(userField, 1, 1);
        grid.add(tokenLabel, 0, 2);
        grid.add(tokenField, 1, 2);

        updateStatus(urlField.getText(), userField.getText(), tokenField.getText());

        return grid;
    }

    private void updateStatus(String url, String username, String token) {
        if (url != null && !url.isEmpty() && username != null && !username.isEmpty() && token != null && !token.isEmpty()) {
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