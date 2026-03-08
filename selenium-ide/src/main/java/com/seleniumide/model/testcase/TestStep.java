package com.seleniumide.model.testcase;

import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TestStep {

    private String apiId;
    private String guid;
    private String name;
    private String testItemId;
    private String title;
    private boolean disabled;
    private boolean breakpoint;
    private int waitBefore;
    private int waitAfter;
    private String screenshot;
    private List<Parameter> parameters = new ArrayList<>();
    private List<NestedSteps> nestedSteps = new ArrayList<>();

    public TestStep() {
        this.guid = UUID.randomUUID().toString();
    }

    public TestStep(TestStep other) {
        this.apiId = other.apiId;
        this.guid = UUID.randomUUID().toString(); // Always generate a new GUID for copies
        this.name = other.name;
        this.testItemId = other.testItemId;
        this.title = other.title;
        this.disabled = other.disabled;
        this.breakpoint = other.breakpoint;
        this.waitBefore = other.waitBefore;
        this.waitAfter = other.waitAfter;
        this.screenshot = other.screenshot;
        this.parameters = new ArrayList<>();
        for (Parameter p : other.parameters) {
            this.parameters.add(new Parameter(p));
        }
        
        this.nestedSteps = new ArrayList<>();
        for (NestedSteps ns : other.nestedSteps) {
            this.nestedSteps.add(new NestedSteps(ns));
        }
    }

    @XmlAttribute
    public String getApiId() {
        return apiId;
    }

    public void setApiId(String apiId) {
        this.apiId = apiId;
    }

    @XmlAttribute
    public String getGuid() {
        return guid;
    }

    public void setGuid(String guid) {
        this.guid = guid;
    }

    @XmlAttribute
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @XmlAttribute
    public String getTestItemId() {
        return testItemId;
    }

    public void setTestItemId(String testItemId) {
        this.testItemId = testItemId;
    }

    @XmlAttribute
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @XmlAttribute
    public boolean isDisabled() {
        return disabled;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    @XmlAttribute
    public boolean isBreakpoint() {
        return breakpoint;
    }

    public void setBreakpoint(boolean breakpoint) {
        this.breakpoint = breakpoint;
    }

    @XmlElement(name = "parameter")
    public List<Parameter> getParameters() {
        return parameters;
    }

    public void setParameters(List<Parameter> parameters) {
        this.parameters = parameters;
    }

    @XmlElementWrapper(name = "clauses")
    @XmlElement(name = "clause")
    public List<NestedSteps> getNestedSteps() {
        return nestedSteps;
    }

    public void setNestedSteps(List<NestedSteps> nestedSteps) {
        this.nestedSteps = nestedSteps;
    }

    @XmlAttribute
    public int getWaitBefore() {
        return waitBefore;
    }

    public void setWaitBefore(int waitBefore) {
        this.waitBefore = waitBefore;
    }

    @XmlAttribute
    public int getWaitAfter() {
        return waitAfter;
    }

    public void setWaitAfter(int waitAfter) {
        this.waitAfter = waitAfter;
    }

    @XmlAttribute
    public String getScreenshot() {
        return screenshot;
    }

    public void setScreenshot(String screenshot) {
        this.screenshot = screenshot;
    }

    public Parameter getOrCreateParameter(String id) {
        return getParameters().stream()
                .filter(p -> id.equals(p.getId()))
                .findFirst()
                .orElseGet(() -> {
                    Parameter newParam = new Parameter();
                    newParam.setId(id);
                    ParameterValue val = new ParameterValue();
                    val.setValue("");
                    newParam.setParameterValue(val);
                    getParameters().add(newParam);
                    return newParam;
                });
    }
}