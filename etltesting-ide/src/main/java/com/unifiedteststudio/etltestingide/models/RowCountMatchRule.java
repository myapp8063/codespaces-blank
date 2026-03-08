package com.unifiedteststudio.etltestingide.models;

public class RowCountMatchRule extends ValidationRule {

    @Override
    public String getRuleType() {
        return "Row Count Match";
    }

    @Override
    public String getDetails() {
        return "Compares the total number of rows between source and target.";
    }
}
