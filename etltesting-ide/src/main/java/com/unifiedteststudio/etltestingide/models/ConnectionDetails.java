package com.unifiedteststudio.etltestingide.models;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = DatabaseConnectionDetails.class, name = "database"),
    @JsonSubTypes.Type(value = CsvConnectionDetails.class, name = "csv")
})
public abstract class ConnectionDetails {

    protected final StringProperty name = new SimpleStringProperty();

    public ConnectionDetails(String name) {
        this.name.set(name);
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public StringProperty nameProperty() {
        return name;
    }

    @Override
    public String toString() {
        return getName(); // For display in ListView
    }

    public abstract String getConnectionType();
}
