package com.apitestingide.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class HeaderParameter {
    private final StringProperty header = new SimpleStringProperty();
    private final StringProperty value = new SimpleStringProperty();

    public HeaderParameter(String header, String value) {
        this.header.set(header);
        this.value.set(value);
    }

    public String getHeader() {
        return header.get();
    }

    public StringProperty headerProperty() {
        return header;
    }

    public void setHeader(String header) {
        this.header.set(header);
    }

    public String getValue() {
        return value.get();
    }

    public StringProperty valueProperty() {
        return value;
    }

    public void setValue(String value) {
        this.value.set(value);
    }
}
