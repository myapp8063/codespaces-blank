package com.seleniumide;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ProgressIndicator;
import javafx.stage.Modality;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import com.seleniumide.generator.ProjectScaffolder;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * StartupDialog shows a richer flow: open existing or create new project.
 * For create-new it collects project name and base folder and runs the scaffolder
 * while showing a progress bar and sending log lines to the provided log consumer.
 */
public final class StartupDialog {
    private StartupDialog() {}

    public static void showStartup(Stage owner,
                                   Consumer<File> onCreated,
                                   Runnable onOpen,
                                   Runnable onSkipped,
                                   Consumer<String> logConsumer) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("Welcome to Unified Testing Studio");
        dialog.setHeaderText("What would you like to do?");
        dialog.getDialogPane().setPrefWidth(550);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20, 20, 10, 20));

        Label welcomeLabel = new Label("Welcome to your automated testing assistant!");
        welcomeLabel.setStyle("-fx-font-size: 1.2em; -fx-font-weight: bold;");

        Label infoLabel = new Label("Create a new project to start from scratch, or open an existing one to continue your work.");
        infoLabel.setWrapText(true);

        content.getChildren().addAll(welcomeLabel, infoLabel);

        dialog.getDialogPane().setContent(content);

        ButtonType openBtn = new ButtonType("Open Existing Project");
        ButtonType createBtn = new ButtonType("Create New Project");
        ButtonType skipBtn = new ButtonType("Continue without project", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(createBtn, openBtn, skipBtn);

        // This is a bit of a hack to style buttons, since JavaFX dialogs are tricky
        dialog.getDialogPane().getScene().getWindow().sizeToScene();

        dialog.showAndWait().ifPresent(choice -> {
            if (choice == openBtn) {
                if (onOpen != null) onOpen.run();
            } else if (choice == createBtn) {
                showCreateDialog(owner, onCreated, logConsumer);
            } else if (choice == skipBtn) {
                if (onSkipped != null) onSkipped.run();
            }
        });
    }

    private static void showCreateDialog(Stage owner, Consumer<File> onCreated, Consumer<String> logConsumer) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.initOwner(owner);
        dlg.setTitle("Create New Project");
        dlg.setHeaderText("Create a new Unified Testing Studio project from template");
        ButtonType createBtn = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(createBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField projectName = new TextField();
        projectName.setPromptText("my-new-test-project");
        TextField groupId = new TextField("com.example");
        TextField basePath = new TextField();
        basePath.setPrefWidth(400);
        basePath.setEditable(false);
        Button chooseBtn = new Button("Choose Folder");
        chooseBtn.setOnAction(e -> {
            DirectoryChooser dc = new DirectoryChooser();
            dc.setTitle("Select base folder for new project");
            File sel = dc.showDialog(owner);
            if (sel != null) basePath.setText(sel.getAbsolutePath());
        });

        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(480);
        Label statusLabel = new Label("Ready");

        grid.add(new Label("Project Name:"), 0, 0);
        grid.add(projectName, 1, 0);
        grid.add(new Label("GroupId:"), 0, 1);
        grid.add(groupId, 1, 1);
        grid.add(new Label("Base Folder:"), 0, 2);
        grid.add(basePath, 1, 2);
        grid.add(chooseBtn, 2, 2);
        grid.add(new Label("Progress:"), 0, 3);
        grid.add(progressBar, 1, 3, 2, 1);
        grid.add(statusLabel, 1, 4, 2, 1);

    // place grid into a StackPane so we can show an overlay while scaffolding
    StackPane stack = new StackPane();
    stack.getChildren().add(grid);

    VBox overlay = new VBox(10);
    overlay.setStyle("-fx-background-color: rgba(0,0,0,0.4); -fx-alignment: center; -fx-padding: 20px;");
    ProgressIndicator spinner = new ProgressIndicator();
    Label waiting = new Label("Please wait — scaffolding project...");
    waiting.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
    overlay.getChildren().addAll(spinner, waiting);
    overlay.setVisible(false);
    stack.getChildren().add(overlay);

    dlg.getDialogPane().setContent(stack);
    dlg.initModality(Modality.APPLICATION_MODAL);

        // Disable create until required fields present
        Button createButtonNode = (Button) dlg.getDialogPane().lookupButton(createBtn);
        createButtonNode.setDisable(true);
        projectName.textProperty().addListener((obs, o, n) -> createButtonNode.setDisable(n.trim().isEmpty() || basePath.getText().trim().isEmpty()));

        basePath.textProperty().addListener((obs, o, n) -> createButtonNode.setDisable(n.trim().isEmpty() || projectName.getText().trim().isEmpty()));

        // When the create button is pressed, start the scaffolding task but keep the dialog open
        createButtonNode.addEventFilter(javafx.event.ActionEvent.ACTION, evt -> {
            // Consume the event to prevent the dialog from closing automatically
            evt.consume();
            // build target and tokens
            File targetDir = new File(basePath.getText(), projectName.getText().trim());
            Map<String, String> tokens = new HashMap<>();
            tokens.put("projectName", projectName.getText().trim());
            tokens.put("groupId", groupId.getText().trim());
            tokens.put("artifactId", projectName.getText().trim());
            tokens.put("packageName", groupId.getText().trim());

            // disable inputs while scaffolding and show overlay
            final Button cancelButtonNode = (Button) dlg.getDialogPane().lookupButton(ButtonType.CANCEL);
            if (cancelButtonNode != null) {
                cancelButtonNode.setDisable(true);
            }
            projectName.setDisable(true);
            groupId.setDisable(true);
            chooseBtn.setDisable(true);
            createButtonNode.setDisable(true);
            overlay.setVisible(true);

            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    updateMessage("Creating project: " + targetDir.getAbsolutePath());
                    if (logConsumer != null) logConsumer.accept("[INFO ] Creating project: " + targetDir.getAbsolutePath());
                    // Use default template
                    ProjectScaffolder.createProjectFromTemplate("templates/hybrid-template", targetDir, tokens);
                    updateMessage("Scaffold complete");
                    if (logConsumer != null) logConsumer.accept("[INFO ] Scaffold complete: " + targetDir.getAbsolutePath());
                    return null;
                }

                @Override
                protected void succeeded() {
                    super.succeeded();
                    progressBar.progressProperty().unbind();
                    statusLabel.textProperty().unbind();
                    progressBar.setProgress(1.0);
                    statusLabel.setText("Completed");
                    if (onCreated != null) {
                        Platform.runLater(() -> onCreated.accept(targetDir));
                    }
                    Platform.runLater(() -> dlg.close());
                }

                @Override
                protected void failed() {
                    super.failed();
                    String msg = getException() != null ? getException().getMessage() : "Unknown error";
                    statusLabel.setText("Failed: " + msg);
                    if (logConsumer != null) logConsumer.accept("[ERROR] Scaffold failed: " + msg);
                    // re-enable inputs to allow retry and hide overlay
                    Platform.runLater(() -> {
                        projectName.setDisable(false);
                        groupId.setDisable(false);
                        chooseBtn.setDisable(false);
                        createButtonNode.setDisable(false);
                        if (cancelButtonNode != null) {
                            cancelButtonNode.setDisable(false);
                        }
                        overlay.setVisible(false);
                    });
                }
            };

            progressBar.progressProperty().bind(task.progressProperty());
            statusLabel.textProperty().bind(task.messageProperty());

            Thread t = new Thread(task, "ScaffoldTask");
            t.setDaemon(true);
            t.start();
        });

        // show non-blocking so the progress UI remains visible while the background task runs
        dlg.show();
    }
}
