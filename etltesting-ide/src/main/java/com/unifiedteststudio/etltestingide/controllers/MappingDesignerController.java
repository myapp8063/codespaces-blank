package com.unifiedteststudio.etltestingide.controllers;

import com.unifiedteststudio.etltestingide.models.ConnectionDetails;
import com.unifiedteststudio.etltestingide.models.TestCase;
import com.unifiedteststudio.etltestingide.models.TestResult;
import com.unifiedteststudio.etltestingide.models.ValidationRule;
import com.unifiedteststudio.etltestingide.services.ConnectionStorageService;
import com.unifiedteststudio.etltestingide.services.DataSourceReaderService;
import com.unifiedteststudio.etltestingide.services.TestCaseStorageService;
import com.unifiedteststudio.etltestingide.services.TestExecutionService;
import com.unifiedteststudio.etltestingide.ui.RuleBuilderDialogs;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MappingDesignerController {

    // Top section
    @FXML private TextField testCaseNameField;
    @FXML private ComboBox<String> sourceConnectionCombo;
    @FXML private ComboBox<String> targetConnectionCombo;
    @FXML private Button loadConnectionsButton;

    @FXML private TableView<String> sourceColumnsTable;
    @FXML private TableColumn<String, String> sourceColumnName;
    @FXML private TableView<String> targetColumnsTable;
    @FXML private TableColumn<String, String> targetColumnName;

    // Bottom section
    @FXML private ComboBox<String> ruleTypeCombo;
    @FXML private Button addRuleButton;
    @FXML private TableView<ValidationRule> rulesTable;
    @FXML private TableColumn<ValidationRule, String> ruleTypeColumn;
    @FXML private TableColumn<ValidationRule, String> ruleDetailsColumn;
    @FXML private Button saveTestButton;
    @FXML private Button runTestButton;
    
    private ConnectionStorageService connectionService;
    private DataSourceReaderService readerService;
    private TestCaseStorageService testCaseStorageService;
    private TestExecutionService testExecutionService;
    
    private ObservableList<ConnectionDetails> availableConnections;
    private ObservableList<ValidationRule> currentRules = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        this.connectionService = new ConnectionStorageService();
        this.readerService = new DataSourceReaderService();
        this.testCaseStorageService = new TestCaseStorageService();
        this.testExecutionService = new TestExecutionService();

        // Load available connections
        loadAvailableConnections();
        
        // Populate rule type combo box
        ruleTypeCombo.setItems(FXCollections.observableArrayList("Row Count Match", "Column Data Match", "Custom Transformation"));
        ruleTypeCombo.getSelectionModel().selectFirst();

        // Setup rules table
        rulesTable.setItems(currentRules);
        ruleTypeColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRuleType()));
        ruleDetailsColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDetails()));
        
        // Setup column tables
        sourceColumnName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()));
        targetColumnName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()));
    }

    private void loadAvailableConnections() {
        try {
            availableConnections = FXCollections.observableArrayList(connectionService.loadConnections());
            List<String> connectionNames = availableConnections.stream()
                                                               .map(ConnectionDetails::getName)
                                                               .collect(Collectors.toList());
            sourceConnectionCombo.setItems(FXCollections.observableArrayList(connectionNames));
            targetConnectionCombo.setItems(FXCollections.observableArrayList(connectionNames));
        } catch (Exception e) {
            showAlert("Error", "Failed to load saved connections.", Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void onLoadConnections() {
        String sourceName = sourceConnectionCombo.getValue();
        String targetName = targetConnectionCombo.getValue();

        if (sourceName == null || targetName == null) {
            showAlert("Warning", "Please select both a source and a target connection.", Alert.AlertType.WARNING);
            return;
        }

        try {
            ConnectionDetails sourceDetails = findConnectionByName(sourceName);
            ConnectionDetails targetDetails = findConnectionByName(targetName);

            List<String> sourceCols = readerService.getColumns(sourceDetails, null);
            List<String> targetCols = readerService.getColumns(targetDetails, null);

            sourceColumnsTable.setItems(FXCollections.observableArrayList(sourceCols));
            targetColumnsTable.setItems(FXCollections.observableArrayList(targetCols));

        } catch (Exception e) {
            showAlert("Error", "Failed to read schemas for the selected connections.", Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void onAddRule() {
        String ruleType = ruleTypeCombo.getValue();
        if (ruleType == null) {
            showAlert("Warning", "Please select a rule type.", Alert.AlertType.WARNING);
            return;
        }

        Optional<ValidationRule> newRule = RuleBuilderDialogs.showCreateRuleDialog(
            ruleType,
            sourceColumnsTable.getItems(),
            targetColumnsTable.getItems()
        );

        newRule.ifPresent(rule -> currentRules.add(rule));
    }

    @FXML
    private void onSaveTest() {
        String testName = testCaseNameField.getText();
        String sourceConn = sourceConnectionCombo.getValue();
        String targetConn = targetConnectionCombo.getValue();

        if (testName == null || testName.trim().isEmpty() || sourceConn == null || targetConn == null) {
            showAlert("Error", "Test Case Name, Source, and Target connections must be set.", Alert.AlertType.ERROR);
            return;
        }
        
        if (currentRules.isEmpty()){
            showAlert("Error", "A test case must have at least one validation rule.", Alert.AlertType.ERROR);
            return;
        }

        TestCase testCase = new TestCase(testName, sourceConn, targetConn);
        testCase.setRules(new java.util.ArrayList<>(currentRules));

        try {
            List<TestCase> existingTestCases = testCaseStorageService.loadTestCases();
            // Simple logic to avoid duplicates by name
            existingTestCases.removeIf(tc -> tc.getName().equals(testName));
            existingTestCases.add(testCase);
            testCaseStorageService.saveTestCases(existingTestCases);
            showAlert("Success", "Test case saved successfully!", Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            showAlert("Error", "Failed to save the test case.", Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    private void onRunTest() {
        String sourceConn = sourceConnectionCombo.getValue();
        String targetConn = targetConnectionCombo.getValue();

        if (sourceConn == null || targetConn == null) {
            showAlert("Error", "Source and Target connections must be set to run a test.", Alert.AlertType.ERROR);
            return;
        }

        TestCase testCase = new TestCase(testCaseNameField.getText(), sourceConn, targetConn);
        testCase.setRules(new java.util.ArrayList<>(currentRules));

        try {
            List<TestResult> results = testExecutionService.executeTest(testCase);
            showResultsWindow(testCase.getName(), results);
        } catch (Exception e) {
            showAlert("Execution Error", "An error occurred while running the test: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
    
    private ConnectionDetails findConnectionByName(String name) {
        return availableConnections.stream()
                                   .filter(c -> c.getName().equals(name))
                                   .findFirst()
                                   .orElse(null);
    }
    
    private void showResultsWindow(String testCaseName, List<TestResult> results) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TestResultsView.fxml"));
            Parent root = loader.load();

            TestResultsViewController controller = loader.getController();
            controller.setResults(testCaseName, results);

            Stage stage = new Stage();
            stage.setTitle("Test Run Results");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("UI Error", "Failed to load the test results view.", Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
