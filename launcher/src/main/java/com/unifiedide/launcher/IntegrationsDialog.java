package com.unifiedide.launcher;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.List;

import com.unifiedteststudio.integrations.ConfigurableIntegration;
import com.unifiedteststudio.integrations.IntegrationStatus;
import com.unifiedteststudio.integrations.IntegrationsManager;

public class IntegrationsDialog extends Dialog<Void> {

    public IntegrationsDialog() {
        setTitle("Manage Integrations");
        setHeaderText("Configure and monitor third-party service integrations.");

        IntegrationsManager integrationsManager = new IntegrationsManager();
        List<ConfigurableIntegration> integrations = integrationsManager.getAvailableIntegrations();

        TabPane tabPane = new TabPane();
        if (integrations.isEmpty()) {
            tabPane.getTabs().add(new Tab("No Integrations Found", new Label("No integrations were found on the classpath.")));
        } else {
            for (ConfigurableIntegration integration : integrations) {
                Tab tab = new Tab();
                
                Circle statusIndicator = new Circle(5);
                statusIndicator.fillProperty().bind(Bindings.createObjectBinding(() -> {
                    IntegrationStatus status = integration.getStatusProperty().get();
                    if (status == null) return Color.GRAY;
                    return switch (status) {
                        case ACTIVE -> Color.LIMEGREEN;
                        case INACTIVE -> Color.GRAY;
                        case ERROR -> Color.RED;
                    };
                }, integration.getStatusProperty()));

                HBox tabHeader = new HBox(5, statusIndicator, new Label(integration.getIntegrationName()));
                tabHeader.setPadding(new Insets(5));
                tab.setGraphic(tabHeader);
                
                tab.setContent(integration.getConfigurationNode());
                tab.setClosable(false);
                tabPane.getTabs().add(tab);
            }
        }

        getDialogPane().setContent(tabPane);
        getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
        getDialogPane().setPrefSize(800, 600);
    }
}