package com.seleniumide.ui.panels;

import com.seleniumide.core.preferences.PreferencesManager;
import com.seleniumide.model.TestSuite;
import com.seleniumide.model.TestSuiteManager;
import com.seleniumide.model.pom.PageObjectManager;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.ui.dialogs.NewTestCaseDialog;
import jakarta.xml.bind.JAXBException;
import javafx.scene.control.*;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Project Explorer Panel - Left side navigation
 * Shows project tree, test suites, and test cases
 */
public class ProjectExplorerPanel extends VBox {
    private static final Logger logger = LoggerFactory.getLogger(ProjectExplorerPanel.class);
    
    private TreeView<String> projectTree;
    private TreeItem<String> rootItem;
    private ContextMenu contextMenu;
    private File currentProjectDir;
    private Consumer<File> onFileOpen;
    private BiConsumer<File, String> onScriptTest;
    private Label projectPathLabel;
    private PreferencesManager preferencesManager;

    public ProjectExplorerPanel(PreferencesManager preferencesManager) {
        super(5);
        this.preferencesManager = preferencesManager;
        setStyle("-fx-border-color: #d0d0d0; -fx-padding: 5px;");
        initializeComponents();
        logger.debug("ProjectExplorerPanel initialized");
    }

    /** Clear any displayed projects and show a single project root for the given project directory. */
    public void loadProject(java.io.File projectDir) {
        logger.info("Loading project into explorer: {}", projectDir == null ? "<null>" : projectDir.getAbsolutePath());
        currentProjectDir = projectDir;
        if (projectDir == null) {
            projectPathLabel.setText("No project loaded");
            projectTree.setRoot(null);
            rootItem = null;
            return;
        }

        projectPathLabel.setText(projectDir.getAbsolutePath());

        String name = projectDir.getName();
        TreeItem<String> projectRoot = new TreeItem<>(name);
        projectRoot.setExpanded(true);
        if (projectDir.exists()) {
            populateTree(projectRoot, projectDir);
        }
        rootItem = projectRoot;
        projectTree.setRoot(rootItem);
        projectTree.setShowRoot(true);
    }

    /**
     * Recursively populate tree items from filesystem, handling .utsuite and .utstest files.
     */
    private void populateTree(TreeItem<String> parentItem, File dir) {
        Set<String> suiteFilePaths = preScanForSuiteFiles(dir);

        File[] files = dir.listFiles();
        if (files == null) return;

        for (File f : files) {
            if (suiteFilePaths.contains(f.getAbsolutePath())) {
                continue; // Skip files that are part of a suite
            }

            if (f.getName().endsWith(".utsuite")) {
                try {
                    TestSuite suite = TestSuiteManager.loadFromFile(f);
                    TreeItem<String> suiteItem = new TreeItem<>(f.getName());
                    parentItem.getChildren().add(suiteItem);
                    for (String path : suite.getTestCasePaths()) {
                        File testCaseFile = new File(dir, path);
                        if (testCaseFile.exists()) {
                            suiteItem.getChildren().add(new TreeItem<>(testCaseFile.getName()));
                        }
                    }
                } catch (JAXBException e) {
                    logger.error("Failed to load test suite: {}", f.getAbsolutePath(), e);
                }
            } else if (f.getName().endsWith(".utpom")) {
                parentItem.getChildren().add(new TreeItem<>(f.getName()));
            } else if (f.isDirectory()) {
                TreeItem<String> item = new TreeItem<>(f.getName());
                parentItem.getChildren().add(item);
                populateTree(item, f);
            } else {
                 parentItem.getChildren().add(new TreeItem<>(f.getName()));
            }
        }
    }

    private Set<String> preScanForSuiteFiles(File dir) {
        Set<String> suiteFiles = new HashSet<>();
        File[] files = dir.listFiles();
        if (files == null) return suiteFiles;

        for (File f : files) {
            if (f.getName().endsWith(".utsuite")) {
                try {
                    TestSuite suite = TestSuiteManager.loadFromFile(f);
                    for (String path : suite.getTestCasePaths()) {
                        suiteFiles.add(new File(dir, path).getAbsolutePath());
                    }
                } catch (JAXBException e) {
                    logger.error("Failed to pre-scan test suite: {}", f.getAbsolutePath(), e);
                }
            } else if (f.isDirectory()) {
                suiteFiles.addAll(preScanForSuiteFiles(f));
            }
        }
        return suiteFiles;
    }

    /**
     * Set a callback invoked when a file node is double-clicked in the explorer.
     */
    public void setOnFileOpen(Consumer<File> cb) {
        this.onFileOpen = cb;
    }

