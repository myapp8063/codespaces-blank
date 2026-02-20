package com.seleniumide.ui.panels;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Test Case Editor Panel - Center main editor area
 * For creating and editing test cases and test steps
 */
public class TestCaseEditorPanel extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(TestCaseEditorPanel.class);
    
    private TextArea editorArea;
    private TableView<TestStepRow> stepsTable;
    private ComboBox<String> testCaseCombo;

    public TestCaseEditorPanel() {
        super(5);
        setPadding(new Insets(5));
        setStyle("-fx-border-color: #d0d0d0;");
        initializeComponents();
        logger.debug("TestCaseEditorPanel initialized");
    }

    private void initializeComponents() {
        // Header - Test case selection
        HBox headerBox = createHeader();
        getChildren().add(headerBox);

        // Create tab pane for different views
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.SELECTED_TAB);

        // Visual Editor Tab
        Tab visualTab = new Tab("Visual Editor", createVisualEditor());
        visualTab.setClosable(false);

        // Code Editor Tab
        Tab codeTab = new Tab("Code Editor", createCodeEditor());
        codeTab.setClosable(false);

        // Keywords Tab
        Tab keywordsTab = new Tab("Available Keywords", createKeywordsView());
        keywordsTab.setClosable(false);

        tabPane.getTabs().addAll(visualTab, codeTab, keywordsTab);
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
        testCaseCombo.getItems().addAll(
            "LoginTest_001",
            "DashboardTest_002",
            "SettingsTest_003"
        );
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

        // Action Palette
        HBox paletteBox = createActionPalette();
        visualEditor.getChildren().add(paletteBox);

        // Steps Table
        stepsTable = createStepsTable();
        VBox.setVgrow(stepsTable, javafx.scene.layout.Priority.ALWAYS);
        visualEditor.getChildren().add(stepsTable);

        // Propoerties Panel
        HBox propertiesBox = createPropertiesPanel();
        visualEditor.getChildren().add(propertiesBox);

        return visualEditor;
    }

    private HBox createActionPalette() {
        HBox palette = new HBox(5);
        palette.setPadding(new Insets(5));
        palette.setStyle("-fx-border-color: #d0d0d0; -fx-background-color: #f5f5f5;");

        String[] actions = {"Click", "Type", "Assert", "Wait", "Select", "Screenshot", "API Call"};
        for (String action : actions) {
            Button btn = new Button(action);
            btn.setStyle("-fx-font-size: 10px; -fx-padding: 5px 8px;");
            btn.setOnAction(e -> onActionSelected(action));
            palette.getChildren().add(btn);
        }

        return palette;
    }

    private TableView<TestStepRow> createStepsTable() {
        TableView<TestStepRow> table = new TableView<>();
        table.setPrefHeight(300);

        TableColumn<TestStepRow, Integer> stepCol = new TableColumn<>("Step");
        stepCol.setPrefWidth(50);
        stepCol.setCellValueFactory(e -> new javafx.beans.property.SimpleObjectProperty<>(e.getValue().getStep()));

        TableColumn<TestStepRow, String> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(100);
        actionCol.setCellValueFactory(e -> new javafx.beans.property.SimpleStringProperty(e.getValue().getAction()));

        TableColumn<TestStepRow, String> targetCol = new TableColumn<>("Target");
        targetCol.setPrefWidth(150);
        targetCol.setCellValueFactory(e -> new javafx.beans.property.SimpleStringProperty(e.getValue().getTarget()));

        TableColumn<TestStepRow, String> valueCol = new TableColumn<>("Value");
        valueCol.setPrefWidth(150);
        valueCol.setCellValueFactory(e -> new javafx.beans.property.SimpleStringProperty(e.getValue().getValue()));

        table.getColumns().addAll(stepCol, actionCol, targetCol, valueCol);

        // Add sample data
        table.getItems().addAll(
            new TestStepRow(1, "Click", "username_field", ""),
            new TestStepRow(2, "Type", "username_field", "testuser"),
            new TestStepRow(3, "Click", "login_btn", ""),
            new TestStepRow(4, "Wait", "dashboard_element", "10")
        );

        return table;
    }

    private HBox createPropertiesPanel() {
        HBox propertiesBox = new HBox(10);
        propertiesBox.setPadding(new Insets(5));
        propertiesBox.setStyle("-fx-border-color: #d0d0d0; -fx-background-color: #f9f9f9;");

        Label descLabel = new Label("Step Description:");
        TextField descField = new TextField();
        descField.setPrefWidth(400);

        Button deleteStepBtn = new Button("Delete Step");
        deleteStepBtn.setOnAction(e -> logger.info("Delete step clicked"));

        Button moveUpBtn = new Button("↑");
        moveUpBtn.setStyle("-fx-font-size: 10px; -fx-padding: 3px 6px;");
        moveUpBtn.setOnAction(e -> logger.info("Move up clicked"));

        Button moveDownBtn = new Button("↓");
        moveDownBtn.setStyle("-fx-font-size: 10px; -fx-padding: 3px 6px;");
        moveDownBtn.setOnAction(e -> logger.info("Move down clicked"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        propertiesBox.getChildren().addAll(descLabel, descField, moveUpBtn, moveDownBtn, deleteStepBtn);
        return propertiesBox;
    }

    private VBox createCodeEditor() {
        VBox codeEditor = new VBox(5);
        codeEditor.setPadding(new Insets(10));

        Label label = new Label("Generated Java Code (Preview)");
        label.setStyle("-fx-font-weight: bold;");

        editorArea = new TextArea();
        editorArea.setWrapText(false);
        editorArea.setStyle("-fx-font-family: 'Courier New', 'Monospace'; -fx-font-size: 11;");
        editorArea.setText("// Generated Java test code will appear here\n" +
                "@Test\n" +
                "public void testLogin() {\n" +
                "    driver.findElement(By.id(\"username\")).sendKeys(\"testuser\");\n" +
                "    driver.findElement(By.id(\"login\")).click();\n" +
                "    WebDriverWait wait = new WebDriverWait(driver, 10);\n" +
                "    wait.until(ExpectedConditions.presenceOfElementLocated(By.id(\"dashboard\")));\n" +
                "    Assert.assertTrue(driver.findElement(By.id(\"dashboard\")).isDisplayed());\n" +
                "}\n");

        VBox.setVgrow(editorArea, javafx.scene.layout.Priority.ALWAYS);
        codeEditor.getChildren().addAll(label, editorArea);
        return codeEditor;
    }

    private VBox createKeywordsView() {
        VBox keywordsBox = new VBox(5);
        keywordsBox.setPadding(new Insets(10));

        Label label = new Label("Available Keywords/Actions");
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        TextArea keywordsArea = new TextArea();
        keywordsArea.setEditable(false);
        keywordsArea.setWrapText(true);
        keywordsArea.setText("Click\n" +
                "  - Clicks on an element\n\n" +
                "Type\n" +
                "  - Types text into a field\n\n" +
                "Assert\n" +
                "  - Verifies element or text presence\n\n" +
                "Wait\n" +
                "  - Waits for element visibility\n\n" +
                "Select\n" +
                "  - Selects option from dropdown\n\n" +
                "Screenshot\n" +
                "  - Captures screenshot\n\n" +
                "API Call\n" +
                "  - Makes REST API request\n");

        VBox.setVgrow(keywordsArea, javafx.scene.layout.Priority.ALWAYS);
        keywordsBox.getChildren().addAll(label, keywordsArea);
        return keywordsBox;
    }

    private void onNewTestCase() {
        logger.info("New Test Case clicked");
    }

    private void onSaveTestCase() {
        logger.info("Save Test Case clicked");
    }

    private void onActionSelected(String action) {
        logger.info("Action selected: {}", action);
    }

    /**
     * Simple data class for table rows
     */
    public static class TestStepRow {
        private final int step;
        private final String action;
        private final String target;
        private final String value;

        public TestStepRow(int step, String action, String target, String value) {
            this.step = step;
            this.action = action;
            this.target = target;
            this.value = value;
        }

        public int getStep() { return step; }
        public String getAction() { return action; }
        public String getTarget() { return target; }
        public String getValue() { return value; }
    }
}
