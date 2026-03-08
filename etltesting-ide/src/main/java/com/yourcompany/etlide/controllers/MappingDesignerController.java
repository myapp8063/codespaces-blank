package com.yourcompany.etlide.controllers;

import com.yourcompany.etlide.model.mapping.ColumnMap;
import com.yourcompany.etlide.model.mapping.TableMappingModel;
import com.yourcompany.etlide.services.MappingDesignerService;
import com.yourcompany.etlide.storage.MappingStore;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.TransferMode;

import java.util.Map;

public class MappingDesignerController {

    @FXML private TableView<Map<String, String>> sourceTable;
    @FXML private TableColumn<Map<String, String>, String> sourceColName;
    @FXML private TableColumn<Map<String, String>, String> sourceColType;

    @FXML private TreeView<String> targetTree;

    @FXML private TableView<ColumnMap> mappingTable;
    @FXML private TableColumn<ColumnMap, String> mapSourceCol;
    @FXML private TableColumn<ColumnMap, String> mapTargetCol;
    @FXML private TableColumn<ColumnMap, String> mapTransformCol;

    @FXML private ComboBox<String> transformationCombo;

    private final MappingDesignerService service = new MappingDesignerService();
    private final TableMappingModel model = new TableMappingModel();

    @FXML
    public void initialize() {

        sourceColName.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().get("name")));

        sourceColType.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().get("type")));

        mapSourceCol.setCellValueFactory(c -> c.getValue().sourceProperty());
        mapTargetCol.setCellValueFactory(c -> c.getValue().targetProperty());
        mapTransformCol.setCellValueFactory(c -> c.getValue().transformationProperty());

        transformationCombo.getItems().addAll(
                "UPPER", "LOWER", "TRIM", "CONCAT", "YEAR", "MONTH", "CAST"
        );

        loadMockData();  // Replace with real DB schema loader
        setupDragAndDrop();
    }

    private void loadMockData() {
        sourceTable.getItems().setAll(service.mockSourceColumns());
        targetTree.setRoot(service.mockTargetTree());
    }

    private void setupDragAndDrop() {

        // Start drag from source table
        sourceTable.setOnDragDetected(e -> {
            var selected = sourceTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                var db = sourceTable.startDragAndDrop(TransferMode.COPY);
                var cc = new javafx.scene.input.ClipboardContent();
                cc.putString(selected.get("name"));
                db.setContent(cc);
            }
        });

        // Drop into target tree
        targetTree.setOnDragOver(e -> {
            if (e.getGestureSource() != targetTree) {
                e.acceptTransferModes(TransferMode.COPY);
            }
        });

        targetTree.setOnDragDropped(e -> {
            TreeItem<String> targetNode = targetTree.getSelectionModel().getSelectedItem();
            if (targetNode == null) return;

            String sourceColumn = e.getDragboard().getString();
            String targetColumn = targetNode.getValue();

            ColumnMap map = new ColumnMap(sourceColumn, targetColumn, "");
            model.addMapping(map);
            mappingTable.getItems().add(map);

            e.setDropCompleted(true);
        });
    }

    @FXML
    public void onApplyTransformation() {
        ColumnMap selected = mappingTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selected.setTransformation(transformationCombo.getValue());
            mappingTable.refresh();
        }
    }

    @FXML
    public void onDeleteMapping() {
        ColumnMap selected = mappingTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            model.removeMapping(selected);
            mappingTable.getItems().remove(selected);
        }
    }

    @FXML
    public void onSaveMapping() {
        MappingStore.saveMapping(model);
        alert("Mapping saved successfully!");
    }

    @FXML
    public void onLoadMapping() {
        TableMappingModel loaded = MappingStore.loadMapping();
        if (loaded != null) {
            model.setMappings(loaded.getMappings());
            mappingTable.getItems().setAll(loaded.getMappings());
        }
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setContentText(msg);
        a.show();
    }
}