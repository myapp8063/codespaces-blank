package com.seleniumide.model.testcase;

import jakarta.xml.bind.annotation.XmlElement;
import java.util.ArrayList;
import java.util.List;

public class NestedSteps {

    private List<TestStep> steps = new ArrayList<>();

    @XmlElement(name = "testStep")
    public List<TestStep> getSteps() {
        return steps;
    }

    public void setSteps(List<TestStep> steps) {
        this.steps = steps;
    }
}