package com.seleniumide.inspector;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * SmartFileSelector provides an intelligent file selection component for the HUD.
 * It allows users to either select from existing files or create new ones.
 * 
 * Features:
 * - Dropdown to choose between [Use Existing] and [Create New]
 * - When "Use Existing" is selected, shows a dropdown of available files (filenames only)
 * - When "Create New" is selected, shows a text field for entering filename
 * - Auto-populates list from project directory
 * - Shows file path hint for where new files will be created
 */
public class SmartFileSelector extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(SmartFileSelector.class);

    private final Label label;
    private final ComboBox<String> modeSelector;
    private final ComboBox<String> existingFilesDropdown;
    private final TextField newFileNameField;
    private final Label filePathHintLabel;
    private final HBox contentBox;
    private final String fileExtension;
    private File projectDirectory; // Made this non-final
    private final String targetSubdirectory;
    private Map<String, String> availableFilesMap; // Changed to Map<FileName, FilePath>
    private final BiConsumer<String, String> fileCreator;
    private final BiConsumer<String, String> onFileChanged; // Callback when file selection changes

    public SmartFileSelector(String labelText, String fileExtension, File projectDirectory, java.util.function.BiConsumer<String, String> fileCreator) {
        this(labelText, fileExtension, projectDirectory, fileCreator, null, null);
    }

    /**
     * Create a smart file selector
     * @param labelText The label to display
     * @param fileExtension The file extension to filter by (e.g., ".utstest", ".utpom")
     * @param projectDirectory The project directory to scan for existing files
     */
    public SmartFileSelector(String labelText, String fileExtension, File projectDirectory) {
        this(labelText, fileExtension, projectDirectory, null);
    }

    /**
     * Create a smart file selector with target subdirectory
     * @param labelText The label to display
     * @param fileExtension The file extension to filter by (e.g., ".utstest", ".utpom")
     * @param projectDirectory The project directory to scan for existing files
     * @param targetSubdirectory The subdirectory where new files will be created (e.g., "testcase", "pageobject")
     */
    public SmartFileSelector(String labelText, String fileExtension, File projectDirectory, java.util.function.BiConsumer<String, String> fileCreator, String targetSubdirectory) {
        this(labelText, fileExtension, projectDirectory, fileCreator, targetSubdirectory, null);
    }

    public SmartFileSelector(String labelText, String fileExtension, File projectDirectory, java.util.function.BiConsumer<String, String> fileCreator, BiConsumer<String, String> onFileChanged) {
        this(labelText, fileExtension, projectDirectory, fileCreator, fileExtension.replace(".", ""), onFileChanged);
    }

    public SmartFileSelector(String labelText, String fileExtension, File projectDirectory, java.util.function.BiConsumer<String, String> fileCreator, String targetSubdirectory, BiConsumer<String, String> onFileChanged) {
        this.fileExtension = fileExtension;
        this.projectDirectory = projectDirectory;
        this.targetSubdirectory = targetSubdirectory != null ? targetSubdirectory : "";
        this.availableFilesMap = new HashMap<>();
        this.fileCreator = fileCreator;
        this.onFileChanged = onFileChanged;

        this.setSpacing(8);
        this.setPadding(new Insets(5, 0, 5, 0));

        // Top row: Label + Mode selector
        label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 11; -fx-text-fill: #333333; -fx-min-width: 100;");

        modeSelector = new ComboBox<>();
        modeSelector.getItems().addAll("Use Existing", "Create New");
        modeSelector.setValue("Use Existing");
        modeSelector.setPrefWidth(120);
        modeSelector.setStyle("-fx-font-size: 10;");

        HBox labelBox = new HBox(8);
        labelBox.setStyle("-fx-spacing: 8; -fx-padding: 0;");
        labelBox.getChildren().addAll(label, modeSelector);
        HBox.setHgrow(labelBox, Priority.ALWAYS);

        // Content box: switches between dropdown and text field
        contentBox = new HBox(8);
        contentBox.setStyle("-fx-spacing: 8; -fx-padding: 0;");
        HBox.setHgrow(contentBox, Priority.ALWAYS);

        // For "Use Existing" mode
        existingFilesDropdown = new ComboBox<>();
        existingFilesDropdown.setPrefWidth(250);
        existingFilesDropdown.setStyle("-fx-font-size: 10; -fx-padding: 5;");
        existingFilesDropdown.setPromptText("Select a " + fileExtension + " file...");
        HBox.setHgrow(existingFilesDropdown, Priority.ALWAYS);
        
        // When file is selected, fire the onFileChanged callback
        existingFilesDropdown.setOnAction(e -> {
            String selectedFileName = existingFilesDropdown.getValue();
            if (selectedFileName != null && onFileChanged != null) {
                String oldFile = null;  // Could track this if needed
                String newFile = availableFilesMap.get(selectedFileName);
                onFileChanged.accept(oldFile, newFile);
            }
        });

        // For "Create New" mode
        newFileNameField = new TextField();
        newFileNameField.setStyle("-fx-font-size: 10; -fx-padding: 5;");
        newFileNameField.setPromptText("Enter filename (without " + fileExtension + ")");
        newFileNameField.setVisible(false);
        newFileNameField.setManaged(false);
        HBox.setHgrow(newFileNameField, Priority.ALWAYS);
        
        Button newButton = new Button("New...");
        newButton.setOnAction(e -> onNewFile());

        // File path hint label
        filePathHintLabel = new Label();
        filePathHintLabel.setStyle("-fx-font-size: 9; -fx-text-fill: #666666; -fx-italic: true;");
        filePathHintLabel.setVisible(false);
        filePathHintLabel.setManaged(false);
        filePathHintLabel.setWrapText(true);

        contentBox.getChildren().addAll(existingFilesDropdown, newFileNameField, newButton);

        // Handle mode switching
        modeSelector.setOnAction(e -> onModeChanged());
        
        // Update path hint when filename changes
        newFileNameField.textProperty().addListener((obs, oldVal, newVal) -> updatePathHint());

        this.getChildren().addAll(labelBox, contentBox, filePathHintLabel);

        // Load available files
        loadAvailableFiles();
    }

    /**
     * Load available files from the project directory
     */
    private void loadAvailableFiles() {
        availableFilesMap.clear();
        if (projectDirectory == null || !projectDirectory.isDirectory()) {
            logger.warn("Project directory not set or invalid: {}", projectDirectory);
            existingFilesDropdown.getItems().clear();
            return;
        }

        loadFilesRecursive(projectDirectory);
        existingFilesDropdown.getItems().setAll(new ArrayList<>(availableFilesMap.keySet()));
    }

    /**
     * Recursively load files from directory
     */
    private void loadFilesRecursive(File dir) {
        if (!dir.isDirectory()) return;

        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                loadFilesRecursive(file);
            } else if (file.getName().endsWith(fileExtension)) {
                availableFilesMap.put(file.getName(), file.getAbsolutePath());
            }
        }
    }

    /**
     * Handle mode switching
     */
    private void onModeChanged() {
        String mode = modeSelector.getValue();
        boolean isUseExisting = "Use Existing".equals(mode);

        existingFilesDropdown.setVisible(isUseExisting);
        existingFilesDropdown.setManaged(isUseExisting);

        newFileNameField.setVisible(!isUseExisting);
        newFileNameField.setManaged(!isUseExisting);
        
        filePathHintLabel.setVisible(!isUseExisting);
        filePathHintLabel.setManaged(!isUseExisting);

        if (isUseExisting) {
            loadAvailableFiles();
        } else {
            newFileNameField.clear();
            newFileNameField.requestFocus();
            updatePathHint();
        }
    }

    private void onNewFile() {
        // For testcase files, show a dialog to collect browser and URL
        if (".utstest".equals(fileExtension) && "testcase".equals(targetSubdirectory)) {
            onNewTestcaseFile();
            return;
        }
        
        // For other file types, use standard file chooser
        onNewFileStandard();
    }

    /**
     * Create a new test case file with optional browser and URL
     */
    private void onNewTestcaseFile() {
        javafx.stage.Stage dialogStage = new javafx.stage.Stage();
        dialogStage.setTitle("New Test Case");
        dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        
        Label nameLabel = new Label("Test Case Name:");
        TextField nameField = new TextField();
        nameField.setPromptText("e.g., LoginTest");
        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);
        
        Label browserLabel = new Label("Browser:");
        ComboBox<String> browserCombo = new ComboBox<>();
        browserCombo.getItems().addAll("Chrome", "Firefox", "Safari", "Edge", "None");
        browserCombo.setValue("Chrome");
        grid.add(browserLabel, 0, 1);
        grid.add(browserCombo, 1, 1);
        
        Label urlLabel = new Label("URL:");
        TextField urlField = new TextField();
        urlField.setPromptText("e.g., https://example.com");
        grid.add(urlLabel, 0, 2);
        grid.add(urlField, 1, 2);
        
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        
        Button createButton = new Button("Create");
        Button cancelButton = new Button("Cancel");
        
        createButton.setOnAction(e -> {
            String testcaseName = nameField.getText().trim();
            if (!testcaseName.isEmpty()) {
                String browser = "None".equals(browserCombo.getValue()) ? null : browserCombo.getValue();
                String url = urlField.getText().trim();
                if (url.isEmpty()) url = null;
                
                // Call the fileCreator with testcase name, browser, and URL
                if (fileCreator != null) {
                    // For now, we'll call the standard method and pass data through a special format
                    // The HUDFileManager will need to handle this
                    String testcaseNameWithData = testcaseName + "|" + (browser != null ? browser : "") + "|" + (url != null ? url : "");
                    fileCreator.accept(null, testcaseNameWithData);
                }
                dialogStage.close();
            }
        });
        
        cancelButton.setOnAction(e -> dialogStage.close());
        buttonBox.getChildren().addAll(createButton, cancelButton);
        
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(10));
        vbox.getChildren().addAll(grid, buttonBox);
        
        javafx.scene.Scene scene = new javafx.scene.Scene(vbox, 400, 250);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    /**
     * Create a new file using standard file chooser
     */
    private void onNewFileStandard() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Create New " + fileExtension + " File");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter(fileExtension + " files", "*" + fileExtension));
        
        File initialDir = projectDirectory;
        if (targetSubdirectory != null && !targetSubdirectory.isEmpty()) {
            File targetDir = new File(projectDirectory, targetSubdirectory);
            if (targetDir.exists() || targetDir.mkdirs()) {
                initialDir = targetDir;
            }
        }
        fileChooser.setInitialDirectory(initialDir);
        
        File file = fileChooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            String newFilePath = file.getAbsolutePath();
            if (!newFilePath.endsWith(fileExtension)) {
                newFilePath += fileExtension;
            }
            
            if (fileCreator != null) {
                fileCreator.accept(null, newFilePath);
                setSelectedFile(newFilePath);
            } else {
                logger.warn("File creator not implemented.");
            }
        }
    }

    /**
     * Update the file path hint label to show where the file will be created
     */
    private void updatePathHint() {
        String filename = newFileNameField.getText().trim();
        if (filename.isEmpty()) {
            filePathHintLabel.setText("");
            return;
        }

        if (!filename.endsWith(fileExtension)) {
            filename += fileExtension;
        }

        File targetDir = projectDirectory;
        if (targetSubdirectory != null && !targetSubdirectory.isEmpty()) {
            targetDir = new File(projectDirectory, targetSubdirectory);
        }

        if(targetDir != null) {
            String fullPath = new File(targetDir, filename).getAbsolutePath();
            filePathHintLabel.setText("→ Will be saved to: " + fullPath);
            filePathHintLabel.setStyle("-fx-font-size: 9; -fx-text-fill: #0066cc; -fx-italic: true;");
        }
    }

    /**
     * Get the current selected or entered file path
     * @return The file path, or null if nothing is selected
     */
    public String getSelectedFile() {
        String mode = modeSelector.getValue();
        if ("Use Existing".equals(mode)) {
            String selectedFileName = existingFilesDropdown.getValue();
            return availableFilesMap.get(selectedFileName); // Return full path from map
        } else {
            String filename = newFileNameField.getText().trim();
            if (filename.isEmpty()) {
                return null;
            }
            // Ensure extension is added
            if (!filename.endsWith(fileExtension)) {
                filename += fileExtension;
            }
            // Return path with target subdirectory
            if (projectDirectory != null) {
                File targetDir = projectDirectory;
                if (targetSubdirectory != null && !targetSubdirectory.isEmpty()) {
                    targetDir = new File(projectDirectory, targetSubdirectory);
                }
                return new File(targetDir, filename).getAbsolutePath();
            }
            return filename;
        }
    }

    /**
     * Get the current mode
     * @return "Use Existing" or "Create New"
     */
    public String getMode() {
        return modeSelector.getValue();
    }

    /**
     * Check if user is creating a new file
     * @return true if "Create New" mode is selected
     */
    public boolean isCreateNewMode() {
        return "Create New".equals(modeSelector.getValue());
    }

    /**
     * Check if user is using an existing file
     * @return true if "Use Existing" mode is selected
     */
    public boolean isUseExistingMode() {
        return "Use Existing".equals(modeSelector.getValue());
    }

    /**
     * Get the filename for create new mode (without extension)
     * @return The filename entered by user
     */
    public String getNewFileName() {
        return newFileNameField.getText().trim();
    }

    public ComboBox<String> getExistingFilesDropdown() {
        return existingFilesDropdown;
    }

    /**
     * Refresh the list of available files
     */
    public void refreshAvailableFiles() {
        loadAvailableFiles();
    }

    /**
     * Set a specific file as selected
     * @param filePath The file path to select
     */
    public void setSelectedFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        // Check if file exists
        File file = new File(filePath);
        if (file.exists()) {
            if (!availableFilesMap.containsValue(filePath)) {
                availableFilesMap.put(file.getName(), filePath);
                existingFilesDropdown.getItems().add(file.getName());
            }
            modeSelector.setValue("Use Existing");
            onModeChanged();
            String oldSelection = existingFilesDropdown.getValue();
            existingFilesDropdown.setValue(file.getName()); // Set the name, not the path
            
            // Fire callback when file is selected
            if (onFileChanged != null && !filePath.equals(oldSelection)) {
                onFileChanged.accept(oldSelection, filePath);
            }
        }
    }

    /**
     * Set the project directory and refresh files
     * @param projectDir The project directory
     */
    public void setProjectDirectory(File projectDir) {
        this.projectDirectory = projectDir;
        refreshAvailableFiles();
    }

    public void addFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }
        File file = new File(filePath);
        if (file.exists() && !availableFilesMap.containsValue(filePath)) {
            availableFilesMap.put(file.getName(), filePath);
            existingFilesDropdown.getItems().add(file.getName());
        }
    }

    /**
     * Get the target subdirectory for new files
     * @return The target subdirectory (e.g., "testcase", "pageobject"), or null if none specified
     */
    public String getTargetSubdirectory() {
        return targetSubdirectory;
    }

    /**
     * Disable the entire component
     */
    public void disableComponent(boolean value) {
        label.setDisable(value);
        modeSelector.setDisable(value);
        existingFilesDropdown.setDisable(value);
        newFileNameField.setDisable(value);
    }
}
