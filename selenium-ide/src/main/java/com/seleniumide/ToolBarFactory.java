package com.seleniumide;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.beans.property.BooleanProperty;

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
                                 BooleanProperty runEnabled) {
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
        toolBar.getItems().addAll(toolbarRunButton, stopButton);

        toolBar.getItems().add(new Separator());

        Label statusIconLabel = new Label("●");
        statusIconLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #107c10;");
        Label readyLabel = new Label("Ready");
        readyLabel.setStyle("-fx-font-size: 11px;");
        toolBar.getItems().addAll(statusIconLabel, readyLabel);

        return toolBar;
    }
}
