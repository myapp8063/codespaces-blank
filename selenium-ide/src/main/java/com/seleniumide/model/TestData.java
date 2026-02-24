package com.seleniumide.model;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "testData")
public class TestData {

    private List<String> headers = new ArrayList<>();
    private List<List<String>> rows = new ArrayList<>();

    @XmlElementWrapper(name = "headers")
    @XmlElement(name = "header")
    public List<String> getHeaders() {
        return headers;
    }

    public void setHeaders(List<String> headers) {
        this.headers = headers;
    }

    @XmlElementWrapper(name = "rows")
    @XmlElement(name = "row")
    public List<List<String>> getRows() {
        return rows;
    }

    public void setRows(List<List<String>> rows) {
        this.rows = rows;
    }
}