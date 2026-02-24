package com.seleniumide;

import javafx.application.Application;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main SeleniumIDE Application Entry Point.
 * This class is responsible only for launching the AppController.
 */
public class SeleniumIDEApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(SeleniumIDEApplication.class);

    @Override
    public void start(Stage stage) {
        try {
            AppController controller = new AppController();
            controller.start(stage);
        } catch (Exception ex) {
            logger.error("Failed to start AppController", ex);
            // In case of a catastrophic failure, show an alert and exit.
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Fatal Error");
            alert.setHeaderText("Application failed to start.");
            alert.setContentText("A critical error occurred and the application cannot continue.\n" + ex.getMessage());
            alert.showAndWait();
            javafx.application.Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
