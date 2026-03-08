package com.seleniumide;

import com.seleniumide.keyword.*;
import com.seleniumide.core.database.DatabaseManager;
import com.seleniumide.core.preferences.PreferencesManager;
import com.seleniumide.runner.TestExecutor;
import com.seleniumide.ui.dialogs.ConfigDialog;
import com.seleniumide.ui.panels.ProjectExplorerPanel;
import com.seleniumide.ui.panels.ReportViewerPanel;
import com.seleniumide.ui.panels.PageObjectPanel;
import com.seleniumide.ui.panels.TestCaseEditorPanel;
import com.seleniumide.ui.panels.TestExecutionPanel;
import com.seleniumide.inspector.InspectorHUDController;
import javafx.application.Platform;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import java.nio.file.Files;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import com.seleniumide.inspector.FileChangePollingService;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.runner.TestRunner;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import com.seleniumide.runner.TestExecutionReport;


public class AppController {
    private static final Logger logger = LoggerFactory.getLogger(AppController.class);

    private Stage primaryStage;
    private BorderPane rootPane;
    private Scene mainScene;
    private ProjectExplorerPanel projectExplorer;
    private TabPane editorTabPane1;
    private TestExecutionPanel testExecutionPanel;
    private Stage executionStage;
    private ReportViewerPanel reportViewer;
    private KeywordRegistry keywordRegistry;
    private TestExecutor testExecutor;
    private InspectorHUDController inspectorHUDController;
    private PreferencesManager preferencesManager;
    private final List<FileChangePollingService> pollingServices = new ArrayList<>();

    private java.io.File currentProjectDir = null;

    public void start(Stage stage) {
        this.primaryStage = stage;
        loadApplicationProperties();
        initializeDatabase();
        initializeKeywordRegistry();
        initializeMainLayout();

        mainScene = new Scene(rootPane, 1100, 720);
        mainScene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        primaryStage.setScene(mainScene);
        primaryStage.setTitle("Unified Test Studio");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        rootPane.prefWidthProperty().bind(primaryStage.widthProperty());
        rootPane.prefHeightProperty().bind(primaryStage.heightProperty());

        primaryStage.setOnCloseRequest(e -> onApplicationClose());

        try {
            javafx.scene.input.KeyCombination saveComb = javafx.scene.input.KeyCombination.keyCombination("Shortcut+S");
            mainScene.getAccelerators().put(saveComb, () -> Platform.runLater(() -> {
                try { onSaveProject(); } catch (Exception ex) { logger.warn("Save accelerator failed", ex); }
            }));

            javafx.scene.input.KeyCombination newComb = javafx.scene.input.KeyCombination.keyCombination("Shortcut+N");
            mainScene.getAccelerators().put(newComb, () -> Platform.runLater(() -> {
                try { onNewProject(); } catch (Exception ex) { logger.warn("New accelerator failed", ex); }
            }));

            javafx.scene.input.KeyCombination openComb = javafx.scene.input.KeyCombination.keyCombination("Shortcut+O");
            mainScene.getAccelerators().put(openComb, () -> Platform.runLater(() -> {
                try { onOpenProject(); } catch (Exception ex) { logger.warn("Open accelerator failed", ex); }
            }));
        } catch (Exception ex) {
            logger.debug("Failed to install scene-level accelerators", ex);
        }

        primaryStage.hide();
        Platform.runLater(this::promptCreateProjectOnStartup);
    }

    private void initializeMainLayout() {
        rootPane = new BorderPane();

        VBox center = createCenterPane();
        rootPane.setCenter(center);

        VBox topContainer = new VBox(0);
        topContainer.getChildren().addAll(
                MenuFactory.create(e -> onNewProject(), e -> onOpenProject(), e -> onSaveProject(), e -> onConfig(), e -> onRefresh(),
                        null, e -> onResetViews(), e -> applyDefaultTheme(), e -> applyDarkTheme(), null),
                ToolBarFactory.create(e -> onNewProject(), e -> onOpenProject(), e -> onSaveProject(), e -> runCurrentOpenTest(), e -> logger.info("Stop clicked"),
                        null, e -> onConfig(), e -> onScriptTest(), e -> onShowExecutionDialog())
        );
        rootPane.setTop(topContainer);
        rootPane.setBottom(StatusBarFactory.create());
    }

