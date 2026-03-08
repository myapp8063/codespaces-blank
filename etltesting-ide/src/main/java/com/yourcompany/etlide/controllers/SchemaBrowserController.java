package com.yourcompany.etlide.controllers;

import com.yourcompany.etlide.services.SchemaBrowserService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Arrays;
import java.util.Map;

public class SchemaBrowserController {

    @FXML private TreeView<String> dbTree;
    @FXML private TableView<Map.Entry<String, String>> detailsTable;
    @FXML private TableColumn<Map.Entry<String, String>, String> colKey;
    @FXML private TableColumn<Map.Entry<String, String>, String> colValue;

    private final SchemaBrowserService service = new SchemaBrowserService();

    @FXML
    public void initialize() {

        colKey.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getKey()));

        colValue.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getValue()));

        buildTree();

        dbTree.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) onNodeSelected(newVal);
        });
    }

    private void buildTree() {
        TreeItem<String> root = new TreeItem<>("Database Objects");
        root.setExpanded(true);

        TreeItem<String> tables = new TreeItem<>("Tables");
        TreeItem<String> views = new TreeItem<>("Views");
        TreeItem<String> procedures = new TreeItem<>("Procedures");
        TreeItem<String> functions = new TreeItem<>("Functions");
        TreeItem<String> triggers = new TreeItem<>("Triggers");

        service.loadTables().forEach(t -> tables.getChildren().add(new TreeItem<>(t)));
        service.loadViews().forEach(v -> views.getChildren().add(new TreeItem<>(v)));
        service.loadProcedures().forEach(p -> procedures.getChildren().add(new TreeItem<>(p)));
        service.loadFunctions().forEach(f -> functions.getChildren().add(new TreeItem<>(f)));
        service.loadTriggers().forEach(tg -> triggers.getChildren().add(new TreeItem<>(tg)));

        root.getChildren().addAll(Arrays.asList(tables, views, procedures, functions, triggers));
        dbTree.setRoot(root);
    }

    private void onNodeSelected(TreeItem<String> node) {
        if (node.getParent() == null) return;
        String category = node.getParent().getValue();
        String name = node.getValue();

        Map<String, String> details = switch (category) {
            case "Tables" -> service.getTableDetails(name);
            case "Views" -> service.getViewDetails(name);
            case "Procedures" -> service.getProcedureDetails(name);
            case "Functions" -> service.getFunctionDetails(name);
            case "Triggers" -> service.getTriggerDetails(name);
            default -> null;
        };

        if (details != null) {
            detailsTable.getItems().setAll(details.entrySet());
        }
    }
}