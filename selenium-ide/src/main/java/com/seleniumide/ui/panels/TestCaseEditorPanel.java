package com.seleniumide.ui.panels;

import com.seleniumide.keyword.KeywordDescriptor;
import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.model.testcase.TestStep;
import jakarta.xml.bind.JAXBException;
import javafx.beans.property.BooleanProperty;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import com.seleniumide.keyword.ParameterDescriptor;
import com.seleniumide.keyword.ParameterType;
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

public class TestCaseEditorPanel extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(TestCaseEditorPanel.class);

    private TreeTableView<TestStep> treeStepsTable;
    private ComboBox<String> testCaseCombo;
    private TabPane tabPane;
    private Tab codeTab;
    private File currentFile;
    private TestCase currentTestCase;
    private TextArea xmlEditorArea;
    private BooleanProperty testFileOpen = new SimpleBooleanProperty(false);
    private GridPane propertiesGrid;
    private TableView<ObservableList<String>> testDataTable;
    private com.seleniumide.model.TestData currentTestData;
    private final KeywordRegistry keywordRegistry;

    public TestCaseEditorPanel(KeywordRegistry keywordRegistry) {
        super(5);
        this.keywordRegistry = keywordRegistry;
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
            if (newTab.getText().equals("Test Data")) {
                loadTestData();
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

        treeStepsTable = createStepsTreeTable();
        VBox.setVgrow(treeStepsTable, javafx.scene.layout.Priority.ALWAYS);
        visualEditor.getChildren().add(treeStepsTable);

        VBox propertiesBox = createPropertiesPanel();
        visualEditor.getChildren().add(propertiesBox);

        return visualEditor;
    }

    private HBox createActionPalette() {
        HBox palette = new HBox(5);
        palette.setPadding(new Insets(5));
        palette.setStyle("-fx-border-color: #d0d0d0; -fx-background-color: #f5f5f5;");

        List<KeywordDescriptor> descriptors = keywordRegistry.getAllKeywordDescriptors();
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

    private TreeTableView<TestStep> createStepsTreeTable() {
        treeStepsTable = new TreeTableView<>();
        treeStepsTable.setPrefHeight(300);
        treeStepsTable.setShowRoot(true);

        TreeTableColumn<TestStep, String> actionCol = new TreeTableColumn<>("Action");
        actionCol.setPrefWidth(300);
        actionCol.setCellValueFactory(param -> new javafx.beans.property.SimpleStringProperty(param.getValue().getValue().getTitle()));

        TreeTableColumn<TestStep, String> targetCol = new TreeTableColumn<>("Target");
        targetCol.setPrefWidth(150);

        TreeTableColumn<TestStep, String> valueCol = new TreeTableColumn<>("Value");
        valueCol.setPrefWidth(150);

        treeStepsTable.getColumns().addAll(actionCol, targetCol, valueCol);

        treeStepsTable.setRoot(new TreeItem<>(new TestStep()));
        
        // Add drag-and-drop functionality
        
        treeStepsTable.setOnDragOver(event -> {
            Dragboard db = event.getDragboard();
            if (db.hasString()) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
                event.consume();
            }
        });
        
        treeStepsTable.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasString() && db.getString().startsWith("new_step:")) {
                String apiId = db.getString().substring("new_step:".length());
                addTestStep(apiId, -1); // Add to the end
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });

        treeStepsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null && newSelection.getValue() != null) {
                populatePropertiesPanel(newSelection.getValue());
            } else {
                clearPropertiesPanel();
            }
        });
        
        treeStepsTable.setRowFactory(tv -> {
            TreeTableRow<TestStep> row = new TreeTableRow<>();

            row.setOnDragDetected(event -> {
                if (!row.isEmpty()) {
                    Dragboard db = row.startDragAndDrop(TransferMode.MOVE);
                    db.setDragView(row.snapshot(null, null));
                    ClipboardContent cc = new ClipboardContent();
                    cc.putString(String.valueOf(row.getIndex()));
                    db.setContent(cc);
                    event.consume();
                }
            });

            row.setOnDragOver(event -> {
                Dragboard db = event.getDragboard();
                if (db.hasString()) {
                    event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
                    event.consume();
                }
            });

            row.setOnDragDropped(event -> {
                Dragboard db = event.getDragboard();
                boolean success = false;
                if (db.hasString()) {
                     if (db.getString().startsWith("new_step:")) {
                        String apiId = db.getString().substring("new_step:".length());
                        int dropIndex = row.isEmpty() ? treeStepsTable.getRoot().getChildren().size() : row.getIndex();
                        addTestStep(apiId, dropIndex);
                        success = true;
                    } else {
                        try {
                            int draggedIndex = Integer.parseInt(db.getString());

                            // Model part
                            TestStep draggedStep = currentTestCase.getSteps().remove(draggedIndex);

                            // UI part
                            TreeItem<TestStep> draggedItem = treeStepsTable.getRoot().getChildren().remove(draggedIndex);

                            int dropIndex = row.isEmpty() ? treeStepsTable.getRoot().getChildren().size() : row.getIndex();

                            // Add to new position in model and UI
                            currentTestCase.getSteps().add(dropIndex, draggedStep);
                            treeStepsTable.getRoot().getChildren().add(dropIndex, draggedItem);

                            success = true;
                            treeStepsTable.getSelectionModel().select(draggedItem);
                            updateXmlView();
                        } catch (NumberFormatException e) {
                            logger.warn("Failed to parse dragged index", e);
                        }
                    }
                }
                event.setDropCompleted(success);
                event.consume();
            });

            return row;
        });

        return treeStepsTable;
    }
    
    private void addTestStep(String apiId, int index) {
        KeywordDescriptor descriptor = keywordRegistry.getKeywordDescriptor(apiId);
        if (descriptor == null) {
            logger.warn("Attempted to add a step for an unknown apiId: {}", apiId);
            return;
        }

        TestStep newStep = new TestStep();
        newStep.setApiId(apiId);
        newStep.setTitle(descriptor.getName());

        TreeItem<TestStep> newItem = new TreeItem<>(newStep);

        if (index < 0 || index >= treeStepsTable.getRoot().getChildren().size()) {
            // Add to the end
            treeStepsTable.getRoot().getChildren().add(newItem);
            currentTestCase.getSteps().add(newStep);
        } else {
            // Insert at a specific index
            treeStepsTable.getRoot().getChildren().add(index, newItem);
            currentTestCase.getSteps().add(index, newStep);
        }

        updateXmlView();
    }
    
    private void populateTree() {
        if (currentTestCase == null || treeStepsTable == null) {
            return;
        }

        TestStep rootStep = new TestStep();
        rootStep.setTitle(currentFile.getName());
        TreeItem<TestStep> rootItem = new TreeItem<>(rootStep);
        treeStepsTable.setRoot(rootItem);

        for (com.seleniumide.model.testcase.TestStep step : currentTestCase.getSteps()) {
            TreeItem<TestStep> stepItem = new TreeItem<>(step);
            rootItem.getChildren().add(stepItem);
            addNestedSteps(stepItem, step);
        }

        rootItem.setExpanded(true);
    }
    
    private void addNestedSteps(TreeItem<TestStep> parentItem, TestStep parentStep) {
        if (parentStep.getNestedSteps() != null) {
            for (com.seleniumide.model.testcase.NestedSteps nested : parentStep.getNestedSteps()) {
                for (TestStep nestedStep : nested.getSteps()) {
                    TreeItem<TestStep> nestedItem = new TreeItem<>(nestedStep);
                    parentItem.getChildren().add(nestedItem);
                    addNestedSteps(nestedItem, nestedStep);
                }
            }
        }
        parentItem.setExpanded(true);
    }

    private VBox createPropertiesPanel() {
        VBox propertiesPanel = new VBox(5);
        propertiesPanel.setPadding(new Insets(5));
        propertiesPanel.setStyle("-fx-border-color: #d0d0d0; -fx-background-color: #f9f9f9;");

        propertiesGrid = new GridPane();
        propertiesGrid.setHgap(10);
        propertiesGrid.setVgap(5);

        propertiesPanel.getChildren().add(propertiesGrid);
        return propertiesPanel;
    }

    private void populatePropertiesPanel(TestStep step) {
        propertiesGrid.getChildren().clear();

        KeywordDescriptor descriptor = keywordRegistry.getKeywordDescriptor(step.getApiId());
        if (descriptor == null) {
            return;
        }

        int rowIndex = 0;
        for (ParameterDescriptor paramDesc : descriptor.getParameters()) {
            Label label = new Label(paramDesc.getName());
            Node editor = createParameterEditor(step, paramDesc);
            propertiesGrid.add(label, 0, rowIndex);
            propertiesGrid.add(editor, 1, rowIndex);
            rowIndex++;
        }
    }

    private Node createParameterEditor(TestStep step, ParameterDescriptor paramDesc) {
        ParameterType type = paramDesc.getType();
        com.seleniumide.model.testcase.Parameter parameter = step.getOrCreateParameter(paramDesc.getName());

        switch (type) {
            case STRING:
            case ELEMENT_LOCATOR:
                TextField textField = new TextField(parameter.getParameterValue().getValue());
                textField.textProperty().addListener((obs, oldVal, newVal) -> {
                    parameter.getParameterValue().setValue(newVal);
                    updateXmlView();
                });
                return textField;
            case BOOLEAN:
                CheckBox checkBox = new CheckBox();
                checkBox.setSelected(Boolean.parseBoolean(parameter.getParameterValue().getValue()));
                checkBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
                    parameter.getParameterValue().setValue(String.valueOf(newVal));
                    updateXmlView();
                });
                return checkBox;
            case INTEGER:
                Spinner<Integer> spinner = new Spinner<>(Integer.MIN_VALUE, Integer.MAX_VALUE, 0);
                spinner.setEditable(true);
                try {
                    spinner.getValueFactory().setValue(Integer.parseInt(parameter.getParameterValue().getValue()));
                } catch (NumberFormatException e) {
                    // ignore and keep default value
                }
                spinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                    parameter.getParameterValue().setValue(String.valueOf(newVal));
                    updateXmlView();
                });
                return spinner;
            default:
                return new Label("Unsupported parameter type: " + type);
        }
    }

    private void clearPropertiesPanel() {
        propertiesGrid.getChildren().clear();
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
        codeEditor.getChildren().addAll(label, xmlEditorArea);
        return codeEditor;
    }

    public void openFile(File file) {
        if (file == null || !file.exists()) return;

        clearTestData();
        if (file.getName().endsWith(".utstest")) {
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
        } else {
             try {
                String content = new String(java.nio.file.Files.readAllBytes(file.toPath()));
                xmlEditorArea.setText(content);
            } catch (IOException e) {
                logger.error("Failed to read file: {}", file.getAbsolutePath(), e);
            }
            currentFile = file;
            testFileOpen.set(false);
            if (tabPane != null && codeTab != null) {
                tabPane.getSelectionModel().select(codeTab);
            }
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
                java.util.List<String> newRow = new java.util.ArrayList<>();
                for (int i = 0; i < currentTestData.getHeaders().size(); i++) {
                    newRow.add("");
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
                    currentTestData.getHeaders().remove(selectedIndex);
                     for (java.util.List<String> row : currentTestData.getRows()) {
                        row.remove(selectedIndex);
                    }
                    populateTestDataView();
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
            column.setCellValueFactory(param ->
                new javafx.beans.property.SimpleStringProperty(param.getValue().get(colIndex))
            );
            testDataTable.getColumns().add(column);
        }

        for (java.util.List<String> rowData : currentTestData.getRows()) {
            testDataTable.getItems().add(javafx.collections.FXCollections.observableArrayList(rowData));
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
}
