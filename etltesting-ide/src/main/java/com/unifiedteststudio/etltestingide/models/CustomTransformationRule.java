package com.unifiedteststudio.etltestingide.models;

public class CustomTransformationRule extends ValidationRule {

    private String sourceTransformation;
    private String targetColumn;

    public CustomTransformationRule() {}

    public CustomTransformationRule(String sourceTransformation, String targetColumn) {
        this.sourceTransformation = sourceTransformation;
        this.targetColumn = targetColumn;
    }

    @Override
    public String getRuleType() {
        return "Custom Transformation";
    }

    @Override
    public String getDetails() {
        return String.format("'%s' -> '%s'", sourceTransformation, targetColumn);
    }

    public String getSourceTransformation() {
        return sourceTransformation;
    }

    public void setSourceTransformation(String sourceTransformation) {
        this.sourceTransformation = sourceTransformation;
    }

    public String getTargetColumn() {
        return targetColumn;
    }

    public void setTargetColumn(String targetColumn) {
        this.targetColumn = targetColumn;
    }
}
