package com.seleniumide.ui.dialogs;

import com.seleniumide.reporting.PdfReportGenerator;
import com.seleniumide.runner.TestExecutionReport;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.DirectoryChooser;

import java.io.File;

public class ExportReportDialog extends Dialog<Void> {

    public ExportReportDialog(TestExecutionReport report) {
        setTitle("Export Report to PDF");
        setHeaderText("Choose a file name and location for the PDF report.");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField fileNameField = new TextField("TestReport");
        TextField folderField = new TextField(System.getProperty("user.home"));
        Button browseButton = new Button("Browse...");

        browseButton.setOnAction(e -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            File selectedDirectory = directoryChooser.showDialog(getOwner());
            if (selectedDirectory != null) {
                folderField.setText(selectedDirectory.getAbsolutePath());
            }
        });

        grid.add(new Label("File Name:"), 0, 0);
        grid.add(fileNameField, 1, 0);
        grid.add(new Label("Folder:"), 0, 1);
        grid.add(new HBox(5, folderField, browseButton), 1, 1);

        getDialogPane().setContent(grid);

        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        final Button okButton = (Button) getDialogPane().lookupButton(ButtonType.OK);
        okButton.setText("Export");
        okButton.disableProperty().bind(
                fileNameField.textProperty().isEmpty().or(
                        folderField.textProperty().isEmpty()
                )
        );

        setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                String fileName = fileNameField.getText();
                if (!fileName.toLowerCase().endsWith(".pdf")) {
                    fileName += ".pdf";
                }
                File outputFile = new File(folderField.getText(), fileName);
                PdfReportGenerator generator = new PdfReportGenerator();
                boolean success = generator.generate(outputFile, report);

                Platform.runLater(() -> {
                    Alert feedback = new Alert(Alert.AlertType.INFORMATION);
                    if (success) {
                        feedback.setTitle("Export Successful");
                        feedback.setHeaderText("Report generated successfully.");
                        feedback.setContentText("The report has been saved to:\n" + outputFile.getAbsolutePath());
                    } else {
                        feedback.setAlertType(Alert.AlertType.ERROR);
                        feedback.setTitle("Export Failed");
                        feedback.setHeaderText("Report generation failed.");
                        feedback.setContentText("Please check the application logs for more details.");
                    }
                    feedback.showAndWait();
                });
            }
            return null;
        });
    }
}