package com.seleniumide.ui.panels;

import com.seleniumide.model.pom.PageObjectManager;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;
import java.io.IOException;

public class PageObjectPanel extends VBox {

    private static final Logger logger = LoggerFactory.getLogger(PageObjectPanel.class);

    private File currentFile;
    private TextArea editorArea;

    public PageObjectPanel() {
        super(10);
        setPadding(new Insets(10));
        initializeComponents();
        logger.debug("PageObjectPanel initialized");
    }

    private void initializeComponents() {
        editorArea = new TextArea();
        VBox.setVgrow(editorArea, javafx.scene.layout.Priority.ALWAYS);

        Button saveButton = new Button("Save");
        saveButton.setOnAction(e -> savePageObject());

        ToolBar toolBar = new ToolBar(saveButton);

        getChildren().addAll(toolBar, editorArea);
    }

    public void loadPageObject(File file) {
        this.currentFile = file;
        try {
            String content = PageObjectManager.readFromFile(file);
            editorArea.setText(content);
            logger.info("Loaded Page Object from {}", file.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Failed to load Page Object from {}", file.getAbsolutePath(), e);
            editorArea.setText("Error loading file: " + e.getMessage());
        }
    }

    public void savePageObject() {
        if (currentFile != null) {
            try {
                PageObjectManager.writeToFile(editorArea.getText(), currentFile);
                logger.info("Saved Page Object to {}", currentFile.getAbsolutePath());
            } catch (IOException e) {
                logger.error("Failed to save Page Object to {}", currentFile.getAbsolutePath(), e);
            }
        }
    }
}