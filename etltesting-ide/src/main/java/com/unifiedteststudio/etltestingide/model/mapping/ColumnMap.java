package com.unifiedteststudio.etltestingide.model.mapping;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ColumnMap {

    private final StringProperty source = new SimpleStringProperty();
    private final StringProperty target = new SimpleStringProperty();
    private final StringProperty transformation = new SimpleStringProperty();

    public ColumnMap(String src, String tgt, String trans) {
        source.set(src);
        target.set(tgt);
        transformation.set(trans);
    }

    public String getSource() { return source.get(); }
    public void setSource(String s) { source.set(s); }
    public StringProperty sourceProperty() { return source; }

    public String getTarget() { return target.get(); }
    public void setTarget(String s) { target.set(s); }
    public StringProperty targetProperty() { return target; }

    public String getTransformation() { return transformation.get(); }
    public void setTransformation(String t) { transformation.set(t); }
    public StringProperty transformationProperty() { return transformation; }
}