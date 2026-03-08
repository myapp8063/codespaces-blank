package com.seleniumide.ui.panels;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Report Viewer Panel - Bottom panel for test reports and logs
 */
public class ReportViewerPanel extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(ReportViewerPanel.class);

    private TabPane reportTabs;
    private TabPane logsTabPane;
    private TextArea reportsArea;
    private Button exportBtn;

    public ReportViewerPanel() {
        super(5);
        setPrefHeight(200);
        setPadding(new Insets(5));
        setStyle("-fx-border-color: #d0d0d0; -fx-border-width: 1 0 0 0;");
        initializeComponents();
        logger.debug("ReportViewerPanel initialized");
    }

    private void initializeComponents() {
        // Toolbar
        HBox toolbar = createToolbar();
        getChildren().add(toolbar);
    
        // Main TabPane
        reportTabs = new TabPane();
        reportTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(reportTabs, javafx.scene.layout.Priority.ALWAYS);
    
        // Reports Tab
        Tab reportsTab = new Tab("Reports", createReportsView());
    
        // Logs Tab (which will contain its own TabPane for individual run logs)
        logsTabPane = new TabPane();
        logsTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
        Tab logsContainerTab = new Tab("Console Logs", logsTabPane);
    
        // Debug Tab
        Tab debugTab = new Tab("Debug Info", createDebugView());
    
        reportTabs.getTabs().addAll(reportsTab, logsContainerTab, debugTab);
        reportTabs.getSelectionModel().select(logsContainerTab);
        
        // Create a default initial log tab
        createNewLogTab("Main");
        
        getChildren().add(reportTabs);
    }

    private HBox createToolbar() {
        HBox toolbar = new HBox(10);
        toolbar.setPadding(new Insets(5));
        toolbar.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #d0d0d0; -fx-border-width: 0 0 1 0;");

        exportBtn = new Button("Export Report");
        exportBtn.setStyle("-fx-font-size: 10px;");
        exportBtn.setDisable(true);

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle("-fx-font-size: 10px;");
        clearBtn.setOnAction(e -> onClearReports());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-font-size: 10px;");
        refreshBtn.setOnAction(e -> onRefresh());

        Separator sep = new Separator();
        sep.setStyle("-fx-orientation: vertical;");

        CheckBox autoScrollCheckBox = new CheckBox("Auto Scroll");
        autoScrollCheckBox.setSelected(true);

        CheckBox showDetailsCheckBox = new CheckBox("Show Details");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        toolbar.getChildren().addAll(exportBtn, clearBtn, refreshBtn, sep, 
                                     autoScrollCheckBox, showDetailsCheckBox);
        return toolbar;
    }

    private VBox createReportsView() {
        VBox reportsView = new VBox(5);
        reportsView.setPadding(new Insets(5));

        Label reportLabel = new Label("Test Execution Reports");
        reportLabel.setStyle("-fx-font-weight: bold;");

        reportsArea = new TextArea();
        reportsArea.setEditable(false);
        reportsArea.setWrapText(true);
        exportBtn.disableProperty().bind(reportsArea.textProperty().isEmpty());
        reportsArea.setText("=============================================================\n" +
                "              TEST EXECUTION REPORT\n" +
                "=============================================================\n\n" +
                "Test Suite: Login Tests\n" +
                "Execution Date: 2026-02-20 16:45:23\n" +
                "Duration: 15.2 seconds\n" +
                "Browser: Chrome 120.0\n\n" +
                "SUMMARY:\n" +
                "  Total Tests: 4\n" +
                "  ✓ Passed: 3\n" +
                "  ✗ Failed: 1\n" +
                "  ⊘ Skipped: 0\n\n" +
                "EXECUTION DETAILS:\n" +
                "  [PASS] LoginTest_001 - 2.3s\n" +
                "  [PASS] DashboardTest_002 - 1.8s\n" +
                "  [FAIL] SettingsTest_003 - 3.5s\n" +
                "         Error: AssertionError - Element not found\n" +
                "  [PASS] ProfileTest_004 - 2.1s\n\n" +
                "=============================================================\n");
        VBox.setVgrow(reportsArea, javafx.scene.layout.Priority.ALWAYS);
        reportsView.getChildren().addAll(reportLabel, reportsArea);
        return reportsView;
    }

    public Consumer<String> createNewLogTab(String name) {
        ConsolePanel newConsole = new ConsolePanel();
        String tabName = name + " - " + new SimpleDateFormat("HH:mm:ss").format(new Date());
        Tab newLogTab = new Tab(tabName, newConsole);
        newLogTab.setClosable(true);
        
        logsTabPane.getTabs().add(newLogTab);
        logsTabPane.getSelectionModel().select(newLogTab);
        
        return newConsole::appendLog;
    }

    private VBox createDebugView() {
        VBox debugView = new VBox(5);
        debugView.setPadding(new Insets(5));

        Label debugLabel = new Label("Debug Information");
        debugLabel.setStyle("-fx-font-weight: bold;");

        TextArea debugArea = new TextArea();
        debugArea.setEditable(false);
        debugArea.setWrapText(true);
        debugArea.setText("APPLICATION INFO\n" +
            "─────────────────────────────────────────\n" +
            "Application Name: SeleniumIDE Pro\n" +
            "Version: 1.0.0\n" +
            "Build Date: 2026-02-20\n" +
            "Java Version: 17.0.6\n" +
            "\nSYSTEM INFO\n" +
            "─────────────────────────────────────────\n" +
            "OS: " + System.getProperty("os.name") + "\n" +
            "OS Version: " + System.getProperty("os.version") + "\n" +
            "User: " + System.getProperty("user.name") + "\n" +
            "User Home: " + System.getProperty("user.home") + "\n" +
            "Total Memory: " + (Runtime.getRuntime().totalMemory() / 1024 / 1024) + "MB\n" +
            "Free Memory: " + (Runtime.getRuntime().freeMemory() / 1024 / 1024) + "MB\n" +
            "\nDATABASE INFO\n" +
            "─────────────────────────────────────────\n" +
            "Type: SQLite\n" +
            "Status: Connected\n" +
            "Database Path: ~/.seleniumide/data/seleniumide.db\n" +
            "Tables: 11\n");

        VBox.setVgrow(debugArea, javafx.scene.layout.Priority.ALWAYS);
        debugView.getChildren().addAll(debugLabel, debugArea);
        return debugView;
    }

    private void onClearReports() {
        logger.info("Clear Reports clicked");
        Tab selectedLogTab = logsTabPane.getSelectionModel().getSelectedItem();
        if (selectedLogTab != null && selectedLogTab.getContent() instanceof ConsolePanel) {
            ((ConsolePanel) selectedLogTab.getContent()).clear();
        }
    }

    private void onRefresh() {
        logger.info("Refresh clicked");
    }

    public TextArea getReportArea() {
        Tab selectedLogTab = logsTabPane.getSelectionModel().getSelectedItem();
        if (selectedLogTab != null && selectedLogTab.getContent() instanceof ConsolePanel) {
            return ((ConsolePanel) selectedLogTab.getContent()).getTextArea();
        }
        return null;
    }

    public void appendLog(String log) {
        // Append to the currently selected log tab, or the first one if none is selected
        Tab selected = logsTabPane.getSelectionModel().getSelectedItem();
        if (selected == null && !logsTabPane.getTabs().isEmpty()) {
            selected = logsTabPane.getTabs().get(0);
        }
        
        if (selected != null && selected.getContent() instanceof ConsolePanel) {
            ((ConsolePanel) selected.getContent()).appendLog(log);
        } else {
            // Fallback: if no tabs exist, create one
            Consumer<String> logger = createNewLogTab("Default");
            logger.accept(log);
        }
    }
    
    public void clearLogs() {
        onClearReports();
    }
}
