package com.unifiedteststudio.etltestingide.models;

public class TestResult {
    private String ruleType;
    private String description;
    private TestStatus status;
    private String details;

    public enum TestStatus {
        PASS,
        FAIL,
        ERROR
    }

    public TestResult(String ruleType, String description) {
        this.ruleType = ruleType;
        this.description = description;
    }

    // Getters and Setters
    public String getRuleType() { return ruleType; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TestStatus getStatus() { return status; }
    public void setStatus(TestStatus status) { this.status = status; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
