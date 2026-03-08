package com.unifiedteststudio.etltestingide.etl;

public class ETLStepResult {
    private final String stepName;
    private final boolean passed;
    private final String details;

    public ETLStepResult(String name, boolean ok, String details) {
        this.stepName = name;
        this.passed = ok;
        this.details = details;
    }

    public String getStepName() { return stepName; }
    public boolean isPassed() { return passed; }
    public String getDetails() { return details; }
}