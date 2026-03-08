package com.seleniumide.inspector;

import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.model.pom.ElementLocator;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.TestExecutor;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.function.Consumer;

public class InspectorHUDController {
    private static final Logger logger = LoggerFactory.getLogger(InspectorHUDController.class);

    private Stage hudStage;
    private TextField urlField;
    private SmartFileSelector testcaseFileSelector;
    private SmartFileSelector pageObjectFileSelector;
    private TreeView<Object> capturedElementsTree;
    private Label statusLabel;
    private Button launchBrowserButton;
    private Button stopButton;
    private final ElementInspector elementInspector;
    private Consumer<File> onFileModifiedCallback;
    private VBox centerPanelContainer;
    private TitledPane filesSection;
    private File projectDirectory;
    private final KeywordRegistry keywordRegistry;
    private final TestExecutor testExecutor;
    private final HUDTestExecutor hudTestExecutor;

    private final HUDUIManager hudUIManager;
    private final HUDEventHandlers hudEventHandlers;
    private final HUDTestStepManager hudTestStepManager;
    private final HUDInlineEditing hudInlineEditing;
    private final HUDFileManager hudFileManager;
    private final ElementPersistenceManager elementPersistenceManager;

    public InspectorHUDController(KeywordRegistry keywordRegistry, TestExecutor testExecutor) {
        this.keywordRegistry = keywordRegistry;
        this.testExecutor = testExecutor;
        this.hudTestExecutor = new HUDTestExecutor(keywordRegistry);
        this.elementInspector = new ElementInspector();

        this.hudUIManager = new HUDUIManager(this);
        this.hudEventHandlers = new HUDEventHandlers(this);
        this.hudTestStepManager = new HUDTestStepManager(this);
        this.hudInlineEditing = new HUDInlineEditing(this, keywordRegistry);
        this.hudFileManager = new HUDFileManager(this);
        this.elementPersistenceManager = new ElementPersistenceManager(this);
    }

    public void showHUD(String initialUrl, File testCaseToSelect, Consumer<ElementLocator> onElementCaptured, Consumer<File> onFileModified) {
        this.onFileModifiedCallback = onFileModified;

        if (hudStage == null) {
            hudStage = hudUIManager.createHUDStage(initialUrl);
        }

        if (testCaseToSelect != null && testcaseFileSelector != null) {
            testcaseFileSelector.setSelectedFile(testCaseToSelect.getAbsolutePath());
        }

        hudStage.show();
        hudStage.toFront();
        logger.info("Setting up element captured callback.");
        hudEventHandlers.launchBrowser(initialUrl, (locator) -> {
            logger.info("2. Element captured callback triggered in InspectorHUDController.");
            // Ensure UI work runs on FX thread to avoid IllegalStateException from polling thread
            Platform.runLater(() -> {
                // Switch HUD to Edit mode when element is captured
                getHudUIManager().setEditMode(true);

                logger.info("2a. Element captured: Name={}", locator.getName());
                TestStep testStep = new TestStep();
                
                // MORE INTELLIGENT ACTION SELECTION
                try {
                    String tagName = getElementInspector().getDriver().findElement(toBy(locator)).getTagName();
                    if ("input".equalsIgnoreCase(tagName) || "textarea".equalsIgnoreCase(tagName)) {
                        testStep.setApiId("com.seleniumide.keyword.InputKeyword");
                    } else {
                        testStep.setApiId("com.seleniumide.keyword.ClickKeyword");
                    }
                } catch (Exception e) {
                    logger.warn("Could not determine element tag, defaulting to ClickKeyword.", e);
                    testStep.setApiId("com.seleniumide.keyword.ClickKeyword");
                }
                
                // The locator's default type/value are used initially
                testStep.getOrCreateParameter("target").getParameterValue().setValue(locator.getType() + "=" + locator.getValue());
                testStep.setTitle(locator.getName());
                
                // Pass the locator with all its options to the inline editor
                getHudInlineEditing().showInlineEditingMode(testStep, locator);
            });
        });
    }

    public void closeHUD() {
        if (hudStage != null) {
            hudEventHandlers.stopInspection();
            hudStage.close();
        }
    }

