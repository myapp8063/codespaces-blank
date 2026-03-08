package com.seleniumide.ui.panels;

import com.seleniumide.model.testcase.TestStep;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility builder for creating specialized UI components for different step types.
 * This ensures consistent, focused UIs for Launch, Navigate, and other step types.
 */
public class StepPropertiesBuilder {

    private static final Logger logger = LoggerFactory.getLogger(StepPropertiesBuilder.class);
    private final TestStep testStep;
    private final java.io.File projectDir;

    public StepPropertiesBuilder(TestStep testStep, java.io.File projectDir) {
        this.testStep = testStep;
        this.projectDir = projectDir;
    }

    /**
     * Build specialized UI for Launch Browser step.
     * Shows: Browser type, Headed/Headless mode, Window mode (Normal/Incognito), Wait Strategy, Screenshot option
     */
    public Node buildLaunchStepUI() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));

        // Browser Type
        Label browserLabel = new Label("Browser:");
        ComboBox<String> browserCombo = new ComboBox<>();
        browserCombo.getItems().addAll("Chrome", "Firefox", "Edge", "Safari");
        String currentBrowser = testStep.getOrCreateParameter("browser").getParameterValue().getValue();
        if (currentBrowser != null && !currentBrowser.isEmpty()) {
            browserCombo.setValue(currentBrowser);
        } else {
            browserCombo.setValue("Chrome");
        }
        browserCombo.setOnAction(e -> 
            testStep.getOrCreateParameter("browser").getParameterValue().setValue(browserCombo.getValue())
        );
        grid.add(browserLabel, 0, 0);
        grid.add(browserCombo, 1, 0);

        // Headed/Headless Mode
        Label modeLabel = new Label("Mode:");
        ComboBox<String> modeCombo = new ComboBox<>();
        modeCombo.getItems().addAll("Headed", "Headless");
        String currentMode = testStep.getOrCreateParameter("mode").getParameterValue().getValue();
        if (currentMode != null && !currentMode.isEmpty()) {
            modeCombo.setValue(currentMode);
        } else {
            modeCombo.setValue("Headed");
        }
        modeCombo.setOnAction(e -> 
            testStep.getOrCreateParameter("mode").getParameterValue().setValue(modeCombo.getValue())
        );
        grid.add(modeLabel, 0, 1);
        grid.add(modeCombo, 1, 1);

        // Window Mode (Normal/Incognito)
        Label windowModeLabel = new Label("Window Mode:");
        ComboBox<String> windowModeCombo = new ComboBox<>();
        windowModeCombo.getItems().addAll("Normal", "Incognito", "InPrivate");
        String currentWindowMode = testStep.getOrCreateParameter("windowMode").getParameterValue().getValue();
        if (currentWindowMode != null && !currentWindowMode.isEmpty()) {
            windowModeCombo.setValue(currentWindowMode);
        } else {
            windowModeCombo.setValue("Normal");
        }
        windowModeCombo.setOnAction(e -> 
            testStep.getOrCreateParameter("windowMode").getParameterValue().setValue(windowModeCombo.getValue())
        );
        grid.add(windowModeLabel, 0, 2);
        grid.add(windowModeCombo, 1, 2);

        // Wait Strategy
        Label waitStrategyLabel = new Label("Wait Strategy:");
        ComboBox<String> waitStrategyCombo = new ComboBox<>();
        waitStrategyCombo.getItems().addAll("Default", "None", "PageLoad", "NetworkIdle");
        String currentWaitStrategy = testStep.getOrCreateParameter("waitStrategy").getParameterValue().getValue();
        if (currentWaitStrategy != null && !currentWaitStrategy.isEmpty()) {
            waitStrategyCombo.setValue(currentWaitStrategy);
        } else {
            waitStrategyCombo.setValue("Default");
        }
        waitStrategyCombo.setOnAction(e -> 
            testStep.getOrCreateParameter("waitStrategy").getParameterValue().setValue(waitStrategyCombo.getValue())
        );
        grid.add(waitStrategyLabel, 0, 3);
        grid.add(waitStrategyCombo, 1, 3);

        // Screenshot Option
        Label screenshotLabel = new Label("Screenshot:");
        ComboBox<String> screenshotCombo = new ComboBox<>();
        screenshotCombo.getItems().addAll("No", "Full Page", "Visible Area");
        String currentScreenshot = testStep.getOrCreateParameter("screenshot").getParameterValue().getValue();
        if (currentScreenshot != null && !currentScreenshot.isEmpty()) {
            screenshotCombo.setValue(currentScreenshot);
        } else {
            screenshotCombo.setValue("No");
        }
        screenshotCombo.setOnAction(e -> 
            testStep.getOrCreateParameter("screenshot").getParameterValue().setValue(screenshotCombo.getValue())
        );
        grid.add(screenshotLabel, 0, 4);
        grid.add(screenshotCombo, 1, 4);

        return new TitledPane("Launch Browser Settings", grid);
    }

    /**
     * Build specialized UI for Navigate to URL step.
     * Shows: URL (editable input), Wait Strategy, Screenshot option
     */
    public Node buildNavigateStepUI() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));

        // URL Field
        Label urlLabel = new Label("URL:");
        TextField urlField = new TextField();
        String currentUrl = testStep.getOrCreateParameter("url").getParameterValue().getValue();
        if (currentUrl != null && !currentUrl.isEmpty()) {
            urlField.setText(currentUrl);
        }
        urlField.setStyle("-fx-font-size: 11px;");
        urlField.textProperty().addListener((obs, oldVal, newVal) -> 
            testStep.getOrCreateParameter("url").getParameterValue().setValue(newVal)
        );
        grid.add(urlLabel, 0, 0);
        grid.add(urlField, 1, 0);
        GridPane.setHgrow(urlField, javafx.scene.layout.Priority.ALWAYS);

        // Wait Strategy
        Label waitStrategyLabel = new Label("Wait Strategy:");
        ComboBox<String> waitStrategyCombo = new ComboBox<>();
        waitStrategyCombo.getItems().addAll("Default", "None", "PageLoad", "NetworkIdle");
        String currentWaitStrategy = testStep.getOrCreateParameter("waitStrategy").getParameterValue().getValue();
        if (currentWaitStrategy != null && !currentWaitStrategy.isEmpty()) {
            waitStrategyCombo.setValue(currentWaitStrategy);
        } else {
            waitStrategyCombo.setValue("Default");
        }
        waitStrategyCombo.setOnAction(e -> 
            testStep.getOrCreateParameter("waitStrategy").getParameterValue().setValue(waitStrategyCombo.getValue())
        );
        grid.add(waitStrategyLabel, 0, 1);
        grid.add(waitStrategyCombo, 1, 1);

        // Screenshot Option
        Label screenshotLabel = new Label("Screenshot:");
        ComboBox<String> screenshotCombo = new ComboBox<>();
        screenshotCombo.getItems().addAll("No", "Full Page", "Visible Area");
        String currentScreenshot = testStep.getOrCreateParameter("screenshot").getParameterValue().getValue();
        if (currentScreenshot != null && !currentScreenshot.isEmpty()) {
            screenshotCombo.setValue(currentScreenshot);
        } else {
            screenshotCombo.setValue("No");
        }
        screenshotCombo.setOnAction(e -> 
            testStep.getOrCreateParameter("screenshot").getParameterValue().setValue(screenshotCombo.getValue())
        );
        grid.add(screenshotLabel, 0, 2);
        grid.add(screenshotCombo, 1, 2);

        return new TitledPane("Navigate to URL Settings", grid);
    }

    /**
     * Build specialized UI for OnPage (Connect) step.
     * Shows: Connection Name, Page Object file selector
     */
    public Node buildOnPageStepUI() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));

        // Connection Name
        Label connectionLabel = new Label("Connection Name:");
        TextField connectionField = new TextField();
        String currentConnection = testStep.getOrCreateParameter("Connection Name").getParameterValue().getValue();
        if (currentConnection != null && !currentConnection.isEmpty()) {
            connectionField.setText(currentConnection);
        }
        connectionField.textProperty().addListener((obs, oldVal, newVal) ->
            testStep.getOrCreateParameter("Connection Name").getParameterValue().setValue(newVal)
        );
        grid.add(connectionLabel, 0, 0);
        grid.add(connectionField, 1, 0);
        GridPane.setHgrow(connectionField, javafx.scene.layout.Priority.ALWAYS);

        // Page Object
        Label pageObjectLabel = new Label("Page Object:");
        ComboBox<String> pageObjectCombo = new ComboBox<>();
        List<File> pageObjectFiles = findPageObjectFiles(projectDir);
        
        pageObjectCombo.getItems().add(""); // Add an empty option
        pageObjectFiles.stream()
                       .map(File::getName)
                       .forEach(pageObjectCombo.getItems()::add);

        String currentPageObject = testStep.getOrCreateParameter("Page Object").getParameterValue().getValue();
        if (currentPageObject != null && !currentPageObject.isEmpty()) {
            pageObjectCombo.setValue(currentPageObject);
        }

        pageObjectCombo.setOnAction(e -> {
            String selected = pageObjectCombo.getValue();
            testStep.getOrCreateParameter("Page Object").getParameterValue().setValue(selected);
        });

        grid.add(pageObjectLabel, 0, 1);
        grid.add(pageObjectCombo, 1, 1);
        GridPane.setHgrow(pageObjectCombo, javafx.scene.layout.Priority.ALWAYS);

        return new TitledPane("On Page Settings", grid);
    }

    private List<File> findPageObjectFiles(File startDir) {
        if (startDir == null || !startDir.isDirectory()) {
            return Collections.emptyList();
        }

        Path pagesPath = startDir.toPath().resolve("src").resolve("main").resolve("java");
        
        try (Stream<Path> stream = Files.walk(pagesPath)) {
            return stream.filter(path -> path.toString().endsWith(".utpom"))
                         .map(Path::toFile)
                         .collect(Collectors.toList());
        } catch (IOException e) {
            logger.error("Error finding page object files", e);
            return Collections.emptyList();
        }
    }
}
