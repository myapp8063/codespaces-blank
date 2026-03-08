package com.seleniumide.model.testcase;

import jakarta.xml.bind.annotation.XmlElement;
import java.util.ArrayList;
import java.util.List;

public class NestedSteps {

    private List<TestStep> steps = new ArrayList<>();

    public NestedSteps() {}

    public NestedSteps(NestedSteps other) {
        this.steps = new ArrayList<>();
        for (TestStep step : other.steps) {
            this.steps.add(new TestStep(step));
        }
    }

    @XmlElement(name = "testStep")
    public List<TestStep> getSteps() {
        return steps;
    }

    public void setSteps(List<TestStep> steps) {
        this.steps = steps;
    }
}