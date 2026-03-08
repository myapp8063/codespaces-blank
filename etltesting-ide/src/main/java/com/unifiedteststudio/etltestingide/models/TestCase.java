package com.unifiedteststudio.etltestingide.models;

import java.util.ArrayList;
import java.util.List;

public class TestCase {

    private String name;
    private String sourceConnectionName;
    private String targetConnectionName;
    private List<ValidationRule> rules;

    public TestCase(String name, String sourceConnectionName, String targetConnectionName) {
        this.name = name;
        this.sourceConnectionName = sourceConnectionName;
        this.targetConnectionName = targetConnectionName;
        this.rules = new ArrayList<>();
    }

    // No-arg constructor for Jackson
    public TestCase() {
        this.rules = new ArrayList<>();
    }

    public void addRule(ValidationRule rule) {
        this.rules.add(rule);
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSourceConnectionName() { return sourceConnectionName; }
    public void setSourceConnectionName(String sourceConnectionName) { this.sourceConnectionName = sourceConnectionName; }
    public String getTargetConnectionName() { return targetConnectionName; }
    public void setTargetConnectionName(String targetConnectionName) { this.targetConnectionName = targetConnectionName; }
    public List<ValidationRule> getRules() { return rules; }
    public void setRules(List<ValidationRule> rules) { this.rules = rules; }
}
