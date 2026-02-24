package com.seleniumide.model;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "testSuite")
public class TestSuite {

    private String name;
    private List<String> testCasePaths = new ArrayList<>();

    @XmlElement(name = "name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @XmlElementWrapper(name = "testCasePaths")
    @XmlElement(name = "path")
    public List<String> getTestCasePaths() {
        return testCasePaths;
    }

    public void setTestCasePaths(List<String> testCasePaths) {
        this.testCasePaths = testCasePaths;
    }
}