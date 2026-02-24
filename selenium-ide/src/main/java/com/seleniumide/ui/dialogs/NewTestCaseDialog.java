package com.seleniumide.ui.dialogs;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.io.File;

public class NewTestCaseDialog extends Dialog<String> {

    private TextField testNameField;

    public NewTestCaseDialog(File folder) {
        setTitle("New Test Case");
        setHeaderText("Create a new test case in: " + folder.getName());

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        testNameField = new TextField();
        testNameField.setPromptText("Test Case Name");

        grid.add(new Label("Test Name:"), 0, 0);
        grid.add(testNameField, 1, 0);

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                return testNameField.getText();
            }
            return null;
        });
    }

    public TextField getTestNameField() {
        return testNameField;
    }
}