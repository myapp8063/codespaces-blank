package com.seleniumide;

import com.seleniumide.keyword.ClickKeyword;
import com.seleniumide.keyword.ConnectKeyword;
import com.seleniumide.keyword.KeywordDescriptor;
import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.keyword.NavigateKeyword;
import com.seleniumide.keyword.ParameterDescriptor;
import com.seleniumide.keyword.ParameterType;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.runner.TestExecutor;
import com.seleniumide.ui.dialogs.ConfigDialog;
import com.seleniumide.ui.panels.ProjectExplorerPanel;
import com.seleniumide.ui.panels.ReportViewerPanel;
import com.seleniumide.ui.panels.PageObjectPanel;
import com.seleniumide.ui.panels.TestCaseEditorPanel;
import com.seleniumide.ui.panels.TestExecutionPanel;
import javafx.application.Platform;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.InputStream;
import java.util.List;

public class AppController {
    private static final Logger logger = LoggerFactory.getLogger(AppController.class);

    private Stage primaryStage;
    private BorderPane rootPane;
    private Scene mainScene;
    private ProjectExplorerPanel projectExplorer;
    private TabPane editorTabPane;
    private TestExecutionPanel testExecutionPanel;
    private ReportViewerPanel reportViewer;
    private KeywordRegistry keywordRegistry;
    private TestExecutor testExecutor;

    private java.io.File currentProjectDir = null;

    public void start(Stage stage) {
        this.primaryStage = stage;
        loadApplicationProperties();
        initializeKeywordRegistry();
        initializeMainLayout();

        mainScene = new Scene(rootPane, 1100, 720);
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
                MenuFactory.create(e -> onNewProject(), e -> onOpenProject(), e -> onSaveProject(), e -> onConfig(),
                        null),
                ToolBarFactory.create(e -> onNewProject(), e -> onOpenProject(), e -> onSaveProject(), e -> runCurrentOpenTest(), e -> logger.info("Stop clicked"),
                        null)
        );
        rootPane.setTop(topContainer);

        setupRunButtonBindings();

        rootPane.setBottom(StatusBarFactory.create());
    }

    private VBox createCenterPane() {
        VBox centerPane = new VBox();

        projectExplorer = new ProjectExplorerPanel();
        editorTabPane = new TabPane();
        projectExplorer.setOnFileOpen(this::openFileInEditor);

        testExecutionPanel = new TestExecutionPanel(keywordRegistry);

        SplitPane horizontalSplit = new SplitPane();
        horizontalSplit.setOrientation(Orientation.HORIZONTAL);
        horizontalSplit.setDividerPosition(0, 0.2);
        horizontalSplit.getItems().addAll(projectExplorer);

        SplitPane centerRightSplit = new SplitPane();
        centerRightSplit.setOrientation(Orientation.HORIZONTAL);
        centerRightSplit.setDividerPosition(0, 0.65);
        centerRightSplit.getItems().addAll(editorTabPane, testExecutionPanel);

        horizontalSplit.getItems().add(centerRightSplit);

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

    private void setupRunButtonBindings() {
        // bindings can be added here in the future
    }

    private void openFileInEditor(File file) {
        try {
            if (file.getName().endsWith(".utstest")) {
                TestCaseEditorPanel editor = new TestCaseEditorPanel(keywordRegistry);
                editor.openFile(file);
                Tab tab = new Tab(file.getName(), editor);
                editorTabPane.getTabs().add(tab);
                editorTabPane.getSelectionModel().select(tab);
            } else if (file.getName().endsWith(".utpom")) {
                PageObjectPanel editor = new PageObjectPanel();
                editor.loadPageObject(file);
                Tab tab = new Tab(file.getName(), editor);
                editorTabPane.getTabs().add(tab);
                editorTabPane.getSelectionModel().select(tab);
            }
        } catch (Exception ex) {
            logger.warn("Failed to open file in editor", ex);
        }
    }
    
    private void runCurrentOpenTest() {
        Tab selectedTab = editorTabPane.getSelectionModel().getSelectedItem();
        if (selectedTab == null || !(selectedTab.getContent() instanceof TestCaseEditorPanel)) {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setTitle("Run Test");
            a.setHeaderText("No runnable test open");
            a.setContentText("Open a .utstest file in the editor to run it.");
            a.showAndWait();
            return;
        }

        TestCaseEditorPanel editor = (TestCaseEditorPanel) selectedTab.getContent();
        File f = editor.getCurrentOpenFile();
        if (f == null) return;

        testExecutionPanel.addTestToList(f.getAbsolutePath());
        testExecutionPanel.runSingleTest(f.getAbsolutePath());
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
        logger.info("Save Project clicked");
        Tab selectedTab = editorTabPane.getSelectionModel().getSelectedItem();
        if (selectedTab != null) {
            if (selectedTab.getContent() instanceof TestCaseEditorPanel) {
                ((TestCaseEditorPanel) selectedTab.getContent()).onSaveTestCase();
                 if (reportViewer != null) reportViewer.appendLog("[INFO ] Saved current test case");
            } else if (selectedTab.getContent() instanceof PageObjectPanel) {
                ((PageObjectPanel) selectedTab.getContent()).savePageObject();
                 if (reportViewer != null) reportViewer.appendLog("[INFO ] Saved current page object");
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

    private void promptCreateProjectOnStartup() {
        try {
            StartupDialog.showStartup(primaryStage,
                    createdDir -> {
                        try {
                            projectExplorer.loadProject(createdDir);
                            currentProjectDir = createdDir;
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
                "com.seleniumide.core.Connect",
                "Connect to WebDriver",
                "Initializes a connection to a local or remote WebDriver.",
                List.of(
                        new ParameterDescriptor("browser", ParameterType.STRING, "The browser to use (e.g., 'chrome', 'firefox')."),
                        new ParameterDescriptor("remoteUrl", ParameterType.STRING, "Optional: The URL of the remote WebDriver hub.")
                )
        ), ConnectKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Navigate",
                "Navigate to URL",
                "Navigates the browser to a specified URL.",
                List.of(
                        new ParameterDescriptor("url", ParameterType.STRING, "The target URL to navigate to.")
                )
        ), NavigateKeyword.class);

        keywordRegistry.registerKeyword(new KeywordDescriptor(
                "com.seleniumide.core.Click",
                "Click",
                "Clicks on a web element.",
                List.of(
                        new ParameterDescriptor("target", ParameterType.ELEMENT_LOCATOR, "The element to click.")
                )
        ), ClickKeyword.class);
    }

    private void onApplicationClose() {
        logger.info("Application closing");
        Platform.exit();
    }
}
