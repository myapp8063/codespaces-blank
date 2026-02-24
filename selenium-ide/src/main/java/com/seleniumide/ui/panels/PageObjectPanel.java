package com.seleniumide.ui.panels;

import com.seleniumide.inspector.ElementInspector;
import com.seleniumide.inspector.ElementSelectedCallback;
import com.seleniumide.model.pom.ElementLocator;
import com.seleniumide.model.pom.PageObject;
import com.seleniumide.model.pom.PageObjectManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;

public class PageObjectPanel extends VBox {

    private static final Logger logger = LoggerFactory.getLogger(PageObjectPanel.class);

    private PageObject currentPageObject;
    private File currentFile;

    private TextField nameField;
    private TextField urlField;
    private TableView<ElementLocator> locatorTable;
    private ElementInspector elementInspector;

    public PageObjectPanel() {
        super(10);
        setPadding(new Insets(10));
        initializeComponents();
        logger.debug("PageObjectPanel initialized");
    }

    private void initializeComponents() {
        // Details Pane
        GridPane detailsPane = new GridPane();
        detailsPane.setHgap(10);
        detailsPane.setVgap(5);
        detailsPane.add(new Label("Page Name:"), 0, 0);
        nameField = new TextField();
        detailsPane.add(nameField, 1, 0);
        detailsPane.add(new Label("Page URL:"), 0, 1);
        urlField = new TextField();
        detailsPane.add(urlField, 1, 1);

        // Locator Table
        locatorTable = new TableView<>();
        locatorTable.setEditable(true);

        TableColumn<ElementLocator, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        nameCol.setOnEditCommit(event -> event.getRowValue().setName(event.getNewValue()));

        TableColumn<ElementLocator, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setCellFactory(TextFieldTableCell.forTableColumn());
        typeCol.setOnEditCommit(event -> event.getRowValue().setType(event.getNewValue()));

        TableColumn<ElementLocator, String> valueCol = new TableColumn<>("Value");
        valueCol.setCellValueFactory(new PropertyValueFactory<>("value"));
        valueCol.setCellFactory(TextFieldTableCell.forTableColumn());
        valueCol.setOnEditCommit(event -> event.getRowValue().setValue(event.getNewValue()));

        locatorTable.getColumns().addAll(nameCol, typeCol, valueCol);
        VBox.setVgrow(locatorTable, javafx.scene.layout.Priority.ALWAYS);

        // Toolbar
        ToolBar toolBar = new ToolBar();
        Button addButton = new Button("Add");
        addButton.setOnAction(e -> addLocator());
        Button removeButton = new Button("Remove");
        removeButton.setOnAction(e -> removeLocator());
        Button inspectButton = new Button("Inspect Element");
        inspectButton.setOnAction(e -> inspectElement());
        toolBar.getItems().addAll(addButton, removeButton, new Separator(), inspectButton);

        getChildren().addAll(detailsPane, toolBar, locatorTable);
    }

    public void loadPageObject(File file) {
        try {
            currentFile = file;
            currentPageObject = PageObjectManager.loadFromFile(file);
            nameField.setText(currentPageObject.getPageName());
            urlField.setText(currentPageObject.getUrl());
            locatorTable.setItems(FXCollections.observableArrayList(currentPageObject.getLocators()));
            logger.info("Loaded Page Object from {}", file.getAbsolutePath());
        } catch (Exception e) {
            logger.error("Failed to load Page Object from {}", file.getAbsolutePath(), e);
        }
    }

    public void savePageObject() {
        if (currentPageObject != null && currentFile != null) {
            try {
                currentPageObject.setPageName(nameField.getText());
                currentPageObject.setUrl(urlField.getText());
                currentPageObject.getLocators().clear();
                currentPageObject.getLocators().addAll(locatorTable.getItems());
                PageObjectManager.saveToFile(currentPageObject, currentFile);
                logger.info("Saved Page Object to {}", currentFile.getAbsolutePath());
            } catch (Exception e) {
                logger.error("Failed to save Page Object to {}", currentFile.getAbsolutePath(), e);
            }
        }
    }

    private void addLocator() {
        locatorTable.getItems().add(new ElementLocator("newLocator", "id", ""));
    }

    private void removeLocator() {
        ElementLocator selected = locatorTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            locatorTable.getItems().remove(selected);
        }
    }

    private void inspectElement() {
        String url = urlField.getText();
        if (url == null || url.trim().isEmpty()) {
            logger.warn("Page URL is empty. Cannot start inspector.");
            return;
        }

        if (elementInspector == null) {
            elementInspector = new ElementInspector();
        }
        elementInspector.start(url, locator -> {
            Platform.runLater(() -> {
                locatorTable.getItems().add(locator);
                logger.info("Added new locator from inspector: {}", locator.getName());
            });
        });
    }
}