    private VBox createCenterPane() {
        VBox centerPane = new VBox();

        projectExplorer = new ProjectExplorerPanel(preferencesManager);
        projectExplorer.setOnFileOpen(this::openFileInEditor);
        projectExplorer.setOnScriptTest(this::onScriptTest);

        editorTabPane1 = new TabPane();

        testExecutionPanel = new TestExecutionPanel(keywordRegistry);
        testExecutor = new TestExecutor(keywordRegistry);
        inspectorHUDController = new InspectorHUDController(keywordRegistry, testExecutor);

        SplitPane horizontalSplit = new SplitPane();
        horizontalSplit.setOrientation(Orientation.HORIZONTAL);
        horizontalSplit.setDividerPosition(0, 0.2);
        horizontalSplit.getItems().addAll(projectExplorer, editorTabPane1);

        reportViewer = new ReportViewerPanel();
        try {
            testExecutionPanel.setLogConsumer(reportViewer::appendLog);
        } catch (Exception ex) {
            logger.warn("Failed to wire test executor logs to report viewer", ex);
        }

        SplitPane verticalSplit = new SplitPane();
        verticalSplit.setOrientation(Orientation.VERTICAL);
        verticalSplit.setDividerPosition(0, 0.75);
        verticalSplit.getItems().addAll(horizontalSplit, reportViewer);

        VBox.setVgrow(verticalSplit, javafx.scene.layout.Priority.ALWAYS);
        centerPane.getChildren().add(verticalSplit);

        return centerPane;
    }

      private void openFileInEditor(File file) {
        TabPane targetEditor = editorTabPane1;
        boolean isUtpom = file.getName().endsWith(".utpom");
        boolean isUtstest = file.getName().endsWith(".utstest");
    
        for (Tab tab : targetEditor.getTabs()) {
            if (file.equals(tab.getUserData())) {
                if ((isUtpom && tab.getContent() instanceof PageObjectPanel) ||
                    (isUtstest && tab.getContent() instanceof TestCaseEditorPanel)) {
                    targetEditor.getSelectionModel().select(tab);
                    return;
                }
                targetEditor.getTabs().remove(tab);
                break;
            }
        }
    
        try {
            Tab tab = new Tab(file.getName());
            tab.setUserData(file);
    
            if (isUtstest) {
                TestCaseEditorPanel editor = new TestCaseEditorPanel(keywordRegistry, currentProjectDir);
                editor.openFile(file);
                tab.setContent(editor);
            } else if (isUtpom) {
                PageObjectPanel editor = new PageObjectPanel();
                editor.loadPageObject(file);
                tab.setContent(editor);
            } else {
                // Generic text editor for any other file type
                TextArea genericEditor = new TextArea();
                try {
                    String content = Files.readString(file.toPath());
                    genericEditor.setText(content);
                } catch (Exception e) {
                    logger.error("Failed to read generic file: {}", file.getAbsolutePath(), e);
                    genericEditor.setText("Could not load file: " + e.getMessage());
                }
                tab.setContent(genericEditor);
            }
    
            targetEditor.getTabs().add(tab);
            targetEditor.getSelectionModel().select(tab);

            // Start polling for changes in the test case file
            if (isUtstest) {
                FileChangePollingService pollingService = new FileChangePollingService(file, modifiedFile -> {
                    Platform.runLater(() -> {
                        if (inspectorHUDController != null && inspectorHUDController.isHUDVisible()) {
                            inspectorHUDController.getHudTestStepManager().loadTestCaseIntoMemory(modifiedFile.getAbsolutePath());
                        }
                        TestCaseEditorPanel editor = (TestCaseEditorPanel) tab.getContent();
                        editor.refreshFile();
                    });
                });
                pollingService.start();
                pollingServices.add(pollingService);
                tab.setOnClosed(e -> stopPollingForFile(file));
            }

        } catch (Exception ex) {
            logger.warn("Failed to open file in editor", ex);
        }
    }

    private void stopPollingForFile(File file) {
        pollingServices.stream()
                .filter(service -> service.getFileToWatch().equals(file))
                .findFirst()
                .ifPresent(service -> {
                    service.stop();
                    pollingServices.remove(service);
                });
    }
    
    private void runCurrentOpenTest() {
        onRunTests();
    }

