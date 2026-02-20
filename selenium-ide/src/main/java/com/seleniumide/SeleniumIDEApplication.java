package com.seleniumide;

import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.application.Platform;
import javax.imageio.ImageIO;
import java.io.File;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seleniumide.ui.panels.ProjectExplorerPanel;
import com.seleniumide.ui.panels.TestCaseEditorPanel;
import com.seleniumide.ui.panels.TestExecutionPanel;
import com.seleniumide.ui.panels.ReportViewerPanel;
import com.seleniumide.ui.dialogs.SettingsDialog;
import com.seleniumide.ui.utils.UIManager;
import com.seleniumide.core.database.DatabaseManager;
import com.seleniumide.core.preferences.PreferencesManager;
import java.io.InputStream;
import java.util.Properties;

/**
 * Main SeleniumIDE Application Entry Point
 * Professional IDE layout with multiple panels for test automation
 */
public class SeleniumIDEApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(SeleniumIDEApplication.class);

    private Stage primaryStage;
    private BorderPane rootPane;
    private Scene mainScene;
    private ProjectExplorerPanel projectExplorer;
    private TestCaseEditorPanel testCaseEditor;
    private TestExecutionPanel testExecutor;
    private ReportViewerPanel reportViewer;

    @Override
    public void start(Stage stage) {
        try {
            this.primaryStage = stage;
            logger.info("Starting SeleniumIDE Application");

            // Load application properties
            Properties props = loadApplicationProperties();

            // Initialize database
            String dbPath = props.getProperty("db.path", System.getProperty("user.home") + "/.seleniumide/data/seleniumide.db");
            DatabaseManager db = DatabaseManager.getInstance(dbPath);
            PreferencesManager prefs = PreferencesManager.getInstance(db);

            // Initialize main layout
            initializeMainLayout();

            // Apply saved theme (falls back to properties/ui.theme)
            String savedTheme = prefs.getPreference("ui.theme", props.getProperty("ui.theme", "light"));

            // Create and set scene
            mainScene = new Scene(rootPane, 1600, 1000);
            UIManager.applyTheme(mainScene, savedTheme);

            // Set stage properties
            stage.setTitle("SeleniumIDE Pro v1.0.0 - Test Automation IDE");
            stage.setScene(mainScene);
            stage.setMinWidth(1200);
            stage.setMinHeight(700);
            stage.setOnCloseRequest(event -> onApplicationClose());

            // Show stage
            stage.show();
            // If a screenshot path is provided via system property, capture UI and exit
            String screenshotPath = System.getProperty("seleniumide.screenshot");
            if (screenshotPath != null && !screenshotPath.isBlank()) {
                new Thread(() -> {
                    try {
                        Thread.sleep(800); // allow UI to render
                        Platform.runLater(() -> {
                            try {
                                WritableImage wi = rootPane.snapshot(new SnapshotParameters(), null);
                                File out = new File(screenshotPath);
                                out.getParentFile().mkdirs();
                                ImageIO.write(SwingFXUtils.fromFXImage(wi, null), "png", out);
                                logger.info("Saved UI screenshot to {}", screenshotPath);
                            } catch (Exception ex) {
                                logger.warn("Failed to save screenshot", ex);
                            } finally {
                                Platform.exit();
                            }
                        });
                    } catch (InterruptedException e) {
                        logger.warn("Screenshot thread interrupted", e);
                        Platform.exit();
                    }
                }).start();
            }
            logger.info("SeleniumIDE Application started successfully");
        } catch (Exception e) {
            logger.error("Error starting application", e);
            showErrorAlert("Startup Error", "Failed to start SeleniumIDE", e.getMessage());
        }
    }

    /**
     * Initialize the main application layout with professional IDE design
     */
    private void initializeMainLayout() {
        rootPane = new BorderPane();

        // Top - Menu Bar and Toolbar
        VBox topContainer = new VBox(0);
        topContainer.getChildren().addAll(createMenuBar(), createToolBar());
        rootPane.setTop(topContainer);

        // Center - Project Explorer (left) | Test Editor (center) | Test Executor (right) | Reports (bottom)
        rootPane.setCenter(createCenterPane());

        // Bottom - Status Bar
        rootPane.setBottom(createStatusBar());
    }

    /**
     * Create menu bar with all application menus
     */
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        // File Menu
        Menu fileMenu = new Menu("File");
        MenuItem newProject = new MenuItem("New Project");
        newProject.setOnAction(e -> onNewProject());
        MenuItem openProject = new MenuItem("Open Project");
        openProject.setOnAction(e -> onOpenProject());
        MenuItem saveProject = new MenuItem("Save Project");
        saveProject.setOnAction(e -> onSaveProject());
        fileMenu.getItems().addAll(newProject, openProject, saveProject, 
                                   new SeparatorMenuItem(), 
                                   new MenuItem("Export Project"),
                                   new MenuItem("Import Project"),
                                   new SeparatorMenuItem(),
                                   createRecentProjectsMenu(),
                                   new SeparatorMenuItem(),
                                   new MenuItem("Exit") {{ setOnAction(e -> primaryStage.close()); }});

        // Edit Menu
        Menu editMenu = new Menu("Edit");
        editMenu.getItems().addAll(
            new MenuItem("Undo") {{ setOnAction(e -> logger.info("Undo clicked")); }},
            new MenuItem("Redo") {{ setOnAction(e -> logger.info("Redo clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Cut") {{ setOnAction(e -> logger.info("Cut clicked")); }},
            new MenuItem("Copy") {{ setOnAction(e -> logger.info("Copy clicked")); }},
            new MenuItem("Paste") {{ setOnAction(e -> logger.info("Paste clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Find") {{ setOnAction(e -> logger.info("Find clicked")); }},
            new MenuItem("Replace") {{ setOnAction(e -> logger.info("Replace clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Preferences") {{ setOnAction(e -> onOpenPreferences()); }}
        );

        // View Menu
        Menu viewMenu = new Menu("View");
        CheckMenuItem showExplorerItem = new CheckMenuItem("Show Project Explorer");
        showExplorerItem.setSelected(true);
        CheckMenuItem showPropertiesItem = new CheckMenuItem("Show Properties Panel");
        showPropertiesItem.setSelected(true);
        viewMenu.getItems().addAll(
            showExplorerItem,
            showPropertiesItem,
            new SeparatorMenuItem(),
            new MenuItem("Zoom In") {{ setOnAction(e -> logger.info("Zoom In clicked")); }},
            new MenuItem("Zoom Out") {{ setOnAction(e -> logger.info("Zoom Out clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Reset Layout") {{ setOnAction(e -> logger.info("Reset Layout clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Dark Theme") {{ setOnAction(e -> onChangeTheme("dark")); }},
            new MenuItem("Light Theme") {{ setOnAction(e -> onChangeTheme("light")); }}
        );

        // Run Menu
        Menu runMenu = new Menu("Run");
        runMenu.getItems().addAll(
            new MenuItem("Run All Tests") {{ setOnAction(e -> onRunAllTests()); }},
            new MenuItem("Run Selected Test") {{ setOnAction(e -> logger.info("Run Selected Test clicked")); }},
            new MenuItem("Run Selected Suite") {{ setOnAction(e -> logger.info("Run Selected Suite clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Stop Tests") {{ setOnAction(e -> logger.info("Stop Tests clicked")); }},
            new MenuItem("Pause Tests") {{ setOnAction(e -> logger.info("Pause Tests clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Test Settings") {{ setOnAction(e -> logger.info("Test Settings clicked")); }}
        );

        // Tools Menu
        Menu toolsMenu = new Menu("Tools");
        toolsMenu.getItems().addAll(
            new MenuItem("POM Inspector") {{ setOnAction(e -> logger.info("POM Inspector clicked")); }},
            new MenuItem("Element Locator") {{ setOnAction(e -> logger.info("Element Locator clicked")); }},
            new MenuItem("API Tester") {{ setOnAction(e -> logger.info("API Tester clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Network Monitor") {{ setOnAction(e -> logger.info("Network Monitor clicked")); }},
            new MenuItem("Console") {{ setOnAction(e -> logger.info("Console clicked")); }}
        );

        // Help Menu
        Menu helpMenu = new Menu("Help");
        helpMenu.getItems().addAll(
            new MenuItem("Documentation") {{ setOnAction(e -> logger.info("Documentation clicked")); }},
            new MenuItem("Tutorials") {{ setOnAction(e -> logger.info("Tutorials clicked")); }},
            new MenuItem("API Reference") {{ setOnAction(e -> logger.info("API Reference clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Check for Updates") {{ setOnAction(e -> logger.info("Check for Updates clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("About SeleniumIDE") {{ setOnAction(e -> showAboutDialog()); }}
        );

        menuBar.getMenus().addAll(fileMenu, editMenu, viewMenu, runMenu, toolsMenu, helpMenu);
        return menuBar;
    }

    /**
     * Create toolbar with quick actions
     */
    private ToolBar createToolBar() {
        ToolBar toolBar = new ToolBar();
        toolBar.setStyle("-fx-background-color: #f9f9f9;");

        Button newButton = new Button("📄 New");
        newButton.setOnAction(e -> onNewProject());
        
        Button openButton = new Button("📁 Open");
        openButton.setOnAction(e -> onOpenProject());
        
        Button saveButton = new Button("💾 Save");
        saveButton.setOnAction(e -> onSaveProject());
        
        toolBar.getItems().addAll(newButton, openButton, saveButton);
        toolBar.getItems().add(new Separator());

        Button runButton = new Button("▶ Run Tests");
        runButton.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px; -fx-font-weight: bold;");
        runButton.setOnAction(e -> onRunAllTests());
        
        Button stopButton = new Button("⏹ Stop");
        stopButton.setOnAction(e -> logger.info("Stop clicked"));
        
        toolBar.getItems().addAll(runButton, stopButton);
        toolBar.getItems().add(new Separator());

        Label statusIconLabel = new Label("●");
        statusIconLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #107c10;");
        
        Label readyLabel = new Label("Ready");
        readyLabel.setStyle("-fx-font-size: 11px;");
        
        toolBar.getItems().addAll(statusIconLabel, readyLabel);
        
        return toolBar;
    }

    /**
     * Create center pane with split panels
     */
    private VBox createCenterPane() {
        VBox centerPane = new VBox();

        // Create project explorer panel
        projectExplorer = new ProjectExplorerPanel();

        // Create test editor panel
        testCaseEditor = new TestCaseEditorPanel();

        // Create test executor panel
        testExecutor = new TestExecutionPanel();

        // Horizontal split - Left (Explorer) | Center+Right (Editor+Executor)
        SplitPane horizontalSplit = new SplitPane();
        horizontalSplit.setOrientation(Orientation.HORIZONTAL);
        horizontalSplit.setDividerPosition(0, 0.2);
        horizontalSplit.getItems().addAll(projectExplorer);

        // Horizontal split for center area - Center (Editor) | Right (Executor)
        SplitPane centerRightSplit = new SplitPane();
        centerRightSplit.setOrientation(Orientation.HORIZONTAL);
        centerRightSplit.setDividerPosition(0, 0.65);
        centerRightSplit.getItems().addAll(testCaseEditor, testExecutor);

        horizontalSplit.getItems().add(centerRightSplit);

        // Vertical split - Top (EditorAndExecutor) | Bottom (Reports)
        reportViewer = new ReportViewerPanel();
        SplitPane verticalSplit = new SplitPane();
        verticalSplit.setOrientation(Orientation.VERTICAL);
        verticalSplit.setDividerPosition(0, 0.75);
        verticalSplit.getItems().addAll(horizontalSplit, reportViewer);

        VBox.setVgrow(verticalSplit, javafx.scene.layout.Priority.ALWAYS);
        centerPane.getChildren().add(verticalSplit);

        return centerPane;
    }

    /**
     * Create status bar
     */
    private HBox createStatusBar() {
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

    private Menu createRecentProjectsMenu() {
        Menu recentMenu = new Menu("Recent Projects");
        recentMenu.getItems().addAll(
            new MenuItem("TestProject_01") {{ setOnAction(e -> logger.info("Recent project clicked")); }},
            new MenuItem("TestProject_02") {{ setOnAction(e -> logger.info("Recent project clicked")); }},
            new SeparatorMenuItem(),
            new MenuItem("Clear Recent") {{ setOnAction(e -> logger.info("Clear Recent clicked")); }}
        );
        return recentMenu;
    }

    private void onNewProject() {
        logger.info("New Project clicked");
    }

    private void onOpenProject() {
        logger.info("Open Project clicked");
    }

    private void onSaveProject() {
        logger.info("Save Project clicked");
    }

    private void onRunAllTests() {
        logger.info("Run All Tests clicked");
        if (testExecutor != null) {
            reportViewer.appendLog("[INFO] Test execution started...");
        }
    }

    private void onOpenPreferences() {
        logger.info("Preferences clicked");
        SettingsDialog settingsDialog = new SettingsDialog(primaryStage);
        settingsDialog.showAndWait();
    }

    private void onChangeTheme(String theme) {
        logger.info("Changing theme to: {}", theme);
        try {
            if (mainScene != null) {
                UIManager.applyTheme(mainScene, theme);
            }
        } catch (Exception e) {
            logger.warn("Failed to change theme", e);
        }
        // persist the choice
        try {
            Properties props = loadApplicationProperties();
            String dbPath = props.getProperty("db.path", System.getProperty("user.home") + "/.seleniumide/data/seleniumide.db");
            com.seleniumide.core.database.DatabaseManager db = com.seleniumide.core.database.DatabaseManager.getInstance(dbPath);
            com.seleniumide.core.preferences.PreferencesManager prefs = com.seleniumide.core.preferences.PreferencesManager.getInstance(db);
            prefs.setPreference("ui.theme", theme);
        } catch (Exception ex) {
            logger.warn("Failed to persist theme preference", ex);
        }
    }

    private Properties loadApplicationProperties() {
        Properties props = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/application.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception e) {
            logger.warn("Failed to load application.properties", e);
        }
        return props;
    }

    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About SeleniumIDE Pro");
        alert.setHeaderText("SeleniumIDE Pro v1.0.0");
        alert.setContentText("Professional Test Automation IDE for Selenium\n\n" +
                "Built with JavaFX, Selenium WebDriver, and Page Object Model\n" +
                "Features: Hybrid Framework, PDF Reporting, Multi-browser Support\n\n" +
                "© 2026 SeleniumIDE Team\n" +
                "License: MIT");
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void onApplicationClose() {
        logger.info("SeleniumIDE Application closing");
    }

    public static void main(String[] args) {
        logger.info("SeleniumIDE starting...");
        launch(args);
    }
}
