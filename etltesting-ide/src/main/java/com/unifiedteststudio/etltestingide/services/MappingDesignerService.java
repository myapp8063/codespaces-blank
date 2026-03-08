package com.unifiedteststudio.etltestingide.services;

import javafx.scene.control.TreeItem;

import java.util.*;

public class MappingDesignerService {

    public List<Map<String,String>> mockSourceColumns() {
        return List.of(
                Map.of("name", "cust_name", "type", "VARCHAR"),
                Map.of("name", "dob", "type", "DATE"),
                Map.of("name", "email", "type", "VARCHAR"),
                Map.of("name", "amount", "type", "DECIMAL")
        );
    }

    public TreeItem<String> mockTargetTree() {
        TreeItem<String> root = new TreeItem<>("customer_dim");
        root.setExpanded(true);

        root.getChildren().add(new TreeItem<>("customer_name"));
        root.getChildren().add(new TreeItem<>("birth_year"));
        root.getChildren().add(new TreeItem<>("email_address"));
        root.getChildren().add(new TreeItem<>("total_spent"));

        return root;
    }
}