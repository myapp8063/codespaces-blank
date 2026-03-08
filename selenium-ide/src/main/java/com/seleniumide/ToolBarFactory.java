package com.seleniumide;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.beans.property.BooleanProperty;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/**
 * Small factory for creating the application toolbar.
 */
public final class ToolBarFactory {
    private ToolBarFactory() {}


    public static ToolBar create(EventHandler<ActionEvent> newHandler,
                                 EventHandler<ActionEvent> openHandler,
                                 EventHandler<ActionEvent> saveHandler,
                                 EventHandler<ActionEvent> runHandler,
                                 EventHandler<ActionEvent> stopHandler,
                                 BooleanProperty runEnabled,
                                 EventHandler<ActionEvent> configHandler,
                                 EventHandler<ActionEvent> scriptTestHandler,
                                 EventHandler<ActionEvent> executionPanelHandler) {
        ToolBar toolBar = new ToolBar();
        toolBar.setStyle("-fx-background-color: #f9f9f9;");

        Button newButton = new Button("📄 New");
        if (newHandler != null) newButton.setOnAction(newHandler);
        Button openButton = new Button("📁 Open");
        if (openHandler != null) openButton.setOnAction(openHandler);
        Button saveButton = new Button("💾 Save");
        if (saveHandler != null) saveButton.setOnAction(saveHandler);

        toolBar.getItems().addAll(newButton, openButton, saveButton);
        toolBar.getItems().add(new Separator());

        Button toolbarRunButton = new Button("▶ Run Tests");
        toolbarRunButton.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px; -fx-font-weight: bold;");
        if (runHandler != null) toolbarRunButton.setOnAction(runHandler);
        if (runEnabled != null) {
            // bind disable to the inverse of runEnabled (true => enabled)
            toolbarRunButton.disableProperty().bind(runEnabled.not());
        }
        Button stopButton = new Button("⏹ Stop");
        if (stopHandler != null) stopButton.setOnAction(stopHandler);
        
        Button scriptTestButton = new Button("🎬 Script Test");
        scriptTestButton.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");
        if (scriptTestHandler != null) scriptTestButton.setOnAction(scriptTestHandler);
        
        toolBar.getItems().addAll(toolbarRunButton, stopButton, scriptTestButton);

        toolBar.getItems().add(new Separator());

        Button configButton = new Button("⚙️ Config");
        configButton.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");
        if (configHandler != null) configButton.setOnAction(configHandler);
        toolBar.getItems().add(configButton);
        
        toolBar.getItems().add(new Separator());

        Region spacer = new Region();
        toolBar.getItems().add(spacer);
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Button executionPanelButton = new Button("Execution Panel");
        executionPanelButton.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");
        if (executionPanelHandler != null) executionPanelButton.setOnAction(executionPanelHandler);
        toolBar.getItems().add(executionPanelButton);
        
        toolBar.getItems().add(new Separator());

        Label statusIconLabel = new Label("●");
        statusIconLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #107c10;");
        Label readyLabel = new Label("Ready");
        readyLabel.setStyle("-fx-font-size: 11px;");
        toolBar.getItems().addAll(statusIconLabel, readyLabel);

        return toolBar;
    }
}
