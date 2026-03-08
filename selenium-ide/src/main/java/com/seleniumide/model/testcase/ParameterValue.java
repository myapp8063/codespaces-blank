package com.seleniumide.model.testcase;

import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlValue;

public class ParameterValue {

    private String valueClass;
    private String content;

    public ParameterValue() {}

    public ParameterValue(ParameterValue other) {
        this.valueClass = other.valueClass;
        this.content = other.content;
    }

    @XmlAttribute(name = "class")
    public String getValueClass() {
        return valueClass;
    }

    public void setValueClass(String valueClass) {
        this.valueClass = valueClass;
    }

    @XmlValue
    public String getValue() {
        return content;
    }

    public void setValue(String content) {
        this.content = content;
    }
}