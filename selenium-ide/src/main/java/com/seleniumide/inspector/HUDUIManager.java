package com.seleniumide.inspector;

import com.seleniumide.model.pom.ElementLocator;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.StepStatus;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import com.seleniumide.ui.utils.DragAndDropDataFormats;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiConsumer;

public class HUDUIManager {

    private static final Logger logger = LoggerFactory.getLogger(HUDUIManager.class);

    private final InspectorHUDController controller;
    private boolean isEditMode = false;
    private TitledPane filesSection;

    private final Image successIcon;
    private final Image failureIcon;
    private final Image activeIcon;

    public HUDUIManager(InspectorHUDController controller) {
        this.controller = controller;
        this.successIcon = new Image(getClass().getResourceAsStream("/icons/success.png"));
        this.failureIcon = new Image(getClass().getResourceAsStream("/icons/failed.png"));
        this.activeIcon = new Image(getClass().getResourceAsStream("/icons/pause.png"));
    }

    public Stage createHUDStage(String initialUrl) {
        Stage hudStage = new Stage();
        controller.setHudStage(hudStage);

        hudStage.setTitle("Element Inspector");
        hudStage.setAlwaysOnTop(true);

        BorderPane root = new BorderPane();
        root.setCenter(createCenterPanel());
        root.setBottom(createStatusBar());

        Scene scene = new Scene(root, 400, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        hudStage.setScene(scene);

        hudStage.setOnCloseRequest(e -> {
            e.consume();
            controller.getHudEventHandlers().stopInspection();
            hudStage.close();
        });

        positionHUDAndBrowser(hudStage);

        return hudStage;
    }

    private void positionHUDAndBrowser(Stage hudStage) {
        Rectangle2D primaryScreenBounds = Screen.getPrimary().getVisualBounds();
        double screenWidth = primaryScreenBounds.getWidth();
        double screenHeight = primaryScreenBounds.getHeight();

        // Position HUD on the left side - 1/3 of screen width
        double hudWidth = screenWidth / 3;
        hudStage.setX(0);
        hudStage.setY(0);
        hudStage.setWidth(hudWidth);
        hudStage.setHeight(screenHeight);

        // Position browser on the right side - 2/3 of screen width, same height as HUD
        double browserX = hudWidth;
        double browserY = 0;
        double browserWidth = screenWidth - hudWidth; // 2/3 of screen
        double browserHeight = screenHeight; // Full screen height

        // Store browser positioning info for the ElementInspector to apply
        System.setProperty("browser.window.x", String.valueOf((int) browserX));
        System.setProperty("browser.window.y", String.valueOf((int) browserY));
        System.setProperty("browser.window.width", String.valueOf((int) browserWidth));
        System.setProperty("browser.window.height", String.valueOf((int) browserHeight));

        logger.info("HUD positioned: x={}, y={}, width={}, height={}", hudStage.getX(), hudStage.getY(), hudWidth, screenHeight);
        logger.info("Browser will be positioned: x={}, y={}, width={}, height={}", (int) browserX, (int) browserY, (int) browserWidth, (int) browserHeight);
    }

    private VBox createCenterPanel() {
        VBox centerPanel = new VBox();
        centerPanel.getStyleClass().add("padded-container");

        ToolBar controlToolbar = new HUDControlToolbarFactory(controller).create();

        filesSection = new TitledPane();
        filesSection.setText("Files");
        filesSection.setCollapsible(true);
        filesSection.setExpanded(true);
        filesSection.setVisible(false);
        filesSection.setManaged(false);
        controller.setFilesSection(filesSection);

        VBox filesContent = new VBox();
        filesContent.setSpacing(5);

        BiConsumer<String, String> testcaseFileCreator = (dir, name) -> controller.getHudFileManager().createNewTestcaseFile(name);
        SmartFileSelector testcaseFileSelector = new SmartFileSelector("Test Case File", ".utstest", controller.getProjectDirectory(), testcaseFileCreator, "testcase", (oldFile, newFile) -> {
            logger.info("Test case file changed from {} to {}", oldFile, newFile);
            controller.getHudTestStepManager().loadTestCaseIntoMemory(newFile);
        });
        controller.setTestcaseFileSelector(testcaseFileSelector);

        filesContent.getChildren().addAll(testcaseFileSelector);
        filesSection.setContent(filesContent);

        TitledPane capturedElementsSection = new TitledPane();
        capturedElementsSection.setText("Test Steps & Page Objects");
        capturedElementsSection.setCollapsible(true);
        capturedElementsSection.setExpanded(true);

        VBox capturedElementsContent = new VBox();
        Label warningLabel = new Label("Please select a PageObject file to proceed.");
        warningLabel.setStyle("-fx-text-fill: yellow; -fx-background-color: #333; -fx-padding: 5;");

        BiConsumer<String, String> pageObjectFileCreator = (dir, name) -> controller.getHudFileManager().createNewPageObjectFile(name);
        SmartFileSelector pageObjectFileSelector = new SmartFileSelector("Page Object File", ".utpom", controller.getProjectDirectory(), pageObjectFileCreator, "pageobject", (oldFile, newFile) -> {
            logger.info("Page Object file changed from {} to {}", oldFile, newFile);

            if (newFile == null || newFile.isEmpty()) {
                if (!capturedElementsContent.getChildren().contains(warningLabel)) {
                    capturedElementsContent.getChildren().add(0, warningLabel);
                }
            } else {
                capturedElementsContent.getChildren().remove(warningLabel);
            }

            createNewOnPageStep(newFile);
        });
        controller.setPageObjectFileSelector(pageObjectFileSelector);

        TreeView<Object> capturedElementsTree = new TreeView<>();
        capturedElementsTree.setRoot(new TreeItem<>("Test Case"));
        capturedElementsTree.setShowRoot(true);
        capturedElementsTree.setCellFactory(param -> new CustomTreeCell(controller, successIcon, failureIcon, activeIcon));
        capturedElementsTree.setContextMenu(createContextMenu());
        VBox.setVgrow(capturedElementsTree, Priority.ALWAYS);

        controller.setCapturedElementsTree(capturedElementsTree);
        capturedElementsContent.getChildren().add(capturedElementsTree);

        capturedElementsSection.setContent(capturedElementsContent);

        if (pageObjectFileSelector.getSelectedFile() == null || pageObjectFileSelector.getSelectedFile().isEmpty()) {
            capturedElementsContent.getChildren().add(0, warningLabel);
        }

        centerPanel.getChildren().addAll(controlToolbar, filesSection, pageObjectFileSelector, capturedElementsSection);

        VBox panel = new VBox();
        panel.getChildren().addAll(centerPanel);
        VBox.setVgrow(centerPanel, Priority.ALWAYS);
        controller.setCenterPanelContainer(panel);
        return panel;
    }

    private HBox createStatusBar() {
        HBox statusBar = new HBox();
        statusBar.getStyleClass().add("status-bar");
        controller.setStatusLabel(new Label("Ready."));
        statusBar.getChildren().add(controller.getStatusLabel());
        return statusBar;
    }

    private ContextMenu createContextMenu() {
        ContextMenu contextMenu = new ContextMenu();

        MenuItem copyItem = new MenuItem("Copy");
        copyItem.setOnAction(e -> controller.getHudTestStepManager().copyStep());

        MenuItem pasteItem = new MenuItem("Paste");
        pasteItem.setOnAction(e -> controller.getHudTestStepManager().pasteStep());

        MenuItem duplicateItem = new MenuItem("Duplicate");
        duplicateItem.setOnAction(e -> controller.getHudTestStepManager().duplicateStep());

        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(e -> {
            TreeItem<Object> selectedItem = controller.getCapturedElementsTree().getSelectionModel().getSelectedItem();
            if (selectedItem != null && selectedItem.getValue() instanceof TestStep) {
                controller.getHudInlineEditing().showInlineEditingMode((TestStep) selectedItem.getValue(), null);
            }
        });

        MenuItem removeItem = new MenuItem("Remove");
        removeItem.setOnAction(e -> controller.getHudTestStepManager().removeStep());

        MenuItem setActiveItem = new MenuItem("Set Active");
        setActiveItem.setOnAction(e -> {
            TreeItem<Object> selectedItem = controller.getCapturedElementsTree().getSelectionModel().getSelectedItem();
            if (selectedItem != null && selectedItem.getValue() instanceof TestStep) {
                controller.getHudTestStepManager().setActiveStep((TestStep) selectedItem.getValue());
            }
        });

        contextMenu.getItems().addAll(setActiveItem, new SeparatorMenuItem(), copyItem, pasteItem, duplicateItem, new SeparatorMenuItem(), editItem, new SeparatorMenuItem(), removeItem);
        return contextMenu;
    }

    public void updateStatus(String message, boolean isError) {
        if (Platform.isFxApplicationThread()) {
            controller.getStatusLabel().setText(message);
            controller.getStatusLabel().setStyle(isError ? "-fx-text-fill: #cc0000;" : "-fx-text-fill: #006600;");
        } else {
            Platform.runLater(() -> {
                controller.getStatusLabel().setText(message);
                controller.getStatusLabel().setStyle(isError ? "-fx-text-fill: #cc0000;" : "-fx-text-fill: #006600;");
            });
        }
    }

    /**
     * Toggle between Edit and View modes
     * In Edit mode, files section is visible
     * In View mode, files section is hidden
     */
    public void toggleEditViewMode() {
        isEditMode = !isEditMode;
        setEditMode(isEditMode);
    }

    /**
     * Set the HUD to Edit mode (show files section) or View mode (hide files section)
     * @param editMode true for edit mode, false for view mode
     */
    public void setEditMode(boolean editMode) {
        isEditMode = editMode;
        if (filesSection != null) {
            filesSection.setVisible(editMode);
            filesSection.setManaged(editMode);
        }
        logger.info("HUD switched to {} mode", editMode ? "EDIT" : "VIEW");
    }

    /**
     * Check if HUD is in edit mode
     * @return true if in edit mode, false if in view mode
     */
    public boolean isEditMode() {
        return isEditMode;
    }

    private static class CustomTreeCell extends TreeCell<Object> {
        private final InspectorHUDController controller;
        private final ImageView successImageView;
        private final ImageView failureImageView;
        private final ImageView activeImageView;

        public CustomTreeCell(InspectorHUDController controller, Image successIcon, Image failureIcon, Image activeIcon) {
            this.controller = controller;
            this.successImageView = new ImageView(successIcon);
            this.failureImageView = new ImageView(failureIcon);
            this.activeImageView = new ImageView(activeIcon);
            successImageView.setFitHeight(12);
            successImageView.setFitWidth(12);
            failureImageView.setFitHeight(12);
            failureImageView.setFitWidth(12);
            activeImageView.setFitHeight(12);
            activeImageView.setFitWidth(12);
        }

        @Override
        protected void updateItem(Object item, boolean empty) {
            super.updateItem(item, empty);

            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                setStyle("");
                setOnDragDetected(null);
                setOnDragOver(null);
                setOnDragDropped(null);
                setOnDragDone(null);
            } else {
                
                setOnDragDetected(event -> {
                    if (!(getTreeItem().getValue() instanceof TestStep)) return;

                    Dragboard db = startDragAndDrop(TransferMode.MOVE);
                    db.setDragView(snapshot(null, null));
                    ClipboardContent content = new ClipboardContent();
                    content.put(DragAndDropDataFormats.SERIALIZED_MIME_TYPE, getIndex());
                    db.setContent(content);
                    event.consume();
                });

                setOnDragOver(event -> {
                    if (!event.getDragboard().hasContent(DragAndDropDataFormats.SERIALIZED_MIME_TYPE)) return;

                    int draggedIndex = (Integer) event.getDragboard().getContent(DragAndDropDataFormats.SERIALIZED_MIME_TYPE);
                    if (getTreeItem().equals(getTreeView().getTreeItem(draggedIndex))) {
                        event.consume();
                        return;
                    }

                    event.acceptTransferModes(TransferMode.MOVE);
                    final double y = event.getY();
                    final double cellHeight = getHeight();
                    if (y < cellHeight / 3) {
                        setStyle("-fx-border-color: #00e8ff; -fx-border-width: 2 0 0 0;");
                    } else if (y > cellHeight * 2 / 3) {
                        setStyle("-fx-border-color: #00e8ff; -fx-border-width: 0 0 2 0;");
                    } else {
                        setStyle("-fx-background-color: #cceeff;");
                    }
                    event.consume();
                });

                setOnDragDropped(event -> {
                    Dragboard db = event.getDragboard();
                    boolean success = false;
                    if (db.hasContent(DragAndDropDataFormats.SERIALIZED_MIME_TYPE)) {
                        int draggedIndex = (Integer) db.getContent(DragAndDropDataFormats.SERIALIZED_MIME_TYPE);
                        TreeItem<Object> draggedItem = getTreeView().getTreeItem(draggedIndex);
                        
                        controller.getHudTestStepManager().moveStep((TestStep)draggedItem.getValue(), getTreeItem(), event.getY(), getHeight());
                        
                        success = true;
                    }
                    event.setDropCompleted(success);
                    event.consume();
                });

                setOnDragDone(event -> {
                    setStyle("");
                    controller.getHudTestStepManager().refreshTreeView();
                    event.consume();
                });

                // Handle right-click to show context menu WITHOUT selecting the item
                setOnContextMenuRequested(event -> {
                    getTreeView().getContextMenu().show(this, event.getScreenX(), event.getScreenY());
                    event.consume();
                });

                HBox cellBox = new HBox(5);
                Label textLabel = new Label();
                
                if (item instanceof ElementLocator) {
                    ElementLocator locator = (ElementLocator) item;
                    textLabel.setText(locator.getName() + " (" + locator.getType() + ": " + locator.getValue() + ")");
                } else if (item instanceof TestStep) {
                    TestStep step = (TestStep) item;
                    if ("com.seleniumide.core.Connect".equals(step.getApiId())) {
                        textLabel.setText(step.getTitle());
                    } else {
                        textLabel.setText(step.getApiId());
                    }

                    StepStatus status = controller.getHudTestStepManager().getStepStatus(step);
                    if (controller.getHudTestStepManager().getActiveStep() == step) {
                        cellBox.getChildren().add(activeImageView);
                    } else if (status == StepStatus.PASS) {
                        cellBox.getChildren().add(successImageView);
                    } else if (status == StepStatus.FAIL) {
                        cellBox.getChildren().add(failureImageView);
                    }
                } else {
                    textLabel.setText(item.toString());
                }
                
                cellBox.getChildren().add(textLabel);
                setGraphic(cellBox);

                if (getTreeItem().getParent() != null) {
                    String style = "-fx-border-width: 0 0 0 1; -fx-border-color: #cccccc; -fx-padding: 1 0 1 10;";
                    if (getTreeItem() instanceof PageObjectTreeItem) {
                        style += "-fx-font-weight: bold;";
                    }
                    setStyle(style);
                } else {
                    setStyle("");
                }
            }
        }
    }

