package com.unifiedteststudio.etltestingide.controllers;

import com.unifiedteststudio.etltestingide.models.ConnectionDetails;
import com.unifiedteststudio.etltestingide.models.CsvConnectionDetails;
import com.unifiedteststudio.etltestingide.models.DatabaseConnectionDetails;
import com.unifiedteststudio.etltestingide.services.ConnectionStorageService;
import com.unifiedteststudio.etltestingide.services.DataSourceReaderService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;

import java.util.List;

public class SchemaBrowserController {

    @FXML
    private TreeView<String> dbTree;

    @FXML
    private TableView<Void> detailsTable; // Using Void for now

    private TreeItem<String> rootItem;
    private ConnectionStorageService connectionService;
    private DataSourceReaderService readerService;

    @FXML
    public void initialize() {
        this.connectionService = new ConnectionStorageService();
        this.readerService = new DataSourceReaderService();

        this.rootItem = new TreeItem<>("Connections");
        this.rootItem.setExpanded(true);
        dbTree.setRoot(this.rootItem);

        loadConnectionsIntoTree();
    }

    private void loadConnectionsIntoTree() {
        try {
            List<ConnectionDetails> connections = connectionService.loadConnections();
            for (ConnectionDetails connection : connections) {
                TreeItem<String> connectionItem = new TreeItem<>(connection.getName());
                rootItem.getChildren().add(connectionItem);

                // Add a dummy child to make the item expandable
                connectionItem.getChildren().add(new TreeItem<>("Loading..."));

                // Add a listener to handle expansion
                connectionItem.expandedProperty().addListener((observable, oldValue, newValue) -> {
                    if (newValue && connectionItem.getChildren().get(0).getValue().equals("Loading...")) {
                        populateChildren(connectionItem, connection);
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load connections.");
        }
    }

    private void populateChildren(TreeItem<String> parentItem, ConnectionDetails connection) {
        // Clear the dummy "Loading..." item
        parentItem.getChildren().clear();

        try {
            if (connection instanceof CsvConnectionDetails) {
                // For CSV, children are columns
                List<String> columns = readerService.getColumnsFromCsv((CsvConnectionDetails) connection);
                for (String column : columns) {
                    parentItem.getChildren().add(new TreeItem<>(column));
                }
            } else if (connection instanceof DatabaseConnectionDetails) {
                // For DB, children are tables
                List<String> tables = readerService.getTables(connection);
                for (String tableName : tables) {
                    TreeItem<String> tableItem = new TreeItem<>(tableName);
                    parentItem.getChildren().add(tableItem);

                    // Add dummy item to make table expandable
                    tableItem.getChildren().add(new TreeItem<>("Loading..."));
                    tableItem.expandedProperty().addListener((obs, oldV, newV) -> {
                        if (newV && tableItem.getChildren().get(0).getValue().equals("Loading...")) {
                            populateColumnsForTable(tableItem, connection, tableName);
                        }
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            parentItem.getChildren().add(new TreeItem<>("Error loading schema"));
            showAlert("Error", "Could not read schema for " + connection.getName());
        }
    }

    private void populateColumnsForTable(TreeItem<String> tableItem, ConnectionDetails connection, String tableName) {
        tableItem.getChildren().clear();
        try {
            List<String> columns = readerService.getColumns(connection, tableName);
            for (String column : columns) {
                tableItem.getChildren().add(new TreeItem<>(column));
            }
        } catch (Exception e) {
            e.printStackTrace();
            tableItem.getChildren().add(new TreeItem<>("Error loading columns"));
            showAlert("Error", "Could not read columns for table " + tableName);
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