    private void onNewProject() {
        logger.info("New Project clicked");
        promptCreateProjectOnStartup();
    }

    private void onOpenProject() {
        logger.info("Open Project clicked");
        try {
            javafx.stage.DirectoryChooser chooser = new javafx.stage.DirectoryChooser();
            chooser.setTitle("Select Project Directory");
            File selected = chooser.showDialog(primaryStage);
            if (selected != null) {
                File projectFile = new File(selected, ".project");
                if (projectFile.exists()) {
                    projectExplorer.loadProject(selected);
                    currentProjectDir = selected;
                    if (inspectorHUDController != null) {
                        inspectorHUDController.setProjectDirectory(currentProjectDir);
                    }
                    if (reportViewer != null) {
                        reportViewer.appendLog("[INFO ] Loaded project: " + selected.getAbsolutePath());
                    }
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Invalid Project");
                    alert.setHeaderText("Not a valid Unified Test Studio project");
                    alert.setContentText("The selected directory does not contain a valid .project file. Please select a project created by this IDE or create a new one.");
                    alert.showAndWait();
                    currentProjectDir = null;
                }
            }
        } catch (Exception ex) {
            logger.warn("Failed to open project", ex);
        }
    }

    private void onSaveProject() {
        logger.info("Save Project clicked. Saving all pending changes.");

        // Save the currently active editor tab
        Tab selectedTab = getActiveTab();
        if (selectedTab != null) {
            if (selectedTab.getContent() instanceof TestCaseEditorPanel) {
                ((TestCaseEditorPanel) selectedTab.getContent()).onSaveTestCase();
                if (reportViewer != null) reportViewer.appendLog("[INFO] Saved active test case from editor.");
            } else if (selectedTab.getContent() instanceof PageObjectPanel) {
                ((PageObjectPanel) selectedTab.getContent()).savePageObject();
                if (reportViewer != null) reportViewer.appendLog("[INFO] Saved active page object from editor.");
            } else if (selectedTab.getContent() instanceof TextArea) {
                File fileToSave = (File) selectedTab.getUserData();
                if (fileToSave != null) {
                    try {
                        String content = ((TextArea) selectedTab.getContent()).getText();
                        Files.writeString(fileToSave.toPath(), content);
                        if (reportViewer != null) reportViewer.appendLog("[INFO] Saved generic file: " + fileToSave.getName());
                    } catch (Exception e) {
                        logger.error("Failed to save generic file: {}", fileToSave.getAbsolutePath(), e);
                        if (reportViewer != null) reportViewer.appendLog("[ERROR] Failed to save " + fileToSave.getName() + ": " + e.getMessage());
                    }
                }
            }
        }

        // Save any files marked as dirty by the HUD (if auto-save failed)
        if (inspectorHUDController != null) {
            com.seleniumide.inspector.DirtyFilesManager dirtyFilesManager = com.seleniumide.inspector.DirtyFilesManager.getInstance();
            java.util.Set<String> dirtyFiles = new java.util.HashSet<>(dirtyFilesManager.getDirtyFiles());

            if (!dirtyFiles.isEmpty()) {
                logger.info("Found {} dirty files from HUD. Attempting to save...", dirtyFiles.size());
                if (reportViewer != null) reportViewer.appendLog("[INFO] Saving " + dirtyFiles.size() + " unsaved file(s) from Inspector HUD...");
            }

            for (String filePath : dirtyFiles) {
                File file = new File(filePath);
                try {
                    if (filePath.endsWith(".utstest")) {
                        com.seleniumide.model.testcase.TestCase testCase = inspectorHUDController.getHudTestStepManager().getInMemoryTestCase();
                        if (testCase != null) {
                            com.seleniumide.model.testcase.TestModelManager.saveToFile(testCase, file);
                            logger.info("Saved dirty test case from fallback: {}", filePath);
                        }
                    } else if (filePath.endsWith(".utpom")) {
                        // Corrected logic: Don't rely on the pending list.
                        // Get all locators from the definitive in-memory test case.
                        com.seleniumide.model.testcase.TestCase testCase = inspectorHUDController.getHudTestStepManager().getInMemoryTestCase();
                        if (testCase != null) {
                            java.util.List<com.seleniumide.model.pom.ElementLocator> allLocators = new java.util.ArrayList<>();
                            for (com.seleniumide.model.testcase.TestStep step : testCase.getSteps()) {
                                for (com.seleniumide.model.testcase.Parameter param : step.getParameters()) {
                                    if ("target".equals(param.getId()) && param.getParameterValue() != null) {
                                        String[] parts = param.getParameterValue().getValue().split("=", 2);
                                        if (parts.length == 2) {
                                            allLocators.add(new com.seleniumide.model.pom.ElementLocator(step.getTitle(), parts[0], parts[1]));
                                        }
                                        break; // Found the target parameter
                                    }
                                }
                            }
                            if (!allLocators.isEmpty()) {
                                com.seleniumide.model.pom.PageObjectManager.addElementsToPageObject(file, allLocators);
                                logger.info("Saved {} locators to {} from fallback.", allLocators.size(), filePath);
                            }
                        }
                    }
                    dirtyFilesManager.markAsClean(file);
                    if (reportViewer != null) reportViewer.appendLog("[SUCCESS] Saved " + file.getName());

                } catch (Exception e) {
                    logger.error("Failed to save dirty file from HUD using fallback: {}", filePath, e);
                    if (reportViewer != null) reportViewer.appendLog("[ERROR] Failed to save " + file.getName() + ": " + e.getMessage());
                }
            }
        }
    }