    public void setOnScriptTest(BiConsumer<File, String> onScriptTest) {
        this.onScriptTest = onScriptTest;
    }

    /** Remove all projects from the explorer and show only the default root label. */
    public void clearProjects() {
        currentProjectDir = null;
        projectPathLabel.setText("No project loaded");
        projectTree.setRoot(null);
        rootItem = null;
    }

    private void initializeComponents() {
        // Create toolbar
        ToolBar toolbar = createToolbar();
        getChildren().add(toolbar);

    // Project path label (shows current project location)
    projectPathLabel = new Label("No project loaded");
    projectPathLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #666;");
    getChildren().add(projectPathLabel);

    // Create tree view (empty by default)
    rootItem = null;
    projectTree = new TreeView<>();
    projectTree.setShowRoot(false);
    projectTree.setStyle("-fx-font-size: 11px;");
    projectTree.setCellFactory(tv -> new TreeCell<String>() {
        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setText(null);
            } else {
                setText(item);
            }
        }
    });
    projectTree.setPrefWidth(300);
        // Handle double-click to open files
        projectTree.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                TreeItem<String> sel = projectTree.getSelectionModel().getSelectedItem();
                if (sel == null || sel == rootItem || currentProjectDir == null) {
                    return; // Nothing selected, or project root selected, or no project dir
                }

                // Build relative path from the selected node up to the project root.
                java.util.LinkedList<String> parts = new java.util.LinkedList<>();
                TreeItem<String> node = sel;
                while (node != null && node != rootItem) {
                    parts.addFirst(node.getValue());
                    node = node.getParent();
                }

                // If the traversal didn't end at the project root, it's not a file within the project.
                if (node != rootItem) {
                    logger.debug("Selected item is not part of the current project tree.");
                    return;
                }

                String relativePath = String.join(java.io.File.separator, parts);
                java.io.File f = new java.io.File(currentProjectDir, relativePath);

                if (f.exists() && f.isFile()) {
                    if (onFileOpen != null) {
                        onFileOpen.accept(f);
                    }
                }
            }
        });
        
    // Create context menu
        createContextMenu();
        projectTree.setContextMenu(contextMenu);
        
        
        VBox.setVgrow(projectTree, javafx.scene.layout.Priority.ALWAYS);
        getChildren().add(projectTree);
    }

    private ToolBar createToolbar() {
        ToolBar toolbar = new ToolBar();
        
        Button newProjectBtn = new Button("+ New");
        newProjectBtn.setStyle("-fx-font-size: 10px; -fx-padding: 3px 8px;");
        newProjectBtn.setOnAction(e -> onNewProject());
        
        Button openProjectBtn = new Button("Open");
        openProjectBtn.setStyle("-fx-font-size: 10px; -fx-padding: 3px 8px;");
        openProjectBtn.setOnAction(e -> onOpenProject());
        
        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-font-size: 10px; -fx-padding: 3px 8px;");
        deleteBtn.setOnAction(e -> onDeleteProject());
        
        toolbar.getItems().addAll(newProjectBtn, openProjectBtn, new Separator(), deleteBtn);
        return toolbar;
    }

    private void createContextMenu() {
        contextMenu = new ContextMenu();
        
        MenuItem newTestCaseItem = new MenuItem("New Test Case");
        newTestCaseItem.setOnAction(e -> createNewTestCase());

        MenuItem newPageObjectItem = new MenuItem("New Page Object");
        newPageObjectItem.setOnAction(e -> createNewPageObject());

        MenuItem runTests = new MenuItem("Run Tests");
        runTests.setOnAction(e -> logger.info("Run Tests clicked"));
        
        MenuItem editProject = new MenuItem("Edit Project");
        editProject.setOnAction(e -> logger.info("Edit Project clicked"));
        
        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(e -> deleteSelectedFile());
        
        contextMenu.getItems().addAll(newTestCaseItem, newPageObjectItem, new SeparatorMenuItem(), runTests, editProject, new SeparatorMenuItem(), deleteItem);

        projectTree.setOnContextMenuRequested(event -> {
            TreeItem<String> selectedItem = projectTree.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                File selectedFile = getFileFromTreeItem(selectedItem);
                boolean isDirectory = selectedFile != null && selectedFile.isDirectory();
                newTestCaseItem.setDisable(!isDirectory);
                newPageObjectItem.setDisable(!isDirectory);
                deleteItem.setDisable(selectedFile == null);
            } else {
                newTestCaseItem.setDisable(true);
                newPageObjectItem.setDisable(true);
                deleteItem.setDisable(true);
            }
        });
    }


    private void onNewProject() {
        logger.info("New Project action triggered");
    }

    private void onOpenProject() {
        logger.info("Open Project action triggered");
    }

    private void onDeleteProject() {
        logger.info("Delete Project action triggered");
    }

    private void createNewTestCase() {
        TreeItem<String> selectedItem = projectTree.getSelectionModel().getSelectedItem();
        if (selectedItem == null) return;

        File selectedDir = getFileFromTreeItem(selectedItem);
        if (selectedDir == null || !selectedDir.isDirectory()) return;

        NewTestCaseDialog dialog = new NewTestCaseDialog(selectedDir, currentProjectDir, preferencesManager);
        dialog.showAndWait().ifPresent(testName -> {
            if (testName != null && !testName.trim().isEmpty()) {
                String fileName = testName.trim().endsWith(".utstest") ? testName.trim() : testName.trim() + ".utstest";
                File newFile = new File(selectedDir, fileName);

                try {
                    TestCase newTestCase = new TestCase();
                    newTestCase.setTitle(testName);

                    TestStep launchStep = new TestStep();
                    launchStep.setApiId("com.seleniumide.core.Launch");
                    launchStep.getOrCreateParameter("browser").getParameterValue().setValue(dialog.getBrowser());
                    newTestCase.getSteps().add(launchStep);

                    TestStep navigateStep = new TestStep();
                    navigateStep.setApiId("com.seleniumide.core.Navigate");
                    navigateStep.getOrCreateParameter("url").getParameterValue().setValue(dialog.getUrl());
                    newTestCase.getSteps().add(navigateStep);

                    TestModelManager.saveToFile(newTestCase, newFile);

                    logger.info("Created new test case: {}", newFile.getAbsolutePath());
                    loadProject(currentProjectDir); // Refresh tree
                    if (dialog.isLaunchScriptBuilderSelected() && onScriptTest != null) {
                        onScriptTest.accept(newFile, dialog.getUrl());
                    }
                } catch (JAXBException ex) {
                    logger.error("Failed to save new test case file.", ex);
                }
            }
        });
    }

    private void createNewPageObject() {
        TreeItem<String> selectedItem = projectTree.getSelectionModel().getSelectedItem();
        if (selectedItem == null) return;

        File selectedDir = getFileFromTreeItem(selectedItem);
        if (selectedDir == null || !selectedDir.isDirectory()) return;

        TextInputDialog dialog = new TextInputDialog("NewPageObject");
        dialog.setTitle("Create New Page Object");
        dialog.setHeaderText("Enter the name for the new Page Object file.");
        dialog.setContentText("File Name:");
        dialog.showAndWait().ifPresent(fileName -> {
            if (fileName != null && !fileName.trim().isEmpty()) {
                String finalName = fileName.trim().endsWith(".utpom") ? fileName.trim() : fileName.trim() + ".utpom";
                File newFile = new File(selectedDir, finalName);
                 try {
                    String className = com.seleniumide.model.pom.JavaPageObjectGenerator.convertToClassName(fileName.replace(".utpom", ""));
                    String packageName = "com.seleniumide.pageobjects"; // Or determine dynamically
                    PageObjectManager.createPageObjectFile(newFile, className, packageName);
                    logger.info("Created new page object: {}", newFile.getAbsolutePath());
                    loadProject(currentProjectDir); // Refresh tree
                } catch (IOException ex) {
                    logger.error("Failed to save new page object file.", ex);
                }
            }
        });
    }

    private File getFileFromTreeItem(TreeItem<String> item) {
        if (item == null || item == rootItem || currentProjectDir == null) {
            return null;
        }

        java.util.LinkedList<String> parts = new java.util.LinkedList<>();
        TreeItem<String> node = item;
        while (node != null && node != rootItem) {
            parts.addFirst(node.getValue());
            node = node.getParent();
        }

        if (node != rootItem) {
            return null;
        }

        String relativePath = String.join(File.separator, parts);
        return new File(currentProjectDir, relativePath);
    }

    private void deleteSelectedFile() {
        TreeItem<String> selectedItem = projectTree.getSelectionModel().getSelectedItem();
        if (selectedItem == null) return;

        File selectedFile = getFileFromTreeItem(selectedItem);
        if (selectedFile == null) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Are you sure you want to delete this file?");
        alert.setContentText(selectedFile.getAbsolutePath());

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (selectedFile.delete()) {
                    logger.info("Deleted file: {}", selectedFile.getAbsolutePath());
                    loadProject(currentProjectDir); // Refresh tree
                } else {
                    logger.error("Failed to delete file: {}", selectedFile.getAbsolutePath());
                }
            }
        });
    }

    public TreeView<String> getProjectTree() {
        return projectTree;
    }
}
