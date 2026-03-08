package com.seleniumide.model.pom;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.HashMap;
import java.util.Map;

@XmlRootElement(name = "elementLocator")
@XmlAccessorType(XmlAccessType.FIELD)
public class ElementLocator {

    private String name;
    private String type;
    private String value;
    private Map<String, String> allLocators = new HashMap<>();
    
    // Action information
    private String actionType;        // click, input, assertion, extract, validate
    private String actionValue;       // For input actions, the value to input
    private String assertionType;     // For assertion actions: text, attribute, etc.
    private String attributeName;     // For attribute-based actions
    private String extractVariableName; // For extract actions
    
    // Test automation files
    private String testcaseFile;      // The .utstest XML file being edited
    private String pageObjectFile;    // The .utspom Java file being edited

    public ElementLocator() {
    }

    public ElementLocator(String name, String type, String value) {
        this.name = name;
        this.type = type;
        this.value = value;
    }

    public ElementLocator(String name, Map<String, String> allLocators) {
        this.name = name;
        this.allLocators = allLocators;
        // Default to first available locator
        if (allLocators != null && !allLocators.isEmpty()) {
            this.type = allLocators.keySet().iterator().next();
            this.value = allLocators.get(this.type);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Map<String, String> getAllLocators() {
        return allLocators;
    }

    public void setAllLocators(Map<String, String> allLocators) {
        this.allLocators = allLocators;
    }

    // Action-related getters and setters
    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getActionValue() {
        return actionValue;
    }

    public void setActionValue(String actionValue) {
        this.actionValue = actionValue;
    }

    public String getAssertionType() {
        return assertionType;
    }

    public void setAssertionType(String assertionType) {
        this.assertionType = assertionType;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    public String getExtractVariableName() {
        return extractVariableName;
    }

    public void setExtractVariableName(String extractVariableName) {
        this.extractVariableName = extractVariableName;
    }

    // Testcase and PageObject file getters and setters
    public String getTestcaseFile() {
        return testcaseFile;
    }

    public void setTestcaseFile(String testcaseFile) {
        this.testcaseFile = testcaseFile;
    }

    public String getPageObjectFile() {
        return pageObjectFile;
    }

    public void setPageObjectFile(String pageObjectFile) {
        this.pageObjectFile = pageObjectFile;
    }
}