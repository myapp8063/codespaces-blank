package com.seleniumide.ui.panels;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Test Execution Panel - Right side execution and results
 * Shows test execution progress, status, and results
 */
public class TestExecutionPanel extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(TestExecutionPanel.class);
    
    private ProgressBar executionProgress;
    private Label statusLabel;
    private Label timeLabel;
    private TableView<ExecutionResultRow> resultsTable;

    public TestExecutionPanel() {
        super(5);
        setPadding(new Insets(5));
        setStyle("-fx-border-color: #d0d0d0;");
        initializeComponents();
        logger.debug("TestExecutionPanel initialized");
    }

    private void initializeComponents() {
        // Control bar
        HBox controlBar = createControlBar();
        getChildren().add(controlBar);

        // Status section
        VBox statusSection = createStatusSection();
        getChildren().add(statusSection);

        // Results table
        resultsTable = createResultsTable();
        VBox.setVgrow(resultsTable, javafx.scene.layout.Priority.ALWAYS);
        getChildren().add(resultsTable);
    }

    private HBox createControlBar() {
        HBox controlBar = new HBox(10);
        controlBar.setPadding(new Insets(5));
        controlBar.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #d0d0d0; -fx-border-width: 0 0 1 0;");

        Button runBtn = new Button("▶ Run Tests");
        runBtn.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px; -fx-font-weight: bold;");
        runBtn.setStyle("-fx-padding: 5px 10px; -fx-background-color: #0078d4; -fx-text-fill: white;");
        runBtn.setOnAction(e -> onRunTests());

        Button stopBtn = new Button("⏹ Stop");
        stopBtn.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");
        stopBtn.setOnAction(e -> onStopTests());

        Button pauseBtn = new Button("⏸ Pause");
        pauseBtn.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");
        pauseBtn.setOnAction(e -> onPauseTests());

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-orientation: vertical;");

        Label browserLabel = new Label("Browser:");
        ComboBox<String> browserCombo = new ComboBox<>();
        browserCombo.setPrefWidth(100);
        browserCombo.getItems().addAll("Chrome", "Firefox", "Edge", "Safari");
        browserCombo.setValue("Chrome");

        Label modeLabel = new Label("Mode:");
        CheckBox headlessCheckBox = new CheckBox("Headless");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        controlBar.getChildren().addAll(runBtn, stopBtn, pauseBtn, sep1, 
                                       browserLabel, browserCombo, modeLabel, headlessCheckBox);
        return controlBar;
    }

    private VBox createStatusSection() {
        VBox statusSection = new VBox(5);
        statusSection.setPadding(new Insets(8));
        statusSection.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #d0d0d0; -fx-border-width: 0 0 1 0;");

        // Progress bar
        executionProgress = new ProgressBar(0.0);
        executionProgress.setPrefHeight(25);
        executionProgress.setStyle("-fx-font-size: 12px;");
        statusSection.getChildren().add(executionProgress);

        // Status information
        HBox infoBox = new HBox(20);
        infoBox.setPadding(new Insets(5));

        statusLabel = new Label("Status: Ready");
        statusLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");

        Label testsLabel = new Label("Tests: 0/0");
        testsLabel.setStyle("-fx-font-size: 11px;");

        Label passedLabel = new Label("✓ Passed: 0");
        passedLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #107c10;");

        Label failedLabel = new Label("✗ Failed: 0");
        failedLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #da3b01;");

        timeLabel = new Label("Time: 0s");
        timeLabel.setStyle("-fx-font-size: 11px;");

        infoBox.getChildren().addAll(statusLabel, testsLabel, passedLabel, failedLabel, timeLabel);
        statusSection.getChildren().add(infoBox);

        return statusSection;
    }

    private TableView<ExecutionResultRow> createResultsTable() {
        TableView<ExecutionResultRow> table = new TableView<>();

        TableColumn<ExecutionResultRow, String> testCol = new TableColumn<>("Test Case");
        testCol.setPrefWidth(150);
        testCol.setCellValueFactory(e -> new javafx.beans.property.SimpleStringProperty(e.getValue().getTestName()));

        TableColumn<ExecutionResultRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setPrefWidth(80);
        statusCol.setCellValueFactory(e -> new javafx.beans.property.SimpleStringProperty(e.getValue().getStatus()));

        TableColumn<ExecutionResultRow, String> timeCol = new TableColumn<>("Duration");
        timeCol.setPrefWidth(80);
        timeCol.setCellValueFactory(e -> new javafx.beans.property.SimpleStringProperty(e.getValue().getDuration()));

        TableColumn<ExecutionResultRow, String> browserCol = new TableColumn<>("Browser");
        browserCol.setPrefWidth(80);
        browserCol.setCellValueFactory(e -> new javafx.beans.property.SimpleStringProperty(e.getValue().getBrowser()));

        TableColumn<ExecutionResultRow, String> messageCol = new TableColumn<>("Message");
        messageCol.setPrefWidth(200);
        messageCol.setCellValueFactory(e -> new javafx.beans.property.SimpleStringProperty(e.getValue().getMessage()));

        table.getColumns().addAll(testCol, statusCol, timeCol, browserCol, messageCol);

        // Add sample data
        table.getItems().addAll(
            new ExecutionResultRow("LoginTest_001", "PASS", "2.3s", "Chrome", "Execution successful"),
            new ExecutionResultRow("DashboardTest_002", "PASS", "1.8s", "Chrome", "Execution successful"),
            new ExecutionResultRow("SettingsTest_003", "FAIL", "3.5s", "Chrome", "Assertion failed: Element not found"),
            new ExecutionResultRow("ProfileTest_004", "SKIP", "0.0s", "Chrome", "Skipped by user")
        );

        // Right-click context menu
        ContextMenu contextMenu = new ContextMenu();
        MenuItem viewDetails = new MenuItem("View Details");
        viewDetails.setOnAction(e -> logger.info("View details clicked"));
        MenuItem viewScreenshot = new MenuItem("View Screenshot");
        viewScreenshot.setOnAction(e -> logger.info("View screenshot clicked"));
        MenuItem viewLog = new MenuItem("View Log");
        viewLog.setOnAction(e -> logger.info("View log clicked"));
        contextMenu.getItems().addAll(viewDetails, viewScreenshot, viewLog);
        table.setContextMenu(contextMenu);

        return table;
    }

    private void onRunTests() {
        logger.info("Run Tests clicked");
        statusLabel.setText("Status: Running...");
        executionProgress.setProgress(0.3);
    }

    private void onStopTests() {
        logger.info("Stop Tests clicked");
        statusLabel.setText("Status: Stopped");
    }

    private void onPauseTests() {
        logger.info("Pause Tests clicked");
        statusLabel.setText("Status: Paused");
    }

    /**
     * Simple data class for execution results
     */
    public static class ExecutionResultRow {
        private final String testName;
        private final String status;
        private final String duration;
        private final String browser;
        private final String message;

        public ExecutionResultRow(String testName, String status, String duration, String browser, String message) {
            this.testName = testName;
            this.status = status;
            this.duration = duration;
            this.browser = browser;
            this.message = message;
        }

        public String getTestName() { return testName; }
        public String getStatus() { return status; }
        public String getDuration() { return duration; }
        public String getBrowser() { return browser; }
        public String getMessage() { return message; }
    }
}