    private void onConfig() {
        logger.info("Config clicked");
        if (currentProjectDir != null) {
            java.io.File configFile = new java.io.File(currentProjectDir, "src/main/resources/config.properties");
            if (configFile.exists()) {
                ConfigDialog dialog = new ConfigDialog(configFile);
                dialog.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Configuration File Not Found");
                alert.setHeaderText(null);
                alert.setContentText("The configuration file (config.properties) was not found in the current project.");
                alert.showAndWait();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("No Project Open");
            alert.setHeaderText(null);
            alert.setContentText("Please open a project to view its configuration.");
            alert.showAndWait();
        }
    }

    private void onScriptTest() {
        onScriptTest(null, null);
    }
    
    private void onScriptTest(File testCaseToSelect, String url) {
        logger.info("Script Test clicked");
        if (currentProjectDir == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("No Project Open");
            alert.setHeaderText(null);
            alert.setContentText("Please open a project to run Script Test.");
            alert.showAndWait();
            return;
        }

        try {
            if (url == null || url.isEmpty()) {
                java.io.File configFile = new java.io.File(currentProjectDir, "src/main/resources/config.properties");
                if (!configFile.exists()) {
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Configuration File Not Found");
                    alert.setHeaderText(null);
                    alert.setContentText("The configuration file (config.properties) was not found. Please configure settings first.");
                    alert.showAndWait();
                    return;
                }

                java.util.Properties props = new java.util.Properties();
                try (java.io.FileInputStream in = new java.io.FileInputStream(configFile)) {
                    props.load(in);
                }
                url = props.getProperty("url", "http://localhost:8080");
            }
            
            if (inspectorHUDController == null) {
                inspectorHUDController = new InspectorHUDController(keywordRegistry, testExecutor);
            }
            inspectorHUDController.setProjectDirectory(currentProjectDir);

            inspectorHUDController.showHUD(url, testCaseToSelect, locator -> {
                logger.info("Element captured in Script Test: {}", locator.getName());
                if (reportViewer != null) {
                    reportViewer.appendLog("[INFO] Captured element: " + locator.getName() + " (" + locator.getType() + "=" + locator.getValue() + ")");
                }
            }, modifiedFile -> {
                logger.info("Test case file modified by inspector: {}", modifiedFile.getAbsolutePath());
                openFileInEditor(modifiedFile);
            });
        } catch (Exception ex) {
            logger.error("Error launching Script Test", ex);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Script Test Error");
            alert.setHeaderText(null);
            alert.setContentText("Failed to launch Script Test: " + ex.getMessage());
            alert.showAndWait();
        }
    }

    private void promptCreateProjectOnStartup() {
        try {
            StartupDialog.showStartup(primaryStage,
                    createdDir -> {
                        try {
                            projectExplorer.loadProject(createdDir);
                            currentProjectDir = createdDir;
                            if (inspectorHUDController != null) {
                                inspectorHUDController.setProjectDirectory(currentProjectDir);
                            }
                            if (reportViewer != null) reportViewer.appendLog("[INFO ] Created project: " + createdDir.getAbsolutePath());
                            Platform.runLater(() -> primaryStage.show());
                        } catch (Exception e) {
                            logger.warn("Failed to load created project", e);
                        }
                    },
                    () -> {
                        onOpenProject();
                        if (currentProjectDir != null) {
                            Platform.runLater(() -> primaryStage.show());
                        } else {
                            Platform.runLater(this::promptCreateProjectOnStartup);
                        }
                    },
                    () -> {
                        Platform.runLater(() -> primaryStage.show());
                    },
                    reportViewer != null ? reportViewer::appendLog : s -> {}
            );
        } catch (Exception ex) {
            logger.warn("Startup dialog failed", ex);
            Platform.runLater(() -> primaryStage.show());
        }
    }

    private void loadApplicationProperties() {
        try (InputStream in = getClass().getResourceAsStream("/application.properties")) {
            if (in != null) {
                java.util.Properties p = new java.util.Properties();
                p.load(in);
                logger.info("Loaded application.properties");
            }
        } catch (Exception ex) {
            logger.debug("No application.properties found or failed to load", ex);
        }
    }

    private void initializeKeywordRegistry() {
        keywordRegistry = new KeywordRegistry();

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Launch",
                "Launch Browser",
                "Launches a new browser session.",
                List.of(
                        new ParameterDescriptor("browser", ParameterType.STRING, "The browser to launch (e.g., Chrome, Firefox).")
                ),
                false,
                KeywordType.ACTION
        ), LaunchKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Connect",
                "On Page",
                "Sets the context to a specific Page Object for subsequent actions.",
                List.of(
                        new ParameterDescriptor("Connection Name", ParameterType.STRING, "The WebDriver connection to use."),
                        new ParameterDescriptor("Page Object", ParameterType.STRING, "The Page Object file to use.")
                ),
                false,
                KeywordType.PAGE_CONTEXT
        ), ConnectKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Navigate",
                "Navigate to URL",
                "Navigates the browser to a specified URL.",
                List.of(
                        new ParameterDescriptor("url", ParameterType.STRING, "The target URL to navigate to.")
                ),
                false,
                KeywordType.ACTION
        ), NavigateKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Click",
                "Click",
                "Clicks on a web element.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to click.")
                ),
                true,
                KeywordType.ACTION
        ), ClickKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Input",
                "Input",
                "Inputs text into a field.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to target."),
                        new ParameterDescriptor("value", ParameterType.STRING, "The text to input.")
                ),
                true,
                KeywordType.ACTION
        ), InputKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Assertion",
                "Assertion",
                "Asserts a condition.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to target."),
                        new ParameterDescriptor("assertionType", ParameterType.STRING, "The type of assertion.")
                ),
                true,
                KeywordType.ACTION
        ), AssertionKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Extract",
                "Extract",
                "Extracts data from an element.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to target."),
                        new ParameterDescriptor("variableName", ParameterType.STRING, "The name of the variable to store the extracted data.")
                ),
                true,
                KeywordType.ACTION
        ), ExtractKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Validate",
                "Validate",
                "Validates an element.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to validate.")
                ),
                true,
                KeywordType.ACTION
        ), ValidateKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.DoubleClick",
                "DoubleClick",
                "Double-clicks on a web element.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to double-click.")
                ),
                true,
                KeywordType.ACTION
        ), DoubleClickKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Download",
                "Download",
                "Downloads a file from a link.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The link to download from."),
                        new ParameterDescriptor("value", ParameterType.STRING, "The path to save the file to.")
                ),
                false,
                KeywordType.ACTION
        ), DownloadKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Drag",
                "Drag",
                "Starts a drag-and-drop operation.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to drag.")
                ),
                true,
                KeywordType.ACTION
        ), DragKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Drop",
                "Drop",
                "Finishes a drag-and-drop operation.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to drop on.")
                ),
                true,
                KeywordType.ACTION
        ), DropKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Hover",
                "Hover",
                "Hovers the mouse over a web element.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to hover over.")
                ),
                true,
                KeywordType.ACTION
        ), HoverKeyword.class);
    }

    private void onRefresh() {
        if (currentProjectDir != null) {
            projectExplorer.loadProject(currentProjectDir);
            if (reportViewer != null) {
                reportViewer.appendLog("[INFO] Refreshed project: " + currentProjectDir.getAbsolutePath());
            }
        }
    }

    private void onShowExecutionDialog() {
        if (testExecutionPanel != null) {
            if (executionStage == null) {
                executionStage = new Stage();
                executionStage.setTitle("Execution Panel");
                Scene scene = new Scene(testExecutionPanel, 600, 400);
                executionStage.setScene(scene);
            }

            if (currentProjectDir != null) {
                List<File> testFiles = findTestFiles(currentProjectDir);
                testExecutionPanel.setTestFiles(testFiles);
            }

            executionStage.show();
        }
    }

    private void onResetViews() {
        // Future implementation
    }

    private void applyDefaultTheme() {
        if (mainScene == null) return;
        mainScene.getStylesheets().clear();
        String css = getClass().getResource("/styles/application.css").toExternalForm();
        mainScene.getStylesheets().add(css);
        logger.info("Applied default theme.");
    }

    private void applyDarkTheme() {
        if (mainScene == null) return;
        mainScene.getStylesheets().clear();
        String css = getClass().getResource("/styles/dark-theme.css").toExternalForm();
        mainScene.getStylesheets().add(css);
        logger.info("Applied dark theme.");
    }

    private void onApplicationClose() {
        logger.info("Application closing");
        Platform.exit();
    }

    private List<File> findTestFiles(File directory) {
        List<File> testFiles = new ArrayList<>();
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    testFiles.addAll(findTestFiles(file));
                } else if (file.getName().endsWith(".utstest")) {
                    testFiles.add(file);
                }
            }
        }
        return testFiles;
    }

    private Tab getActiveTab() {
        return editorTabPane1.getSelectionModel().getSelectedItem();
    }

    private void onRunTests() {
        Tab selectedTab = getActiveTab();
        if (selectedTab == null || !(selectedTab.getContent() instanceof TestCaseEditorPanel)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Run Test");
            alert.setHeaderText("No test case selected");
            alert.setContentText("Please open a .utstest file in the editor to run it.");
            alert.showAndWait();
            return;
        }

        TestCaseEditorPanel editor = (TestCaseEditorPanel) selectedTab.getContent();
        File testFile = editor.getCurrentOpenFile();
        if (testFile == null) {
            return;
        }

        editor.onSaveTestCase();

        java.util.function.Consumer<String> progressReporter = reportViewer.createNewLogTab(testFile.getName());

        javafx.concurrent.Task<TestExecutionReport> task = new javafx.concurrent.Task<>() {
            @Override
            protected TestExecutionReport call() throws Exception {
                progressReporter.accept("[INFO] Starting test: " + testFile.getName());
                com.seleniumide.model.testcase.TestCase testCase = TestModelManager.loadFromFile(testFile);
                java.util.List<com.seleniumide.model.testcase.TestCase> testCasesToRun = java.util.Collections.singletonList(testCase);
                
                final TestExecutionReport[] finalReport = {null};
                
                TestRunner runner = new TestRunner(
                    testCasesToRun,
                    testExecutor,
                    report -> finalReport[0] = report,
                    progressReporter
                );

                runner.run();

                return finalReport[0];
            }

            @Override
            protected void succeeded() {
                progressReporter.accept("[INFO] Test finished.");
                TestExecutionReport report = getValue();
                if (report != null) {
                    progressReporter.accept("[INFO] Summary: " + report.getTestsPassed() + " passed, " + report.getTestsFailed() + " failed.");
                }
            }

            @Override
            protected void failed() {
                progressReporter.accept("[ERROR] Test execution failed critically: " + getException().getMessage());
                getException().printStackTrace();
            }
        };

        Thread t = new Thread(task, "TestRunner-" + testFile.getName());
        t.setDaemon(true);
        t.start();
    }

    private void initializeDatabase() {
        try {
            String dbPath = System.getProperty("db.path", "${user.home}/.seleniumide/database.db");
            DatabaseManager dbManager = DatabaseManager.getInstance(dbPath);
            preferencesManager = PreferencesManager.getInstance(dbManager);
        } catch (Exception e) {
            logger.error("Failed to initialize database", e);
            throw new RuntimeException("Failed to initialize database", e);
        }
    }
}
