package com.seleniumide.ui.panels;

import javafx.scene.control.*;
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

    public ProjectExplorerPanel() {
        super(5);
        setStyle("-fx-border-color: #d0d0d0; -fx-padding: 5px;");
        initializeComponents();
        logger.debug("ProjectExplorerPanel initialized");
    }

    private void initializeComponents() {
        // Create toolbar
        ToolBar toolbar = createToolbar();
        getChildren().add(toolbar);

        // Create tree view
        rootItem = new TreeItem<>("Projects");
        rootItem.setExpanded(true);
        projectTree = new TreeView<>(rootItem);
        projectTree.setStyle("-fx-font-size: 11px;");
        projectTree.setPrefWidth(300);
        
        // Create context menu
        createContextMenu();
        projectTree.setContextMenu(contextMenu);
        
        // Add sample project structure
        addSampleProjects();
        
        // Make tree scrollable
        ScrollPane scrollPane = new ScrollPane(projectTree);
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, javafx.scene.layout.Priority.ALWAYS);
        getChildren().add(scrollPane);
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
        
        MenuItem runTests = new MenuItem("Run Tests");
        runTests.setOnAction(e -> logger.info("Run Tests clicked"));
        
        MenuItem editProject = new MenuItem("Edit Project");
        editProject.setOnAction(e -> logger.info("Edit Project clicked"));
        
        MenuItem deleteProject = new MenuItem("Delete");
        deleteProject.setOnAction(e -> logger.info("Delete Project clicked"));
        
        contextMenu.getItems().addAll(runTests, editProject, new SeparatorMenuItem(), deleteProject);
    }

    private void addSampleProjects() {
        TreeItem<String> project1 = new TreeItem<>("TestProject_01");
        project1.getChildren().addAll(
            createTestSuite("Login Tests", 3),
            createTestSuite("Dashboard Tests", 5),
            createTestSuite("Settings Tests", 2)
        );
        
        TreeItem<String> project2 = new TreeItem<>("TestProject_02");
        project2.getChildren().add(createTestSuite("API Tests", 8));
        
        rootItem.getChildren().addAll(project1, project2);
    }

    private TreeItem<String> createTestSuite(String suiteName, int testCount) {
        TreeItem<String> suite = new TreeItem<>(suiteName);
        for (int i = 1; i <= testCount; i++) {
            suite.getChildren().add(new TreeItem<>("Test_" + i));
        }
        return suite;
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

    public TreeView<String> getProjectTree() {
        return projectTree;
    }
}
