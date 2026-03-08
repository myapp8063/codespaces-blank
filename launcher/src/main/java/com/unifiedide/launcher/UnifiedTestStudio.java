package com.unifiedide.launcher;

import com.seleniumide.SeleniumIDEApplication;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.Optional;

public class UnifiedTestStudio extends Application {

    @Override
    public void start(Stage primaryStage) {
        UnifiedTestStudioStartUpDialog dialog = new UnifiedTestStudioStartUpDialog();
        Optional<String> result = dialog.showAndWait();

        primaryStage.hide(); // Hide the initial dialog stage

        result.ifPresent(selection -> {
            try {
                Stage ideStage = new Stage();
                switch (selection) {
                    case "WEB_UI_AUTOMATION":
                        System.out.println("Launching Web UI Automation Perspective...");
                        new SeleniumIDEApplication().start(ideStage);
                        break;
                    case "API_TESTING":
                        System.out.println("Launching API Testing Perspective...");
                        new com.apitestingide.App().start(ideStage);
                        break;
                    case "ETL_TESTING":
                        System.out.println("Launching ETL Testing Perspective...");
                        new com.unifiedteststudio.etltestingide.App().start(ideStage);
                        break;
                    case "DATA_MIGRATION_TESTING":
                        System.out.println("Launching Data Migration Testing Perspective...");
                        // Placeholder for Data Migration Testing IDE
                        break;
                    case "PERFORMANCE_TESTING":
                        System.out.println("Launching Performance Testing Perspective...");
                        // Placeholder for Performance Testing IDE
                        break;
                    case "API_INTEGRATIONS":
                        System.out.println("Opening API Integrations...");
                        // Placeholder for API Integrations dialog
                        break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}