    /**
     * Create a new OnPage (Connect) step when page object file is changed.
     * This allows all subsequently captured elements to be saved as children of this new OnPage step.
     */
    public void createNewOnPageStep(String pageObjectFile) {
        if (pageObjectFile == null || pageObjectFile.isEmpty()) {
            logger.warn("Page object file is empty, skipping OnPage step creation");
            return;
        }
    
        TestStep targetOnPageStep = null;
    
        // Search for an existing OnPage step that matches the file, including nested steps
        for (TestStep rootStep : controller.getHudTestStepManager().getInMemoryTestCase().getSteps()) {
            if ("com.seleniumide.core.Connect".equals(rootStep.getApiId()) && pageObjectFile.equals(rootStep.getOrCreateParameter("Page Object").getParameterValue().getValue())) {
                targetOnPageStep = rootStep;
                break;
            }
            if (rootStep.getNestedSteps() != null) {
                for (com.seleniumide.model.testcase.NestedSteps nestedSteps : rootStep.getNestedSteps()) {
                    for (TestStep nestedStep : nestedSteps.getSteps()) {
                        if ("com.seleniumide.core.Connect".equals(nestedStep.getApiId()) && pageObjectFile.equals(nestedStep.getOrCreateParameter("Page Object").getParameterValue().getValue())) {
                            targetOnPageStep = nestedStep;
                            break;
                        }
                    }
                    if (targetOnPageStep != null) break;
                }
            }
            if (targetOnPageStep != null) break;
        }
    
        if (targetOnPageStep != null) {
            controller.getHudTestStepManager().setActiveOnPageStep(targetOnPageStep);
            logger.info("Active OnPage step set to existing step for page object: {}", pageObjectFile);
        } else {
            TestStep onPageStep = new TestStep();
            onPageStep.setApiId("com.seleniumide.core.Connect");
            onPageStep.setTitle("On Page - " + new java.io.File(pageObjectFile).getName());
            onPageStep.getOrCreateParameter("Connection Name").getParameterValue().setValue("Default");
            onPageStep.getOrCreateParameter("Page Object").getParameterValue().setValue(pageObjectFile);
    
            controller.getHudTestStepManager().addOrUpdateStep(onPageStep);
            logger.info("Created new OnPage step for page object: {}", pageObjectFile);
    
            controller.getHudTestStepManager().setActiveOnPageStep(onPageStep);
        }
    }

    public static class PageObjectTreeItem extends TreeItem<Object> {
        public PageObjectTreeItem(Object value) {
            super(value);
        }
    }
}