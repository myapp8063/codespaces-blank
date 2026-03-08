package com.seleniumide.inspector;

import com.seleniumide.keyword.KeywordDescriptor;
import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.keyword.ParameterDescriptor;
import com.seleniumide.model.pom.ElementLocator;
import com.seleniumide.model.testcase.Parameter;
import com.seleniumide.model.testcase.TestStep;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ElementEditingPanelInline extends ScrollPane {

    private static final Logger logger = LoggerFactory.getLogger(ElementEditingPanelInline.class);

    private final InspectorHUDController controller;
    private final TestStep testStep;
    private final ElementLocator locator;
    private final HUDSaveAction onSaveCallback;
    private final Consumer<Void> onCancelCallback;
    private final ElementValidator elementValidator;
    private final KeywordRegistry keywordRegistry;
    private final SmartFileSelector pageObjectFileSelector;

    private TextField nameField;
    private ComboBox<String> locatorTypeCombo;
    private TextField locatorValueField;
    private Label validationLabel;
    private Label pageObjectWarningLabel;
    private ComboBox<String> actionTypeCombo;
    private Label actionWarningLabel;
    private VBox actionParametersPanel;
    private ComboBox<Integer> waitBeforeCombo;
    private ComboBox<Integer> waitAfterCombo;
    private ComboBox<String> screenshotCombo;

    public ElementEditingPanelInline(InspectorHUDController controller, TestStep testStep, ElementLocator locator, HUDSaveAction onSave, Consumer<Void> onCancel,
                                     ElementValidator validator, KeywordRegistry keywordRegistry,
                                     SmartFileSelector pageObjectFileSelector) {
        this.controller = controller;
        this.testStep = testStep;
        this.locator = locator;
        this.onSaveCallback = onSave;
        this.onCancelCallback = onCancel;
        this.elementValidator = validator;
        this.keywordRegistry = keywordRegistry;
        this.pageObjectFileSelector = pageObjectFileSelector;

        setFitToWidth(true);
        setStyle("-fx-padding: 0;");
        buildLayout();
    }

    private void buildLayout() {
        VBox mainContent = new VBox(10);
        mainContent.setPadding(new Insets(15));
        mainContent.setStyle("-fx-border-color: #e0e0e0; -fx-border-width: 1;");

        Label headerLabel = new Label("Edit Test Step");
        headerLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        mainContent.getChildren().add(headerLabel);
        mainContent.getChildren().add(createPageObjectFileSection());
        mainContent.getChildren().add(new Separator());
        mainContent.getChildren().add(createElementDetailsSection());
        mainContent.getChildren().add(new Separator());
        mainContent.getChildren().add(createActionSection());
        mainContent.getChildren().add(new Separator());
        mainContent.getChildren().add(createWaitStrategySection());
        mainContent.getChildren().add(new Separator());
        mainContent.getChildren().add(createScreenshotSection());
        mainContent.getChildren().add(new Separator());
        mainContent.getChildren().add(createButtonBox());
        setContent(mainContent);
        populateFields();
    }

    private VBox createPageObjectFileSection() {
        VBox box = new VBox(8);
        box.setStyle("-fx-border-color: #f0f0f0; -fx-border-width: 1; -fx-padding: 10;");
        Label sectionLabel = new Label("Page Object File");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
        VBox filesContent = new VBox(5);
        if (pageObjectFileSelector != null) {
            filesContent.getChildren().add(pageObjectFileSelector);
            pageObjectFileSelector.getExistingFilesDropdown().valueProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    pageObjectWarningLabel.setVisible(false);
                }
            });
        } else {
            filesContent.getChildren().add(new Label("(Page Object file selection)"));
        }

        pageObjectWarningLabel = new Label("Please select a Page Object file.");
        pageObjectWarningLabel.setStyle("-fx-text-fill: red; -fx-font-size: 11;");
        pageObjectWarningLabel.setVisible(true);

        box.getChildren().addAll(sectionLabel, filesContent, pageObjectWarningLabel);
        return box;
    }

    private VBox createElementDetailsSection() {
        VBox box = new VBox(8);
        box.setStyle("-fx-border-color: #f0f0f0; -fx-border-width: 1; -fx-padding: 10;");
        Label sectionLabel = new Label("Locator Details");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);

        nameField = new TextField();
        nameField.setPromptText("Enter element name");
        GridPane.setHgrow(nameField, Priority.ALWAYS);
        grid.add(new Label("Element Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        locatorTypeCombo = new ComboBox<>();
        if (locator != null && locator.getAllLocators() != null) {
            locatorTypeCombo.getItems().addAll(locator.getAllLocators().keySet());
        }
        locatorTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && locator != null && locator.getAllLocators() != null) {
                locatorValueField.setText(locator.getAllLocators().get(newVal));
            }
            validateLocator();
        });
        grid.add(new Label("Locator Type:"), 0, 1);
        grid.add(locatorTypeCombo, 1, 1);

        locatorValueField = new TextField();
        locatorValueField.setPromptText("Enter locator value");
        locatorValueField.textProperty().addListener((obs, oldVal, newVal) -> validateLocator());
        GridPane.setHgrow(locatorValueField, Priority.ALWAYS);
        grid.add(new Label("Locator Value:"), 0, 2);
        grid.add(locatorValueField, 1, 2);

        validationLabel = new Label();
        validationLabel.setStyle("-fx-font-size: 11; -fx-padding: 5;");
        validationLabel.setWrapText(true);
        grid.add(new Label("Status:"), 0, 3);
        grid.add(validationLabel, 1, 3);

        box.getChildren().addAll(sectionLabel, grid);
        return box;
    }

    private VBox createActionSection() {
        VBox box = new VBox(8);
        box.setStyle("-fx-border-color: #f0f0f0; -fx-border-width: 1; -fx-padding: 10;");
        Label sectionLabel = new Label("Action");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);

        actionTypeCombo = new ComboBox<>();
        actionTypeCombo.getItems().addAll(keywordRegistry.getAllKeywordDescriptors().stream()
                .map(KeywordDescriptor::getName).collect(Collectors.toList()));
        actionTypeCombo.setOnAction(e -> {
            updateActionParametersPanel();
            actionWarningLabel.setVisible(false);
        });
        GridPane.setHgrow(actionTypeCombo, Priority.ALWAYS);
        grid.add(new Label("Action Type:"), 0, 0);
        grid.add(actionTypeCombo, 1, 0);

        actionWarningLabel = new Label("Please select an Action Type.");
        actionWarningLabel.setStyle("-fx-text-fill: red; -fx-font-size: 11;");
        actionWarningLabel.setVisible(true);

        actionParametersPanel = new VBox(8);
        actionParametersPanel.setPadding(new Insets(10, 0, 0, 0));
        box.getChildren().addAll(sectionLabel, grid, actionWarningLabel, new Separator(), actionParametersPanel);
        return box;
    }

    private void updateActionParametersPanel() {
        actionParametersPanel.getChildren().clear();
        String selectedAction = actionTypeCombo.getValue();
        if (selectedAction == null || selectedAction.isEmpty()) return;

        KeywordDescriptor descriptor = keywordRegistry.getKeywordDescriptorByName(selectedAction);
        if (descriptor != null && descriptor.getParameters() != null && !descriptor.getParameters().isEmpty()) {
            Label paramsLabel = new Label("Action Parameters:");
            paramsLabel.setStyle("-fx-font-weight: bold;");
            actionParametersPanel.getChildren().add(paramsLabel);

            GridPane paramGrid = new GridPane();
            paramGrid.setHgap(10);
            paramGrid.setVgap(8);
            paramGrid.setPadding(new Insets(5, 0, 0, 0));

            int row = 0;
            for (ParameterDescriptor paramDesc : descriptor.getParameters()) {
                if (!"target".equalsIgnoreCase(paramDesc.getName())) {
                    Label paramLabel = new Label(paramDesc.getName() + ":");
                    TextField paramField = new TextField();
                    paramField.setPromptText("Enter " + paramDesc.getName());
                    paramField.setUserData(paramDesc.getName());
                    GridPane.setHgrow(paramField, Priority.ALWAYS);
                    paramGrid.add(paramLabel, 0, row);
                    paramGrid.add(paramField, 1, row);
                    row++;
                }
            }
            actionParametersPanel.getChildren().add(paramGrid);
        } else {
            Label noParamsLabel = new Label("No additional parameters for this action.");
            noParamsLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 11;");
            actionParametersPanel.getChildren().add(noParamsLabel);
        }
    }

    private VBox createWaitStrategySection() {
        VBox box = new VBox(8);
        box.setStyle("-fx-border-color: #f0f0f0; -fx-border-width: 1; -fx-padding: 10;");
        Label sectionLabel = new Label("Wait Strategy");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);

        waitBeforeCombo = new ComboBox<>();
        waitBeforeCombo.getItems().addAll(0, 10, 20, 30, 60);
        waitBeforeCombo.setValue(testStep.getWaitBefore());
        GridPane.setHgrow(waitBeforeCombo, Priority.ALWAYS);
        grid.add(new Label("Wait Before (sec):"), 0, 0);
        grid.add(waitBeforeCombo, 1, 0);

        waitAfterCombo = new ComboBox<>();
        waitAfterCombo.getItems().addAll(0, 10, 20, 30, 60);
        waitAfterCombo.setValue(testStep.getWaitAfter());
        GridPane.setHgrow(waitAfterCombo, Priority.ALWAYS);
        grid.add(new Label("Wait After (sec):"), 0, 1);
        grid.add(waitAfterCombo, 1, 1);

        box.getChildren().addAll(sectionLabel, grid);
        return box;
    }

    private VBox createScreenshotSection() {
        VBox box = new VBox(8);
        box.setStyle("-fx-border-color: #f0f0f0; -fx-border-width: 1; -fx-padding: 10;");
        Label sectionLabel = new Label("Screenshot Options");
        sectionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);

        screenshotCombo = new ComboBox<>();
        screenshotCombo.getItems().addAll("None", "Visible", "Full Page");
        screenshotCombo.setValue(testStep.getScreenshot() != null ? testStep.getScreenshot() : "None");
        GridPane.setHgrow(screenshotCombo, Priority.ALWAYS);
        grid.add(new Label("Screenshot:"), 0, 0);
        grid.add(screenshotCombo, 1, 0);

        box.getChildren().addAll(sectionLabel, grid);
        return box;
    }

    private void populateFields() {
        if (locator != null) {
            nameField.setText(locator.getName());
            if (locator.getAllLocators() != null && !locator.getAllLocators().isEmpty()) {
                locatorTypeCombo.setValue(locator.getType());
                locatorValueField.setText(locator.getValue());
            }
        } else {
            Parameter targetParam = testStep.getOrCreateParameter("target");
            if (targetParam != null && targetParam.getParameterValue() != null) {
                String fullLocator = targetParam.getParameterValue().getValue();
                if (fullLocator != null && fullLocator.contains("=")) {
                    String[] parts = fullLocator.split("=", 2);
                    locatorTypeCombo.setValue(parts[0]);
                    locatorValueField.setText(parts[1]);
                }
            }
        }

        KeywordDescriptor descriptor = keywordRegistry.getKeywordDescriptor(testStep.getApiId());
        if (descriptor != null) {
            actionTypeCombo.setValue(descriptor.getName());
            updateActionParametersPanel();
        }
        if (testStep.getTitle() != null && !testStep.getTitle().isEmpty()) {
            nameField.setText(testStep.getTitle());
        }
    }

    private void validateLocator() {
        if (elementValidator == null) return;
        String locatorType = locatorTypeCombo.getValue();
        String locatorValue = locatorValueField.getText();
        if (locatorValue == null || locatorValue.isEmpty()) {
            validationLabel.setText("");
            return;
        }
        ElementValidator.ValidationResult result = elementValidator.validateLocator(locatorType, locatorValue);
        validationLabel.setText(result.getMessage());
        validationLabel.setStyle("-fx-text-fill: " + result.getStatusColor() + "; -fx-font-weight: bold;");
    }

    private HBox createButtonBox() {
        HBox box = new HBox(10);
        box.setStyle("-fx-alignment: center-right; -fx-padding: 10,0,0,0;");
        box.setPadding(new Insets(10, 0, 0, 0));

        Button saveAndExecuteButton = new Button("Save & Execute");
        saveAndExecuteButton.setStyle("-fx-padding: 8,20,8,20;");
        saveAndExecuteButton.setOnAction(evt -> saveStep("save_and_execute"));

        Button saveButton = new Button("Save");
        saveButton.setStyle("-fx-padding: 8,20,8,20;");
        saveButton.setOnAction(evt -> saveStep("save_and_close"));

        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-padding: 8,20,8,20;");
        cancelButton.setOnAction(evt -> cancelEdit());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        box.getChildren().addAll(spacer, saveAndExecuteButton, saveButton, cancelButton);
        return box;
    }

    private void saveStep(String nextAction) {
        logger.info("1. saveStep triggered in ElementEditingPanelInline with nextAction: {}", nextAction);

        pageObjectWarningLabel.setVisible(false);
        actionWarningLabel.setVisible(false);

        boolean pageObjectFileSelected = pageObjectFileSelector != null && pageObjectFileSelector.getSelectedFile() != null;
        if (!pageObjectFileSelected) {
            pageObjectWarningLabel.setVisible(true);
            return;
        }

        String selectedAction = actionTypeCombo.getValue();
        if (selectedAction == null || selectedAction.isEmpty()) {
            actionWarningLabel.setVisible(true);
            return;
        }

        testStep.setTitle(nameField.getText());
        String locatorString = locatorTypeCombo.getValue() + "=" + locatorValueField.getText();
        testStep.getOrCreateParameter("target").getParameterValue().setValue(locatorString);

        KeywordDescriptor descriptor = keywordRegistry.getKeywordDescriptorByName(selectedAction);
        if (descriptor != null) {
            testStep.setApiId(descriptor.getApiId());
        }

        if (actionParametersPanel != null) {
            for (javafx.scene.Node node : actionParametersPanel.getChildren()) {
                if (node instanceof GridPane) {
                    GridPane paramGrid = (GridPane) node;
                    for (javafx.scene.Node gridNode : paramGrid.getChildren()) {
                        if (gridNode instanceof TextField) {
                            TextField textField = (TextField) gridNode;
                            Object userData = textField.getUserData();
                            if (userData instanceof String) {
                                String paramName = (String) userData;
                                testStep.getOrCreateParameter(paramName).getParameterValue().setValue(textField.getText());
                            }
                        }
                    }
                }
            }
        }

        if (waitBeforeCombo != null && waitBeforeCombo.getValue() != null) {
            testStep.setWaitBefore(waitBeforeCombo.getValue());
        }

        if (waitAfterCombo != null && waitAfterCombo.getValue() != null) {
            testStep.setWaitAfter(waitAfterCombo.getValue());
        }

        if (screenshotCombo != null && screenshotCombo.getValue() != null) {
            testStep.setScreenshot(screenshotCombo.getValue());
        }

        if ("save_and_execute".equals(nextAction)) {
            logger.info("Executing step on WebDriver from ElementInspector");
            if (controller.getElementInspector() != null && controller.getElementInspector().getDriver() != null) {
                ElementLocator locatorToHighlight = new ElementLocator(nameField.getText(), locatorTypeCombo.getValue(), locatorValueField.getText());

                // Highlight before execution
                controller.getElementInspector().highlightElement(locatorToHighlight);
                try {
                    Thread.sleep(500); // Pause to see highlight
                } catch (InterruptedException ignored) {
                }

                testStep.getOrCreateParameter("target").getParameterValue().setValue(locatorTypeCombo.getValue() + "=" + locatorValueField.getText());
                HUDTestExecutor executor = controller.getHudTestExecutor();
                if (executor != null) {
                    executor.executeSingleStep(testStep, controller.getElementInspector().getDriver());
                }

                // Clear highlight after execution
                try {
                    Thread.sleep(500); // Pause before clearing
                } catch (InterruptedException ignored) {
                }
                controller.getElementInspector().clearHighlights();
            }
        }

        logger.info("[SAVE_STEP] 2. Invoking onSaveCallback in ElementEditingPanelInline.");
        onSaveCallback.onSave(testStep);
    }

    private void cancelEdit() {
        if (onCancelCallback != null) {
            onCancelCallback.accept(null);
        }
    }
}