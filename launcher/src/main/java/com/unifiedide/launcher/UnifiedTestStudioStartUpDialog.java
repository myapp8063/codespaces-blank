package com.unifiedide.launcher;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class UnifiedTestStudioStartUpDialog extends Dialog<String> {

    public UnifiedTestStudioStartUpDialog() {
        setTitle("Select Perspective or Action");
        setHeaderText("Choose a testing perspective or configure integrations.");

        ComboBox<String> perspectiveComboBox = new ComboBox<>();
        perspectiveComboBox.setItems(FXCollections.observableArrayList(
            "Web UI Automation",
            "API Testing",
            "ETL Testing",
            "Data Migration Testing",
            "Performance Testing"
        ));
        perspectiveComboBox.getSelectionModel().selectFirst();

        VBox perspectiveVBox = new VBox(5, new Label("Select a perspective:"), perspectiveComboBox);

        Button integrationsButton = new Button("API Integrations");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox mainLayout = new HBox(10);
        mainLayout.setAlignment(Pos.BOTTOM_CENTER);
        mainLayout.getChildren().addAll(perspectiveVBox, spacer, integrationsButton);
        
        VBox content = new VBox(10, mainLayout);
        content.setPadding(new Insets(20, 20, 10, 10));

        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                String selected = perspectiveComboBox.getValue();
                return selected != null ? selected.toUpperCase().replace(" ", "_") : null;
            }
            return null;
        });

        integrationsButton.setOnAction(event -> {
            IntegrationsDialog integrationsDialog = new IntegrationsDialog();
            integrationsDialog.showAndWait();
        });
    }
}