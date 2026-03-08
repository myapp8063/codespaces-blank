package com.seleniumide.ui.panels;

import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.runner.StepStatus;
import com.seleniumide.runner.TestCaseResult;
import com.seleniumide.runner.TestExecutionReport;
import com.seleniumide.runner.TestExecutor;
import com.seleniumide.runner.TestRunner;
import com.seleniumide.runner.TestStepResult;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.util.StringConverter;
import javafx.scene.control.Separator;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;


/**
 * Test Execution Panel - Right side execution and results
 * Shows test execution progress, status, and results
 */
public class TestExecutionPanel extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(TestExecutionPanel.class);

    private ProgressBar executionProgress;
    private Label statusLabel;
    private Label testsLabel;
    private Label passedLabel;
    private Label failedLabel;
    private Label timeLabel;
    private TableView<ExecutionResultRow> resultsTable;
    private ListView<CheckableItem> testListView;
    private final KeywordRegistry keywordRegistry;
    private TestExecutionReport lastReport;
    private Button exportButton;

    // UI controls referenced by other methods
    private ComboBox<String> browserCombo;
    private CheckBox headlessCheckBox;

    // Optional log consumer (usually wired to ReportViewerPanel.appendLog)
    private Consumer<String> logConsumer;

    public TestExecutionPanel(KeywordRegistry keywordRegistry) {
        super(5);
        this.keywordRegistry = keywordRegistry;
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

        // Test list (reorderable) and results table
        testListView = createTestListView();
        resultsTable = createResultsTable();

        SplitPane sp = new SplitPane();
        sp.setOrientation(javafx.geometry.Orientation.VERTICAL);
        sp.getItems().addAll(testListView, resultsTable);
        sp.setDividerPosition(0, 0.4);
        VBox.setVgrow(sp, javafx.scene.layout.Priority.ALWAYS);
        getChildren().add(sp);
    }

    private HBox createControlBar() {
        HBox controlBar = new HBox(10);
        controlBar.setPadding(new Insets(5));
        controlBar.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #d0d0d0; -fx-border-width: 0 0 1 0;");

        Button runBtn = new Button("▶ Run Tests");
        runBtn.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px; -fx-font-weight: bold; -fx-background-color: #0078d4; -fx-text-fill: white;");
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
        browserCombo = new ComboBox<>();
        browserCombo.setPrefWidth(100);
        browserCombo.getItems().addAll("Chrome", "Firefox", "Edge", "Safari");
        browserCombo.setValue("Chrome");

        Label modeLabel = new Label("Mode:");
        headlessCheckBox = new CheckBox("Headless");
        headlessCheckBox.setSelected(false); // default to headed mode

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        
        exportButton = new Button("Export");
        exportButton.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");
        exportButton.setDisable(true);
        exportButton.setOnAction(e -> onExportReport());

        controlBar.getChildren().addAll(runBtn, stopBtn, pauseBtn, sep1,
                                       browserLabel, browserCombo, modeLabel, headlessCheckBox, spacer, exportButton);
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

        testsLabel = new Label("Tests: 0/0");
        testsLabel.setStyle("-fx-font-size: 11px;");

        passedLabel = new Label("✓ Passed: 0");
        passedLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #107c10;");

        failedLabel = new Label("✗ Failed: 0");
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

        table.getColumns().addAll(Arrays.asList(testCol, statusCol, timeCol, browserCol, messageCol));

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

    private ListView<CheckableItem> createTestListView() {
        ListView<CheckableItem> lv = new ListView<>();
        lv.setPrefHeight(150);

        lv.setCellFactory(param -> {
            CheckBoxListCell<CheckableItem> cell = new CheckBoxListCell<>(item -> item.onProperty(), new StringConverter<CheckableItem>() {
                @Override
                public String toString(CheckableItem item) {
                    return item.getText();
                }

                @Override
                public CheckableItem fromString(String string) {
                    return null;
                }
            });

            cell.setOnDragDetected(event -> {
                if (cell.isEmpty()) {
                    return;
                }
                Dragboard db = cell.startDragAndDrop(TransferMode.MOVE);
                ClipboardContent cc = new ClipboardContent();
                cc.putString(cell.getItem().getText());
                db.setContent(cc);
                event.consume();
            });

            cell.setOnDragOver(event -> {
                if (event.getGestureSource() != cell && event.getDragboard().hasString()) {
                    event.acceptTransferModes(TransferMode.MOVE);
                }
                event.consume();
            });

            cell.setOnDragDropped(event -> {
                Dragboard db = event.getDragboard();
                boolean success = false;
                if (db.hasString()) {
                    String draggedText = db.getString();
                    CheckableItem draggedItem = lv.getItems().stream().filter(item -> item.getText().equals(draggedText)).findFirst().orElse(null);
                    if (draggedItem != null) {
                        int draggedIdx = lv.getItems().indexOf(draggedItem);
                        int thisIdx = cell.getIndex();

                        lv.getItems().remove(draggedIdx);
                        if (thisIdx > draggedIdx) {
                            thisIdx--;
                        }
                        lv.getItems().add(thisIdx, draggedItem);
                        success = true;
                    }
                }
                event.setDropCompleted(success);
                event.consume();
            });

            return cell;
        });
        return lv;
    }

    private void onRunTests() {
        logger.info("Run Tests clicked");
        List<String> selectedTests = testListView.getItems().stream()
                .filter(CheckableItem::isOn)
                .map(CheckableItem::getText)
                .collect(Collectors.toList());

        if (selectedTests.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Tests Selected");
            alert.setHeaderText(null);
            alert.setContentText("Please select at least one test case to run.");
            alert.showAndWait();
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Test Run");
        confirmation.setHeaderText("Are you sure you want to run the selected tests?");
        confirmation.setContentText(String.join("\n", selectedTests));

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                runTestsSequentially(selectedTests);
            }
        });
    }

    public void runSingleTest(String testName) {
        java.util.List<String> single = new java.util.ArrayList<>();
        single.add(testName);
        runTestsSequentially(single);
    }

    public void setTestFiles(List<File> testFiles) {
        testListView.getItems().clear();
        for (File testFile : testFiles) {
            CheckableItem item = new CheckableItem(testFile.getAbsolutePath());
            testListView.getItems().add(item);
        }
    }

    public void addTestToList(String testFilePath) {
        if (testFilePath != null && testListView.getItems().stream().noneMatch(item -> item.getText().equals(testFilePath))) {
            testListView.getItems().add(new CheckableItem(testFilePath));
        }
    }

    public void runTestsSequentially(List<String> testFilePaths) {
        if (testFilePaths == null || testFilePaths.isEmpty()) return;
        exportButton.setDisable(true);
        lastReport = null;
        statusLabel.setText("Status: Preparing...");
        resultsTable.getItems().clear();

        if (logConsumer != null) {
            logConsumer.accept("[INFO ] TestExecution: Starting test execution for " + testFilePaths.size() + " test(s).");
        }

        javafx.concurrent.Task<TestExecutionReport> task = new javafx.concurrent.Task<>() {
            @Override
            protected TestExecutionReport call() throws Exception {
                List<TestCase> testCasesToRun = new ArrayList<>();
                for (String path : testFilePaths) {
                    try {
                        testCasesToRun.add(TestModelManager.loadFromFile(new File(path)));
                    } catch (Exception e) {
                        logger.error("Failed to load test case file: {}", path, e);
                    }
                }

                if (testCasesToRun.isEmpty()) {
                    throw new Exception("No valid test cases could be loaded.");
                }

                javafx.application.Platform.runLater(() -> statusLabel.setText("Status: Running..."));
                TestExecutor executor = new TestExecutor(keywordRegistry);
                final TestExecutionReport[] finalReport = {null};
                
                TestRunner runner = new TestRunner(testCasesToRun, executor, report -> {
                    finalReport[0] = report;
                }, logConsumer);

                runner.run();

                return finalReport[0];
            }

            @Override
            protected void succeeded() {
                lastReport = getValue();
                statusLabel.setText("Status: Completed");
                if (logConsumer != null) {
                    logConsumer.accept("[INFO ] TestExecution: Test execution completed.");
                }
                updateUIWithReport(lastReport);
                if (lastReport != null) {
                    exportButton.setDisable(false);
                }
            }

            @Override
            protected void failed() {
                statusLabel.setText("Status: Error");
                String errorMessage = getException() != null ? getException().getMessage() : "Unknown error";
                if (logConsumer != null) {
                    logConsumer.accept("[ERROR] TestExecution: Test execution failed critically: " + errorMessage);
                }
                getException().printStackTrace();
            }
        };

        Thread t = new Thread(task, "TestExecutionManager");
        t.setDaemon(true);
        t.start();
    }

    private void updateUIWithReport(TestExecutionReport report) {
        if (report == null) return;

        executionProgress.setProgress(1.0);
        testsLabel.setText(String.format("Tests: %d/%d", report.getTestsPassed() + report.getTestsFailed(), report.getTotalTests()));
        passedLabel.setText("✓ Passed: " + report.getTestsPassed());
        failedLabel.setText("✗ Failed: " + report.getTestsFailed());
        timeLabel.setText(String.format("Time: %.2fs", report.getTotalDuration() / 1000.0));

        resultsTable.getItems().clear();
        for (TestCaseResult tcResult : report.getTestCaseResults()) {
            String message = tcResult.getStepResults().stream()
                    .filter(sr -> sr.getStatus() == StepStatus.FAIL)
                    .map(TestStepResult::getErrorMessage)
                    .collect(Collectors.joining("\n"));
            if (message.isEmpty()) message = "Execution successful";

            resultsTable.getItems().add(new ExecutionResultRow(
                    tcResult.getTestCaseName(),
                    tcResult.getStatus().toString(),
                    String.format("%.2fs", tcResult.getDuration() / 1000.0),
                    browserCombo.getValue(),
                    message
            ));
        }
    }


    private void onStopTests() {
        logger.info("Stop Tests clicked");
        statusLabel.setText("Status: Stopped");
    }

    private void onPauseTests() {
        logger.info("Pause Tests clicked");
        statusLabel.setText("Status: Paused");
    }

    private void onExportReport() {
        if (lastReport == null) {
            logger.warn("Export report clicked but no report is available.");
            return;
        }
        com.seleniumide.ui.dialogs.ExportReportDialog dialog = new com.seleniumide.ui.dialogs.ExportReportDialog(lastReport);
        dialog.showAndWait();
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

    /**
     * Provide a log consumer to receive runtime log lines (e.g. to append to the console).
     */
    public void setLogConsumer(Consumer<String> consumer) {
        this.logConsumer = consumer;
    }

    public void toggleMinimize(boolean minimized) {
        for (int i = 1; i < getChildren().size(); i++) {
            getChildren().get(i).setVisible(!minimized);
            getChildren().get(i).setManaged(!minimized);
        }
    }
}
