package com.seleniumide;

import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/**
 * Small factory for creating a status bar.
 */
public final class StatusBarFactory {
    private StatusBarFactory() {}

    public static HBox create() {
        HBox statusBar = new HBox(15);
        statusBar.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #d0d0d0; -fx-border-width: 1 0 0 0; -fx-padding: 5px 10px;");
        Label versionLabel = new Label("v1.0.0");
        versionLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
        Separator sep1 = new Separator();
        sep1.setStyle("-fx-orientation: vertical;");
        Label memoryLabel = new Label(String.format("Memory: %dMB / %dMB", 
            (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1024 / 1024,
            Runtime.getRuntime().totalMemory() / 1024 / 1024));
        memoryLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        Label readyLabel = new Label("Ready");
        readyLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #107c10; -fx-font-weight: bold;");
        statusBar.getChildren().addAll(versionLabel, sep1, memoryLabel, spacer, readyLabel);
        return statusBar;
    }
}
