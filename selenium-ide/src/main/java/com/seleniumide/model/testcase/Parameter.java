package com.seleniumide.model.testcase;

import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;

public class Parameter {

    private String id;
    private ParameterValue parameterValue;
    private ElementLocator elementLocator;

    @XmlAttribute
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @XmlElement(name = "value")
    public ParameterValue getParameterValue() {
        return parameterValue;
    }

    public void setParameterValue(ParameterValue parameterValue) {
        this.parameterValue = parameterValue;
    }

    @XmlElement(name = "target")
    public ElementLocator getElementLocator() {
        return elementLocator;
    }

    public void setElementLocator(ElementLocator elementLocator) {
        this.elementLocator = elementLocator;
    }
}