    public boolean isHUDVisible() {
        return hudStage != null && hudStage.isShowing();
    }

    public void setProjectDirectory(File projectDir) {
        this.projectDirectory = projectDir;
        if (testcaseFileSelector != null) {
            testcaseFileSelector.setProjectDirectory(projectDir);
        }
        if (pageObjectFileSelector != null) {
            pageObjectFileSelector.setProjectDirectory(projectDir);
        }
    }

    // Getters for sub-managers/controllers
    public HUDUIManager getHudUIManager() { return hudUIManager; }
    public HUDEventHandlers getHudEventHandlers() { return hudEventHandlers; }
    public HUDTestStepManager getHudTestStepManager() { return hudTestStepManager; }
    public HUDInlineEditing getHudInlineEditing() { return hudInlineEditing; }
    public HUDFileManager getHudFileManager() { return hudFileManager; }
    public ElementPersistenceManager getElementPersistenceManager() { return elementPersistenceManager; }
    public ElementInspector getElementInspector() { return elementInspector; }
    public TestExecutor getTestExecutor() { return testExecutor; }
    public HUDTestExecutor getHudTestExecutor() { return hudTestExecutor; }
    public File getProjectDirectory() { return projectDirectory; }
    public Consumer<File> getOnFileModifiedCallback() { return onFileModifiedCallback; }
    public KeywordRegistry getKeywordRegistry() { return keywordRegistry; }

    // Getters and Setters for UI components
    public Stage getHudStage() { return hudStage; }
    public void setHudStage(Stage hudStage) { this.hudStage = hudStage; }
    public TextField getUrlField() { return urlField; }
    public void setUrlField(TextField urlField) { this.urlField = urlField; }
    public SmartFileSelector getTestcaseFileSelector() { return testcaseFileSelector; }
    public void setTestcaseFileSelector(SmartFileSelector selector) { this.testcaseFileSelector = selector; }
    public SmartFileSelector getPageObjectFileSelector() { return pageObjectFileSelector; }
    public void setPageObjectFileSelector(SmartFileSelector selector) { this.pageObjectFileSelector = selector; }
    public TreeView<Object> getCapturedElementsTree() { return capturedElementsTree; }
    public void setCapturedElementsTree(TreeView<Object> treeView) {
        this.capturedElementsTree = treeView;
        // Add a listener to handle selection changes
        // Listener is now handled by the context menu in HUDUIManager
    }
    public Label getStatusLabel() { return statusLabel; }
    public void setStatusLabel(Label statusLabel) { this.statusLabel = statusLabel; }
    public Button getLaunchBrowserButton() { return launchBrowserButton; }
    public void setLaunchBrowserButton(Button button) { this.launchBrowserButton = button; }
    public Button getStopButton() { return stopButton; }
    public void setStopButton(Button stopButton) { this.stopButton = stopButton; }
    public VBox getCenterPanelContainer() { return centerPanelContainer; }
    public void setCenterPanelContainer(VBox container) { this.centerPanelContainer = container; }
    public TitledPane getFilesSection() { return filesSection; }
    public void setFilesSection(TitledPane pane) { this.filesSection = pane; }

    public void saveStep(com.seleniumide.model.testcase.TestStep testStep) {
        logger.info("4. saveStep in InspectorHUDController triggered.");
        if (elementPersistenceManager != null) {
            elementPersistenceManager.persistStep(testStep);
        }
    }

    private By toBy(ElementLocator locator) {
        switch (locator.getType().toLowerCase()) {
            case "id":
                return By.id(locator.getValue());
            case "name":
                return By.name(locator.getValue());
            case "css":
                return By.cssSelector(locator.getValue());
            case "xpath":
                return By.xpath(locator.getValue());
            case "linktext":
                return By.linkText(locator.getValue());
            case "partiallinktext":
                return By.partialLinkText(locator.getValue());
            case "tagname":
                return By.tagName(locator.getValue());
            default:
                throw new IllegalArgumentException("Unsupported locator type: " + locator.getType());
        }
    }
}
