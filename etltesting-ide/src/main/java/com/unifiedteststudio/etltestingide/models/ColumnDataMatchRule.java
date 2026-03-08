package com.unifiedteststudio.etltestingide.models;

public class ColumnDataMatchRule extends ValidationRule {
    
    private String sourceColumn;
    private String targetColumn;

    // No-arg constructor for Jackson
    public ColumnDataMatchRule() {}

    public ColumnDataMatchRule(String sourceColumn, String targetColumn) {
        this.sourceColumn = sourceColumn;
        this.targetColumn = targetColumn;
    }

    @Override
    public String getRuleType() {
        return "Column Data Match";
    }

    @Override
    public String getDetails() {
        return String.format("Matches data where source column '%s' equals target column '%s'.", sourceColumn, targetColumn);
    }

    // Getters and Setters
    public String getSourceColumn() { return sourceColumn; }
    public void setSourceColumn(String sourceColumn) { this.sourceColumn = sourceColumn; }
    public String getTargetColumn() { return targetColumn; }
    public void setTargetColumn(String targetColumn) { this.targetColumn = targetColumn; }
}
