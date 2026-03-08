package com.seleniumide.ui.panels;

import com.seleniumide.keyword.KeywordType;
import com.seleniumide.keyword.KeywordDescriptor;
import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.model.Row;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.model.testcase.TestStep;
import jakarta.xml.bind.JAXBException;
import javafx.beans.property.BooleanProperty;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import com.seleniumide.ui.utils.DragAndDropDataFormats;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.Node;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class TestCaseEditorPanel extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(TestCaseEditorPanel.class);
    private static TestStep clipboardStep;
    private TreeView<Object> stepsTreeView;
    private ComboBox<String> testCaseCombo;
    private TabPane tabPane;
    private Tab codeTab;
    private File currentFile;
    private TestCase currentTestCase;
    private TextArea xmlEditorArea;
    private BooleanProperty testFileOpen = new SimpleBooleanProperty(false);
    private VBox propertiesPanel;
    private TableView<ObservableList<String>> testDataTable;
    private com.seleniumide.model.TestData currentTestData;
    private final KeywordRegistry keywordRegistry;
    private java.io.File projectDir;
    private SplitPane visualEditorSplitPane;

    public TestCaseEditorPanel(KeywordRegistry keywordRegistry, java.io.File projectDir) {
        super(5);
        this.keywordRegistry = keywordRegistry;
        this.projectDir = projectDir;
        setPadding(new Insets(5));
        setStyle("-fx-border-color: #d0d0d0;");
        initializeComponents();
        logger.debug("TestCaseEditorPanel initialized");
    }

    private void initializeComponents() {
        HBox headerBox = createHeader();
        getChildren().add(headerBox);

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.SELECTED_TAB);

        Tab visualTab = new Tab("Visual Editor", createVisualEditor());
        visualTab.setClosable(false);

        codeTab = new Tab("XML Editor", createCodeEditor());
        codeTab.setClosable(false);

        Tab keywordsTab = new Tab("Available Keywords", createKeywordsView());
        keywordsTab.setClosable(false);
        
        Tab testDataTab = new Tab("Test Data", createTestDataEditor());
        testDataTab.setClosable(false);

        tabPane.getTabs().addAll(visualTab, codeTab, testDataTab, keywordsTab);
        
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.getText().equals("Test Data")) {
                loadTestData();
            }
            if (oldTab != null && oldTab.getText().equals("XML Editor")) {
                synchronizeFromXml();
            }
        });
        
        VBox.setVgrow(tabPane, javafx.scene.layout.Priority.ALWAYS);
        getChildren().add(tabPane);
    }

    private HBox createHeader() {
        HBox headerBox = new HBox(10);
        headerBox.setPadding(new Insets(5));
        headerBox.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #d0d0d0; -fx-border-width: 0 0 1 0;");

        Label testCaseLabel = new Label("Test Case:");
        testCaseCombo = new ComboBox<>();
        testCaseCombo.setPrefWidth(250);
        testCaseCombo.setValue("Select a test case...");

        Button newTestBtn = new Button("+ New Test Case");
        newTestBtn.setOnAction(e -> onNewTestCase());

        Button saveBtn = new Button("Save");
        saveBtn.setStyle("-fx-font-weight: bold;");
        saveBtn.setOnAction(e -> onSaveTestCase());

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        headerBox.getChildren().addAll(testCaseLabel, testCaseCombo, newTestBtn, spacer, saveBtn);
        return headerBox;
    }

    private VBox createVisualEditor() {
        VBox visualEditor = new VBox(5);
        visualEditor.setPadding(new Insets(10));

        HBox paletteBox = createActionPalette();
        visualEditor.getChildren().add(paletteBox);

        stepsTreeView = createStepsTreeView();
        propertiesPanel = createPropertiesPanel();
        
        ScrollPane propertiesScrollPane = new ScrollPane(propertiesPanel);
        propertiesScrollPane.setFitToWidth(true);
        propertiesScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        visualEditorSplitPane = new SplitPane(stepsTreeView, propertiesScrollPane);
        visualEditorSplitPane.setDividerPositions(0.4f, 0.6f);
        VBox.setVgrow(visualEditorSplitPane, javafx.scene.layout.Priority.ALWAYS);

        visualEditor.getChildren().add(visualEditorSplitPane);

        return visualEditor;
    }

    private HBox createActionPalette() {
        HBox palette = new HBox(5);
        palette.setPadding(new Insets(5));
        palette.setStyle("-fx-border-color: #d0d0d0; -fx-background-color: #f5f5f5;");

        List<KeywordDescriptor> descriptors = new ArrayList<>(keywordRegistry.getAllKeywordDescriptors());
        
        // Custom sort: "On Page" first, then "Navigate to URL", then the rest alphabetically.
        descriptors.sort((d1, d2) -> {
            if (d1.getType() == KeywordType.PAGE_CONTEXT) return -1;
            if (d2.getType() == KeywordType.PAGE_CONTEXT) return 1;
            if (d1.getApiId().equals("com.seleniumide.core.Navigate")) return -1;
            if (d2.getApiId().equals("com.seleniumide.core.Navigate")) return 1;
            return d1.getName().compareTo(d2.getName());
        });

        for (KeywordDescriptor descriptor : descriptors) {
            Button btn = new Button(descriptor.getName());
            btn.setStyle("-fx-font-size: 10px; -fx-padding: 5px 8px;");
            palette.getChildren().add(btn);

            btn.setOnDragDetected(event -> {
                Dragboard db = btn.startDragAndDrop(TransferMode.COPY);
                ClipboardContent content = new ClipboardContent();
                content.putString("new_step:" + descriptor.getApiId());
                db.setContent(content);
                event.consume();
            });
        }

        return palette;
    }

    @SuppressWarnings("unchecked")
    private TreeView<Object> createStepsTreeView() {
        stepsTreeView = new TreeView<>();
        stepsTreeView.setPrefHeight(300);
        stepsTreeView.setShowRoot(true);

        stepsTreeView.setCellFactory(param -> new TestStepTreeCell());

        stepsTreeView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null && newSelection.getValue() instanceof TestStep) {
                populatePropertiesPanel(newSelection);
            } else {
                clearPropertiesPanel();
            }
        });

        stepsTreeView.setOnDragOver(event -> {
            if (event.getGestureSource() != stepsTreeView && event.getDragboard().hasString() &&
                event.getDragboard().getString().startsWith("new_step:")) {
                
                // Find the cell being dragged over
                Node targetNode = event.getPickResult().getIntersectedNode();
                TreeCell<Object> cell = null;
                while (targetNode != null) {
                    if (targetNode instanceof TreeCell) {
                        cell = (TreeCell<Object>) targetNode;
                        break;
                    }
                    targetNode = targetNode.getParent();
                }

                if (cell != null) {
                    event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
                }
            }
            event.consume();
        });

        stepsTreeView.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasString() && db.getString().startsWith("new_step:")) {
                String apiId = db.getString().substring("new_step:".length());
                
                // Find drop target cell
                Node targetNode = event.getPickResult().getIntersectedNode();
                TreeCell<Object> cell = null;
                while (targetNode != null) {
                    if (targetNode instanceof TreeCell) {
                        cell = (TreeCell<Object>) targetNode;
                        break;
                    }
                    targetNode = targetNode.getParent();
                }

                if (cell != null) {
                    TreeItem<Object> dropTargetItem = cell.getTreeItem();
                    addTestStep(apiId, dropTargetItem);
                    success = true;
                } else {
                     // If dropped in an empty area, add to root
                    addTestStep(apiId, null);
                    success = true;
                }
            }
            event.setDropCompleted(success);
            event.consume();
        });

        return stepsTreeView;
    }
    
    private void addTestStep(String apiId, TreeItem<Object> targetItem) {
        KeywordDescriptor descriptor = keywordRegistry.getKeywordDescriptor(apiId);
        if (descriptor == null) {
            logger.warn("Attempted to add a step for an unknown apiId: {}", apiId);
            return;
        }

        TestStep newStep = new TestStep();
        newStep.setApiId(apiId);
        newStep.setTitle(descriptor.getName());
        TreeItem<Object> newItem = new TreeItem<>(newStep);

        TreeItem<Object> root = stepsTreeView.getRoot();
        if (root == null) {
            root = new TreeItem<>("Test Case");
            stepsTreeView.setRoot(root);
        }

        if (targetItem != null && targetItem.getValue() instanceof TestStep) {
            TestStep targetStep = (TestStep) targetItem.getValue();
            KeywordDescriptor targetDescriptor = keywordRegistry.getKeywordDescriptor(targetStep.getApiId());
            if (targetDescriptor != null && targetDescriptor.getType() == KeywordType.PAGE_CONTEXT) {
                targetItem.getChildren().add(newItem);
                if (targetStep.getNestedSteps().isEmpty()) {
                    targetStep.getNestedSteps().add(new com.seleniumide.model.testcase.NestedSteps());
                }
                targetStep.getNestedSteps().get(0).getSteps().add(newStep);
            } else {
                root.getChildren().add(newItem);
                currentTestCase.getSteps().add(newStep);
            }
        } else {
            root.getChildren().add(newItem);
            currentTestCase.getSteps().add(newStep);
        }

        updateXmlView();
    }
    
    private void populateTree() {
        if (currentTestCase == null || stepsTreeView == null) {
            return;
        }

        TreeItem<Object> rootItem = new TreeItem<>(currentFile.getName());
        stepsTreeView.setRoot(rootItem);

        for (com.seleniumide.model.testcase.TestStep step : currentTestCase.getSteps()) {
            TreeItem<Object> stepItem = new TreeItem<>(step);
            rootItem.getChildren().add(stepItem);
            addNestedSteps(stepItem, step);
        }

        rootItem.setExpanded(true);
    }
    
    private void addNestedSteps(TreeItem<Object> parentItem, TestStep parentStep) {
        if (parentStep.getNestedSteps() != null) {
            for (com.seleniumide.model.testcase.NestedSteps nested : parentStep.getNestedSteps()) {
                for (TestStep nestedStep : nested.getSteps()) {
                    TreeItem<Object> nestedItem = new TreeItem<>(nestedStep);
                    parentItem.getChildren().add(nestedItem);
                    addNestedSteps(nestedItem, nestedStep);
                }
            }
        }
        parentItem.setExpanded(true);
    }

    private class TestStepTreeCell extends TreeCell<Object> {
        private final ContextMenu contextMenu = new ContextMenu();
        private TestStep currentStep;

        public TestStepTreeCell() {
            MenuItem copyItem = new MenuItem("Copy");
            copyItem.setOnAction(e -> copyItem());
            MenuItem pasteItem = new MenuItem("Paste");
            pasteItem.setOnAction(e -> pasteItem());
            MenuItem deleteItem = new MenuItem("Delete");
            deleteItem.setOnAction(e -> deleteItem());
            MenuItem breakpointItem = new MenuItem("Toggle Breakpoint");
            breakpointItem.setOnAction(e -> toggleBreakpoint());
            MenuItem disableItem = new MenuItem("Toggle Disable");
            disableItem.setOnAction(e -> toggleDisable());
            MenuItem renameItem = new MenuItem("Rename");
            renameItem.setOnAction(e -> renameItem());

            contextMenu.getItems().addAll(copyItem, pasteItem, deleteItem, new SeparatorMenuItem(), breakpointItem, disableItem, renameItem);
        }

        @Override
        protected void updateItem(Object item, boolean empty) {
            super.updateItem(item, empty);

            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                setContextMenu(null);
                setOnDragDetected(null);
                setOnDragOver(null);
                setOnDragDropped(null);
                setOnDragDone(null);
                currentStep = null;
            } else {
                if (item instanceof TestStep) {
                    currentStep = (TestStep) item;
                    
                    // Drag and Drop handlers
                    setOnDragDetected(event -> {
                        if (currentStep == null) return;
                        Dragboard db = startDragAndDrop(TransferMode.MOVE);
                        db.setDragView(snapshot(null, null));
                        ClipboardContent content = new ClipboardContent();
                        content.put(DragAndDropDataFormats.SERIALIZED_MIME_TYPE, getIndex());
                        db.setContent(content);
                        event.consume();
                    });

                    setOnDragOver(event -> {
                        if (!event.getDragboard().hasContent(DragAndDropDataFormats.SERIALIZED_MIME_TYPE)) return;
                        TreeItem<Object> thisItem = getTreeItem();
                        if (thisItem == null) return;
                        
                        // Can't drop on itself
                        int draggedIndex = (Integer) event.getDragboard().getContent(DragAndDropDataFormats.SERIALIZED_MIME_TYPE);
                        if (getTreeItem().equals(getTreeView().getTreeItem(draggedIndex))) {
                            event.consume();
                            return;
                        }

                        event.acceptTransferModes(TransferMode.MOVE);
                        
                        // Visual feedback for drop target
                        final double y = event.getY();
                        final double cellHeight = getHeight();
                        if (y < cellHeight / 3) {
                            setStyle("-fx-border-color: #00e8ff; -fx-border-width: 2 0 0 0;"); // Drop above
                        } else if (y > cellHeight * 2 / 3) {
                            setStyle("-fx-border-color: #00e8ff; -fx-border-width: 0 0 2 0;"); // Drop below
                        } else {
                            setStyle("-fx-background-color: #cceeff;"); // Drop onto
                        }
                        event.consume();
                    });

                    setOnDragDropped(event -> {
                        Dragboard db = event.getDragboard();
                        boolean success = false;
                        if (db.hasContent(DragAndDropDataFormats.SERIALIZED_MIME_TYPE)) {
                            int draggedIndex = (Integer) db.getContent(DragAndDropDataFormats.SERIALIZED_MIME_TYPE);
                            TreeItem<Object> draggedItem = getTreeView().getTreeItem(draggedIndex);
                            TestStep draggedStep = (TestStep) draggedItem.getValue();

                            TreeItem<Object> dropTargetItem = getTreeItem();
                            
                            // Remove from old parent
                            TreeItem<Object> oldParentItem = draggedItem.getParent();
                            if (oldParentItem.getValue() instanceof TestStep) {
                                ((TestStep)oldParentItem.getValue()).getNestedSteps().get(0).getSteps().remove(draggedStep);
                            } else {
                                currentTestCase.getSteps().remove(draggedStep);
                            }
                            oldParentItem.getChildren().remove(draggedItem);
                            
                            // Add to new parent/position
                            final double y = event.getY();
                            final double cellHeight = getHeight();
                            TreeItem<Object> parentItem = dropTargetItem.getParent();
                            int targetIndex = parentItem.getChildren().indexOf(dropTargetItem);

                            if (y < cellHeight / 3) { // Drop Above
                                parentItem.getChildren().add(targetIndex, draggedItem);
                            } else if (y > cellHeight * 2 / 3) { // Drop Below
                                parentItem.getChildren().add(targetIndex + 1, draggedItem);
                            } else { // Drop Onto (nesting)
                                dropTargetItem.getChildren().add(draggedItem);
                                if (((TestStep)dropTargetItem.getValue()).getNestedSteps().isEmpty()) {
                                    ((TestStep)dropTargetItem.getValue()).getNestedSteps().add(new com.seleniumide.model.testcase.NestedSteps());
                                }
                                ((TestStep)dropTargetItem.getValue()).getNestedSteps().get(0).getSteps().add(draggedStep);
                            }
                            
                            getTreeView().getSelectionModel().select(draggedItem);
                            success = true;
                        }
                        event.setDropCompleted(success);
                        event.consume();
                    });

                    setOnDragDone(event -> {
                        setStyle(""); // Clear visual feedback
                        updateXmlView();
                        event.consume();
                    });

                    KeywordDescriptor descriptor = keywordRegistry.getKeywordDescriptor(currentStep.getApiId());
                    String text;
                    if (currentStep.getTitle() != null && !currentStep.getTitle().isEmpty()) {
                        text = currentStep.getTitle();
                    } else if (descriptor != null && descriptor.getType() == KeywordType.PAGE_CONTEXT) {
                        String pageObjectName = currentStep.getOrCreateParameter("Page Object").getParameterValue().getValue();
                        text = "On " + (pageObjectName.isEmpty() ? "Page" : pageObjectName);
                    } else {
                        text = "Do Action";
                    }
                    setText(text);

                    if (currentStep.isDisabled()) {
                        setStyle("-fx-font-style: italic; -fx-text-fill: gray;");
                    } else if (currentStep.isBreakpoint()) {
                        setStyle("-fx-font-weight: bold; -fx-text-fill: blue;");
                    }

                    setGraphic(null);
                    setContextMenu(contextMenu);
                } else {
                    setText(item.toString());
                    setGraphic(null);
                    setContextMenu(null);
                    setOnDragDetected(null);
                    setOnDragOver(null);
                    setOnDragDropped(null);
                    setOnDragDone(null);
                    currentStep = null;
                }
            }
        }
        
        private void copyItem() {
            if (currentStep != null) {
                clipboardStep = currentStep;
            }
        }
        
        private void pasteItem() {
            if (clipboardStep != null) {
                // For simplicity, pasting as a root-level step
                addTestStep(clipboardStep.getApiId(), null);
            }
        }
        
        private void deleteItem() {
            if (currentStep != null) {
                TreeItem<Object> itemToRemove = getTreeItem();
                if (itemToRemove != null) {
                    TreeItem<Object> parent = itemToRemove.getParent();
                    if (parent != null) {
                        parent.getChildren().remove(itemToRemove);
                        if (parent.getValue() instanceof TestStep) {
                            ((TestStep) parent.getValue()).getNestedSteps().get(0).getSteps().remove(currentStep);
                        } else {
                            currentTestCase.getSteps().remove(currentStep);
                        }
                        updateXmlView();
                    }
                }
            }
        }

        private void toggleBreakpoint() {
            if (currentStep != null) {
                currentStep.setBreakpoint(!currentStep.isBreakpoint());
                updateItem(currentStep, false);
                updateXmlView();
            }
        }

        private void toggleDisable() {
            if (currentStep != null) {
                currentStep.setDisabled(!currentStep.isDisabled());
                updateItem(currentStep, false);
                updateXmlView();
            }
        }

        private void renameItem() {
            if (currentStep != null) {
                TextInputDialog dialog = new TextInputDialog(currentStep.getTitle());
                dialog.setTitle("Rename Test Step");
                dialog.setHeaderText("Enter a new name for the test step:");
                dialog.setContentText("Name:");
                dialog.showAndWait().ifPresent(name -> {
                    currentStep.setTitle(name);
                    updateItem(currentStep, false);
                    updateXmlView();
                });
            }
        }
    }

    private VBox createPropertiesPanel() {
        VBox panel = new VBox(5);
        panel.setPadding(new Insets(5));
        panel.setStyle("-fx-background-color: #f9f9f9;");
        return panel;
    }

    private void populatePropertiesPanel(TreeItem<Object> selectedItem) {
        propertiesPanel.getChildren().clear();

        if (!(selectedItem.getValue() instanceof TestStep)) {
            return;
        }

        TestStep step = (TestStep) selectedItem.getValue();
        KeywordDescriptor descriptor = keywordRegistry.getKeywordDescriptor(step.getApiId());
        if (descriptor == null) {
            return;
        }

        // Use specialized builders for specific step types
        if ("com.seleniumide.core.Launch".equals(step.getApiId())) {
            StepPropertiesBuilder builder = new StepPropertiesBuilder(step, projectDir);
            propertiesPanel.getChildren().add(builder.buildLaunchStepUI());
        } else if ("com.seleniumide.core.Navigate".equals(step.getApiId())) {
            StepPropertiesBuilder builder = new StepPropertiesBuilder(step, projectDir);
            propertiesPanel.getChildren().add(builder.buildNavigateStepUI());
        } else if ("com.seleniumide.core.Connect".equals(step.getApiId())) {
            StepPropertiesBuilder builder = new StepPropertiesBuilder(step, projectDir);
            propertiesPanel.getChildren().add(builder.buildOnPageStepUI());
        } else if (descriptor.getType() == KeywordType.PAGE_CONTEXT) {
            propertiesPanel.getChildren().add(createPageContextEditor(step));
        } else {
            propertiesPanel.getChildren().add(createActionEditor(selectedItem));
        }
    }

    private Node createPageContextEditor(TestStep step) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(5);
        grid.setPadding(new Insets(10));

        grid.add(new Label("Connection Name"), 0, 0);
        grid.add(new TextField(step.getOrCreateParameter("Connection Name").getParameterValue().getValue()), 1, 0);

        grid.add(new Label("Screen Type"), 0, 1);
        grid.add(new ComboBox<>(javafx.collections.FXCollections.observableArrayList("Page Object (Selenium)")), 1, 1);

        grid.add(new Label("Page Object"), 0, 2);
        grid.add(new TextField(step.getOrCreateParameter("Page Object").getParameterValue().getValue()), 1, 2);

        grid.add(new Label("Web Page"), 0, 3);
        grid.add(new TextField(step.getOrCreateParameter("Web Page").getParameterValue().getValue()), 1, 3);
        
        return grid;
    }

    private Node createActionEditor(TreeItem<Object> selectedItem) {
        Accordion accordion = new Accordion();

        // 1. Control Pane
        GridPane controlGrid = new GridPane();
        controlGrid.setHgap(10);
        controlGrid.setVgap(5);
        controlGrid.setPadding(new Insets(10));
        controlGrid.add(new Label("Control Type"), 0, 0);
        controlGrid.add(new ComboBox<>(javafx.collections.FXCollections.observableArrayList("Page Object Button or Field")), 1, 0);
        controlGrid.add(new Label("Screen Section"), 0, 1);
        controlGrid.add(new ComboBox<>(javafx.collections.FXCollections.observableArrayList("<any>")), 1, 1);
        controlGrid.add(new Label("Field"), 0, 2);
        ComboBox<String> fieldComboBox = new ComboBox<>();
        populateFieldComboBox(fieldComboBox, selectedItem);
        controlGrid.add(fieldComboBox, 1, 2);
        TitledPane controlPane = new TitledPane("Control", controlGrid);

        // 2. Interaction Pane
        GridPane interactionGrid = new GridPane();
        interactionGrid.setHgap(10);
        interactionGrid.setVgap(5);
        interactionGrid.setPadding(new Insets(10));
        interactionGrid.add(new Label("Action"), 0, 0);
        ComboBox<String> actionComboBox = new ComboBox<>();
        List<KeywordDescriptor> allKeywords = keywordRegistry.getAllKeywordDescriptors();
        for (KeywordDescriptor descriptor : allKeywords) {
            if (descriptor.getType() == KeywordType.ACTION) {
                actionComboBox.getItems().add(descriptor.getName());
            }
        }
        interactionGrid.add(actionComboBox, 1, 0);
        TitledPane interactionPane = new TitledPane("Interaction", interactionGrid);

        // 3. Wait Pane
        GridPane waitGrid = new GridPane();
        waitGrid.setHgap(10);
        waitGrid.setVgap(5);
        waitGrid.setPadding(new Insets(10));
        waitGrid.add(new Label("Before Wait"), 0, 0);
        waitGrid.add(new ComboBox<>(javafx.collections.FXCollections.observableArrayList("<default>")), 1, 0);
        waitGrid.add(new Label("After Wait"), 0, 1);
        waitGrid.add(new ComboBox<>(javafx.collections.FXCollections.observableArrayList("<default>")), 1, 1);
        waitGrid.add(new Label("Auto Retry"), 0, 2);
        HBox retryBox = new HBox(5, new CheckBox(), new Label("Timeout (seconds)"), new Spinner<Integer>(0, 60, 10));
        waitGrid.add(retryBox, 1, 2);
        TitledPane waitPane = new TitledPane("Wait", waitGrid);

        // 4. Options Pane
        GridPane optionsGrid = new GridPane();
        optionsGrid.setHgap(10);
        optionsGrid.setVgap(5);
        optionsGrid.setPadding(new Insets(10));
        optionsGrid.add(new Label("Screenshot Before"), 0, 0);
        optionsGrid.add(new ComboBox<>(javafx.collections.FXCollections.observableArrayList("No Screenshot", "Full Screen", "Visible Screen")), 1, 0);
        optionsGrid.add(new Label("Screenshot After"), 0, 1);
        optionsGrid.add(new ComboBox<>(javafx.collections.FXCollections.observableArrayList("No Screenshot", "Full Screen", "Visible Screen")), 1, 1);
        TitledPane optionsPane = new TitledPane("Options", optionsGrid);

        accordion.getPanes().addAll(controlPane, interactionPane, waitPane, optionsPane);
        accordion.setExpandedPane(controlPane);
        
        return accordion;
    }

    private void populateFieldComboBox(ComboBox<String> comboBox, TreeItem<Object> currentItem) {
        if (currentItem == null || projectDir == null) return;
    
        TreeItem<Object> parent = currentItem.getParent();
        while (parent != null) {
            if (parent.getValue() instanceof TestStep) {
                TestStep parentStep = (TestStep) parent.getValue();
                if ("com.seleniumide.core.Connect".equals(parentStep.getApiId())) {
                    String pageObjectFileName = parentStep.getOrCreateParameter("Page Object").getParameterValue().getValue();
                    if (pageObjectFileName != null && !pageObjectFileName.isEmpty()) {
                        try {
                            File pageObjectFile = findFileRecursively(projectDir, pageObjectFileName);
                            if (pageObjectFile != null) {
                                com.seleniumide.model.pom.PageObject po = com.seleniumide.model.pom.PageObjectManager.loadPageObject(pageObjectFile);
                                if (po != null) {
                                    po.getLocators().forEach(locator -> comboBox.getItems().add(locator.getName()));
                                }
                            }
                        } catch (Exception e) {
                            logger.error("Failed to load page object for field combo box", e);
                        }
                    }
                    break;
                }
            }
            parent = parent.getParent();
        }
    }
    
    private File findFileRecursively(File dir, String fileName) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    File found = findFileRecursively(file, fileName);
                    if (found != null) {
                        return found;
                    }
                } else if (file.getName().equals(fileName)) {
                    return file;
                }
            }
        }
        return null;
    }

    private void clearPropertiesPanel() {
        propertiesPanel.getChildren().clear();
    }

    private VBox createCodeEditor() {
        VBox codeEditor = new VBox(5);
        codeEditor.setPadding(new Insets(10));

        Label label = new Label("Source XML");
        label.setStyle("-fx-font-weight: bold;");

        xmlEditorArea = new TextArea();
        xmlEditorArea.setWrapText(false);
        xmlEditorArea.setStyle("-fx-font-family: 'Courier New', 'Monospace'; -fx-font-size: 11;");
        xmlEditorArea.setEditable(true);

        VBox.setVgrow(xmlEditorArea, javafx.scene.layout.Priority.ALWAYS);

        Button syncButton = new Button("Synchronize Visual Editor");
        syncButton.setOnAction(e -> synchronizeFromXml());
        HBox buttonBar = new HBox(syncButton);
        buttonBar.setPadding(new Insets(5, 0, 0, 0));

        codeEditor.getChildren().addAll(label, xmlEditorArea, buttonBar);
        return codeEditor;
    }

    public void openFile(File file) {
        if (file == null || !file.exists() || !file.getName().endsWith(".utstest")) {
            logger.warn("Attempted to open a non-testcase file in TestCaseEditorPanel: {}", file != null ? file.getName() : "null");
            return;
        }
    
        clearTestData();
        try {
            currentTestCase = TestModelManager.loadFromFile(file);
            currentFile = file;
            testFileOpen.set(true);
            
            populateTree();
            updateXmlView();
            loadTestData();
            
            logger.info("Opened test case: {}", file.getAbsolutePath());
        } catch (JAXBException e) {
            logger.error("Failed to load test case file: {}", file.getAbsolutePath(), e);
            currentTestCase = null;
            currentFile = null;
            testFileOpen.set(false);
        }
    }

    private void updateXmlView() {
        if (currentTestCase != null) {
            try {
                xmlEditorArea.setText(TestModelManager.getXml(currentTestCase));
            } catch (JAXBException e) {
                logger.error("Failed to generate XML view", e);
            }
        }
    }

    public File getCurrentOpenFile() {
        return currentFile;
    }

    public BooleanProperty testFileOpenProperty() {
        return testFileOpen;
    }

    private VBox createKeywordsView() {
        VBox keywordsBox = new VBox(5);
        keywordsBox.setPadding(new Insets(10));

        Label label = new Label("Available Keywords/Actions");
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        TextArea keywordsArea = new TextArea();
        keywordsArea.setEditable(false);
        keywordsArea.setWrapText(true);

        StringBuilder sb = new StringBuilder();
        List<KeywordDescriptor> descriptors = keywordRegistry.getAllKeywordDescriptors();
        for (KeywordDescriptor descriptor : descriptors) {
            sb.append(descriptor.getName()).append("\n");
            sb.append("  - ").append(descriptor.getDescription()).append("\n\n");
        }
        keywordsArea.setText(sb.toString());

        VBox.setVgrow(keywordsArea, javafx.scene.layout.Priority.ALWAYS);
        keywordsBox.getChildren().addAll(label, keywordsArea);
        return keywordsBox;
    }
    
    private VBox createTestDataEditor() {
        VBox testDataEditor = new VBox(5);
        testDataEditor.setPadding(new Insets(10));

        Label label = new Label("Test Data");
        label.setStyle("-fx-font-weight: bold;");

        testDataTable = new TableView<>();
        testDataTable.setEditable(true);

        ToolBar toolbar = new ToolBar();
        Button addRowBtn = new Button("Add Row");
        addRowBtn.setOnAction(e -> {
            if (currentTestData != null) {
                Row newRow = new Row();
                for (int i = 0; i < currentTestData.getHeaders().size(); i++) {
                    newRow.getValues().add("");
                }
                currentTestData.getRows().add(newRow);
                populateTestDataView();
            }
        });
        Button addColBtn = new Button("Add Column");
        addColBtn.setOnAction(e -> onAddColumn());
        Button removeRowBtn = new Button("Remove Row");
        removeRowBtn.setOnAction(e -> {
            if (currentTestData != null) {
                int selectedIndex = testDataTable.getSelectionModel().getSelectedIndex();
                if (selectedIndex >= 0) {
                    currentTestData.getRows().remove(selectedIndex);
                    populateTestDataView();
                }
            }
        });
        Button removeColBtn = new Button("Remove Column");
        removeColBtn.setOnAction(e -> {
            if (currentTestData != null) {
                int selectedIndex = testDataTable.getSelectionModel().getSelectedIndex();
                if (selectedIndex >= 0) {
                    if (testDataTable.getColumns().size() > selectedIndex) {
                         currentTestData.getHeaders().remove(selectedIndex);
                         for (com.seleniumide.model.Row row : currentTestData.getRows()) {
                            if (row.getValues().size() > selectedIndex) {
                                row.getValues().remove(selectedIndex);
                            }
                        }
                        populateTestDataView();
                    }
                }
            }
        });
        toolbar.getItems().addAll(addRowBtn, addColBtn, new Separator(), removeRowBtn, removeColBtn);

        VBox.setVgrow(testDataTable, javafx.scene.layout.Priority.ALWAYS);
        testDataEditor.getChildren().addAll(label, toolbar, testDataTable);

        return testDataEditor;
    }
    
    private void loadTestData() {
        if (currentFile == null) {
            clearTestData();
            return;
        }

        String dataFilePath = currentFile.getAbsolutePath().replace(".utstest", ".utdata");
        File dataFile = new File(dataFilePath);

        if (dataFile.exists()) {
            try {
                currentTestData = com.seleniumide.model.TestDataManager.loadFromFile(dataFile);
                populateTestDataView();
            } catch (JAXBException e) {
                logger.error("Failed to load test data file: {}", dataFile.getAbsolutePath(), e);
                clearTestData();
            }
        } else {
            currentTestData = new com.seleniumide.model.TestData();
            populateTestDataView();
        }
    }

    private void populateTestDataView() {
        testDataTable.getColumns().clear();
        testDataTable.getItems().clear();

        if (currentTestData == null) return;

        for (int i = 0; i < currentTestData.getHeaders().size(); i++) {
            final int colIndex = i;
            TableColumn<ObservableList<String>, String> column = new TableColumn<>(currentTestData.getHeaders().get(i));
            column.setCellValueFactory(param -> {
                if (param.getValue() != null && param.getValue().size() > colIndex) {
                    return new javafx.beans.property.SimpleStringProperty(param.getValue().get(colIndex));
                }
                return new javafx.beans.property.SimpleStringProperty("");
            });
            testDataTable.getColumns().add(column);
        }

        for (com.seleniumide.model.Row rowData : currentTestData.getRows()) {
            testDataTable.getItems().add(javafx.collections.FXCollections.observableArrayList(rowData.getValues()));
        }
    }
    
    private void clearTestData() {
        currentTestData = null;
        if(testDataTable != null) {
            testDataTable.getColumns().clear();
            testDataTable.getItems().clear();
        }
    }
    
    private void onAddColumn() {
        if (currentTestData == null) return;

        TextInputDialog dialog = new TextInputDialog("NewColumn");
        dialog.setTitle("Add New Column");
        dialog.setHeaderText("Enter the name for the new column:");
        dialog.setContentText("Column Name:");

        dialog.showAndWait().ifPresent(name -> {
            currentTestData.getHeaders().add(name);
            for(Row row : currentTestData.getRows()){
                row.getValues().add("");
            }
            populateTestDataView();
        });
    }

    private void onNewTestCase() {
        logger.info("New Test Case clicked");
    }

    public void onSaveTestCase() {
        if (currentFile == null) {
            logger.warn("No file currently open to save");
            return;
        }

        if (currentFile.getName().endsWith(".utstest") && currentTestCase != null) {
            try {
                TestModelManager.saveToFile(currentTestCase, currentFile);
                logger.info("Saved test case: {}", currentFile.getAbsolutePath());
                if (currentTestData != null) {
                    String dataFilePath = currentFile.getAbsolutePath().replace(".utstest", ".utdata");
                    com.seleniumide.model.TestDataManager.saveToFile(currentTestData, new File(dataFilePath));
                    logger.info("Saved test data: {}", dataFilePath);
                }
            } catch (JAXBException e) {
                logger.error("Failed to save test case file: {}", currentFile.getAbsolutePath(), e);
            }
        } else {
             try {
                java.nio.file.Files.writeString(currentFile.toPath(), xmlEditorArea.getText());
                logger.info("Saved file: {}", currentFile.getAbsolutePath());
            } catch (IOException e) {
                 logger.error("Failed to save file: {}", currentFile.getAbsolutePath(), e);
            }
        }
    }

    public void setExpanded(boolean expanded) {
        if (expanded) {
            visualEditorSplitPane.setDividerPosition(0, 0.5);
        }
    }

    public void refreshFile() {
        if (currentFile != null && currentFile.exists()) {
            logger.info("Refreshing test case from file: {}", currentFile.getAbsolutePath());
            openFile(currentFile);
        }
    }

    private void synchronizeFromXml() {
        if (xmlEditorArea.getText().isEmpty()) {
            return;
        }
        try {
            TestCase updatedTestCase = TestModelManager.loadFromXmlString(xmlEditorArea.getText());
            currentTestCase = updatedTestCase;
            populateTree();
            logger.info("Visual editor synchronized from XML content.");
        } catch (JAXBException e) {
            logger.error("Failed to synchronize from XML. Invalid XML format.", e);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("XML Sync Error");
            alert.setHeaderText("Could not synchronize from XML.");
            alert.setContentText("The XML content is not well-formed. Please correct it before switching tabs.\nError: " + e.getMessage());
            alert.showAndWait();
        }
    }
}
