package com.unifiedteststudio.etltestingide.ui;

import com.unifiedteststudio.etltestingide.models.ColumnDataMatchRule;
import com.unifiedteststudio.etltestingide.models.CustomTransformationRule;
import com.unifiedteststudio.etltestingide.models.RowCountMatchRule;
import com.unifiedteststudio.etltestingide.models.ValidationRule;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.util.Optional;

public class RuleBuilderDialogs {

    public static Optional<ValidationRule> showCreateRuleDialog(String ruleType, ObservableList<String> sourceCols, ObservableList<String> targetCols) {
        if ("Row Count Match".equals(ruleType)) {
            return Optional.of(new RowCountMatchRule());
        } else if ("Column Data Match".equals(ruleType)) {
            return showColumnDataMatchDialog(sourceCols, targetCols);
        } else if ("Custom Transformation".equals(ruleType)) {
            return showCustomTransformationDialog(targetCols);
        }
        return Optional.empty();
    }

    private static Optional<ValidationRule> showColumnDataMatchDialog(ObservableList<String> sourceCols, ObservableList<String> targetCols) {
        Dialog<ValidationRule> dialog = new Dialog<>();
        dialog.setTitle("Configure Column Data Match Rule");
        dialog.setHeaderText("Select the source and target columns to match.");

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<String> sourceColumnCombo = new ComboBox<>(sourceCols);
        ComboBox<String> targetColumnCombo = new ComboBox<>(targetCols);

        grid.add(new Label("Source Column:"), 0, 0);
        grid.add(sourceColumnCombo, 1, 0);
        grid.add(new Label("Target Column:"), 0, 1);
        grid.add(targetColumnCombo, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                if (sourceColumnCombo.getValue() == null || targetColumnCombo.getValue() == null) {
                    return null; // Or show an error
                }
                return new ColumnDataMatchRule(sourceColumnCombo.getValue(), targetColumnCombo.getValue());
            }
            return null;
        });

        return dialog.showAndWait();
    }
    
    private static Optional<ValidationRule> showCustomTransformationDialog(ObservableList<String> targetCols) {
        Dialog<ValidationRule> dialog = new Dialog<>();
        dialog.setTitle("Configure Custom Transformation Rule");
        dialog.setHeaderText("Define the transformation logic and select the target column.");

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField transformationField = new TextField();
        transformationField.setPromptText("e.g., concat(columnA, ' ', columnB)");
        ComboBox<String> targetColumnCombo = new ComboBox<>(targetCols);

        grid.add(new Label("Source Transformation:"), 0, 0);
        grid.add(transformationField, 1, 0);
        grid.add(new Label("Target Column:"), 0, 1);
        grid.add(targetColumnCombo, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                if (transformationField.getText().trim().isEmpty() || targetColumnCombo.getValue() == null) {
                    return null; // Or show an error
                }
                return new CustomTransformationRule(transformationField.getText(), targetColumnCombo.getValue());
            }
            return null;
        });

        return dialog.showAndWait();
    }
}
