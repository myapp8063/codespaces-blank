package com.seleniumide.model.testcase;

import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import java.util.ArrayList;
import java.util.List;

public class TestStep {

    private String apiId;
    private String guid;
    private String name;
    private String testItemId;
    private String title;
    private List<Parameter> parameters = new ArrayList<>();
    private List<NestedSteps> nestedSteps = new ArrayList<>();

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