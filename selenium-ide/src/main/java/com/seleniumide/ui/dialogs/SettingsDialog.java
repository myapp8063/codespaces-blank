package com.seleniumide.ui.dialogs;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Settings/Preferences Dialog
 */
public class SettingsDialog extends Dialog<Boolean> {
    private static final Logger logger = LoggerFactory.getLogger(SettingsDialog.class);

    public SettingsDialog(Stage owner) {
        super();
        setTitle("Preferences");
        setHeaderText("SeleniumIDE Settings");
        initializeDialog();
    }

    private void initializeDialog() {
        // Create tab pane for different settings categories
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().addAll(
            createGeneralTab(),
            createBrowserTab(),
            createLoggingTab(),
            createReportTab(),
            createAppearanceTab()
        );

        getDialogPane().setContent(tabPane);

        // Buttons
        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType applyButton = new ButtonType("Apply", ButtonBar.ButtonData.APPLY);

        getDialogPane().getButtonTypes().addAll(okButton, applyButton, cancelButton);

        logger.debug("SettingsDialog initialized");
    }

    private Tab createGeneralTab() {
        Tab tab = new Tab("General");
        tab.setClosable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        Label projectPathLabel = new Label("Default Project Path:");
        TextField projectPathField = new TextField();
        projectPathField.setText(System.getProperty("user.home") + "/SeleniumIDEProjects");
        projectPathField.setPrefWidth(350);

        Label timeoutLabel = new Label("Implicit Wait Timeout (seconds):");
        Spinner<Integer> timeoutSpinner = new Spinner<>(1, 60, 10);
        timeoutSpinner.setPrefWidth(100);

        CheckBox startupWizardCheckBox = new CheckBox("Show startup wizard on launch");
        startupWizardCheckBox.setSelected(true);

        CheckBox autoUpdateCheckBox = new CheckBox("Check for updates automatically");
        autoUpdateCheckBox.setSelected(true);

        grid.add(projectPathLabel, 0, 0);
        grid.add(projectPathField, 1, 0);
        grid.add(timeoutLabel, 0, 1);
        grid.add(timeoutSpinner, 1, 1);
        grid.add(startupWizardCheckBox, 0, 2);
        grid.add(autoUpdateCheckBox, 0, 3);

        tab.setContent(grid);
        return tab;
    }

    private Tab createBrowserTab() {
        Tab tab = new Tab("Browser");
        tab.setClosable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        Label defaultBrowserLabel = new Label("Default Browser:");
        ComboBox<String> browserCombo = new ComboBox<>();
        browserCombo.getItems().addAll("Chrome", "Firefox", "Edge", "Safari");
        browserCombo.setValue("Chrome");
        browserCombo.setPrefWidth(200);

        CheckBox headlessCheckBox = new CheckBox("Run headless by default");
        headlessCheckBox.setSelected(false);

        Label driverPathLabel = new Label("WebDriver Manager:");
        CheckBox useWebdriverManagerCheckBox = new CheckBox("Use WebDriver Manager (auto-download drivers)");
        useWebdriverManagerCheckBox.setSelected(true);

        Label customDriverPathLabel = new Label("Custom Driver Path:");
        TextField customDriverPathField = new TextField();
        customDriverPathField.setPrefWidth(350);
        customDriverPathField.setDisable(true);

        CheckBox screenResolutionCheckBox = new CheckBox("Set custom screen resolution:");
        Label resolutionLabel = new Label("Resolution:");
        TextField resolutionField = new TextField("1920x1080");
        resolutionField.setDisable(true);
        resolutionField.setPrefWidth(120);

        grid.add(defaultBrowserLabel, 0, 0);
        grid.add(browserCombo, 1, 0);
        grid.add(headlessCheckBox, 0, 1);
        grid.add(driverPathLabel, 0, 2);
        grid.add(useWebdriverManagerCheckBox, 0, 3);
        grid.add(customDriverPathLabel, 0, 4);
        grid.add(customDriverPathField, 1, 4);
        grid.add(screenResolutionCheckBox, 0, 5);
        grid.add(resolutionLabel, 1, 5);
        grid.add(resolutionField, 2, 5);

        tab.setContent(grid);
        return tab;
    }

