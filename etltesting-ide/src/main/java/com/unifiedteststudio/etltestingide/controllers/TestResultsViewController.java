package com.unifiedteststudio.etltestingide.controllers;

import com.unifiedteststudio.etltestingide.models.TestResult;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TableCell;
import javafx.scene.paint.Color;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TestResultsViewController {

    @FXML private Label testCaseNameLabel;
    @FXML private Label timestampLabel;
    @FXML private Label overallStatusLabel;
    @FXML private Label summaryLabel;
    
    @FXML private TableView<TestResult> resultsTable;
    @FXML private TableColumn<TestResult, String> statusColumn;
    @FXML private TableColumn<TestResult, String> ruleTypeColumn;
    @FXML private TableColumn<TestResult, String> detailsSummaryColumn;

    @FXML private TextArea fullDetailsArea;

    @FXML
    public void initialize() {
        // Add a listener to the table selection
        resultsTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    fullDetailsArea.setText(newValue.getDetails());
                } else {
                    fullDetailsArea.clear();
                }
            });

        // Custom cell factory for the status column to add color
        statusColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus().toString()));
        statusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equals(TestResult.TestStatus.PASS.toString())) {
                        setTextFill(Color.GREEN);
                    } else if (item.equals(TestResult.TestStatus.FAIL.toString())) {
                        setTextFill(Color.RED);
                    } else {
                        setTextFill(Color.ORANGE);
                    }
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        
        ruleTypeColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getRuleType()));
        detailsSummaryColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDetails().split("\n")[0]));
    }

    public void setResults(String testCaseName, List<TestResult> results) {
        // Set summary labels
        testCaseNameLabel.setText("Test Case: " + testCaseName);
        timestampLabel.setText("Timestamp: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        long passCount = results.stream().filter(r -> r.getStatus() == TestResult.TestStatus.PASS).count();
        long failCount = results.stream().filter(r -> r.getStatus() == TestResult.TestStatus.FAIL).count();
        
        if (failCount > 0) {
            overallStatusLabel.setText("Overall Status: FAIL");
            overallStatusLabel.setTextFill(Color.RED);
        } else {
            overallStatusLabel.setText("Overall Status: PASS");
            overallStatusLabel.setTextFill(Color.GREEN);
        }

        summaryLabel.setText(String.format("Summary: %d Passed, %d Failed", passCount, failCount));

        // Populate table
        resultsTable.setItems(FXCollections.observableArrayList(results));
    }
}
