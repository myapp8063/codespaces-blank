package com.unifiedteststudio.etltestingide.model.mapping;

import java.util.ArrayList;
import java.util.List;

public class TableMappingModel {

    private String sourceTableName;
    private String targetTableName;
    private List<ColumnMap> mappings = new ArrayList<>();

    public TableMappingModel() {}

    public TableMappingModel(String sourceTableName, String targetTableName) {
        this.sourceTableName = sourceTableName;
        this.targetTableName = targetTableName;
    }

    // Setters
    public void setSourceTableName(String name) {
        this.sourceTableName = name;
    }

    public void setTargetTableName(String name) {
        this.targetTableName = name;
    }

    // Getters (Required by Module 4)
    public String getSourceTableName() {
        return sourceTableName;
    }

    public String getTargetTableName() {
        return targetTableName;
    }

    // Mapping management
    public List<ColumnMap> getMappings() {
        return mappings;
    }

    public void setMappings(List<ColumnMap> mappings) {
        this.mappings = mappings;
    }

    public void addMapping(ColumnMap map) {
        mappings.add(map);
    }

    public void removeMapping(ColumnMap map) {
        mappings.remove(map);
    }
}