    private Tab createLoggingTab() {
        Tab tab = new Tab("Logging");
        tab.setClosable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        Label logLevelLabel = new Label("Log Level:");
        ComboBox<String> logLevelCombo = new ComboBox<>();
        logLevelCombo.getItems().addAll("DEBUG", "INFO", "WARN", "ERROR");
        logLevelCombo.setValue("INFO");
        logLevelCombo.setPrefWidth(150);

        Label logFileLabel = new Label("Log File Location:");
        TextField logFileField = new TextField(System.getProperty("user.home") + "/.seleniumide/logs");
        logFileField.setPrefWidth(350);

        CheckBox enableFileLoggingCheckBox = new CheckBox("Enable file logging");
        enableFileLoggingCheckBox.setSelected(true);

        Label retentionLabel = new Label("Log Retention (days):");
        Spinner<Integer> retentionSpinner = new Spinner<>(1, 365, 30);
        retentionSpinner.setPrefWidth(100);

        CheckBox enableConsoleOutputCheckBox = new CheckBox("Show console output in IDE");
        enableConsoleOutputCheckBox.setSelected(true);

        grid.add(logLevelLabel, 0, 0);
        grid.add(logLevelCombo, 1, 0);
        grid.add(enableFileLoggingCheckBox, 0, 1);
        grid.add(logFileLabel, 0, 2);
        grid.add(logFileField, 1, 2);
        grid.add(retentionLabel, 0, 3);
        grid.add(retentionSpinner, 1, 3);
        grid.add(enableConsoleOutputCheckBox, 0, 4);

        tab.setContent(grid);
        return tab;
    }

    private Tab createReportTab() {
        Tab tab = new Tab("Reports");
        tab.setClosable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        Label reportFormatLabel = new Label("Default Report Format:");
        ComboBox<String> reportFormatCombo = new ComboBox<>();
        reportFormatCombo.getItems().addAll("PDF", "HTML", "Excel");
        reportFormatCombo.setValue("PDF");
        reportFormatCombo.setPrefWidth(150);

        Label reportPathLabel = new Label("Report Output Path:");
        TextField reportPathField = new TextField(System.getProperty("user.home") + "/.seleniumide/reports");
        reportPathField.setPrefWidth(350);

        CheckBox includeScreenshotsCheckBox = new CheckBox("Include screenshots in reports");
        includeScreenshotsCheckBox.setSelected(true);

        CheckBox includeLogsCheckBox = new CheckBox("Include execution logs in reports");
        includeLogsCheckBox.setSelected(true);

        CheckBox autoOpenReportCheckBox = new CheckBox("Auto-open report after execution");
        autoOpenReportCheckBox.setSelected(true);

        Label compressScreenshotsLabel = new Label("Screenshot compression:");
        Slider compressionSlider = new Slider(0, 100, 80);
        compressionSlider.setShowTickLabels(true);
        compressionSlider.setPrefWidth(250);

        grid.add(reportFormatLabel, 0, 0);
        grid.add(reportFormatCombo, 1, 0);
        grid.add(reportPathLabel, 0, 1);
        grid.add(reportPathField, 1, 1);
        grid.add(includeScreenshotsCheckBox, 0, 2);
        grid.add(includeLogsCheckBox, 0, 3);
        grid.add(autoOpenReportCheckBox, 0, 4);
        grid.add(compressScreenshotsLabel, 0, 5);
        grid.add(compressionSlider, 1, 5);

        tab.setContent(grid);
        return tab;
    }

    private Tab createAppearanceTab() {
        Tab tab = new Tab("Appearance");
        tab.setClosable(false);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        Label themeLabel = new Label("Theme:");
        ComboBox<String> themeCombo = new ComboBox<>();
        themeCombo.getItems().addAll("Light", "Dark", "Auto (System)");
        themeCombo.setValue("Light");
        themeCombo.setPrefWidth(150);

        Label fontSizeLabel = new Label("Font Size:");
        Spinner<Integer> fontSizeSpinner = new Spinner<>(8, 24, 12);
        fontSizeSpinner.setPrefWidth(100);

        Label fontLabel = new Label("Font Family:");
        ComboBox<String> fontCombo = new ComboBox<>();
        fontCombo.getItems().addAll("Segoe UI", "Arial", "Courier New", "Monospace");
        fontCombo.setValue("Segoe UI");
        fontCombo.setPrefWidth(200);

        CheckBox showLineNumbersCheckBox = new CheckBox("Show line numbers in code editor");
        showLineNumbersCheckBox.setSelected(true);

        CheckBox enableSyntaxHighlightCheckBox = new CheckBox("Enable syntax highlighting");
        enableSyntaxHighlightCheckBox.setSelected(true);

        grid.add(themeLabel, 0, 0);
        grid.add(themeCombo, 1, 0);
        grid.add(fontLabel, 0, 1);
        grid.add(fontCombo, 1, 1);
        grid.add(fontSizeLabel, 0, 2);
        grid.add(fontSizeSpinner, 1, 2);
        grid.add(showLineNumbersCheckBox, 0, 3);
        grid.add(enableSyntaxHighlightCheckBox, 0, 4);

        tab.setContent(grid);
        return tab;
    }
}
