package com.seleniumide.model.testcase;

import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;

public class Parameter {

    private String id;
    private ParameterValue parameterValue;

    public Parameter() {}

    public Parameter(Parameter other) {
        this.id = other.id;
        if (other.parameterValue != null) {
            this.parameterValue = new ParameterValue(other.parameterValue);
        }
    }

    @XmlAttribute
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @XmlElement(name = "value")
    public ParameterValue getParameterValue() {
        if (parameterValue == null) {
            parameterValue = new ParameterValue();
        }
        return parameterValue;
    }

    public void setParameterValue(ParameterValue parameterValue) {
        this.parameterValue = parameterValue;
    }
}