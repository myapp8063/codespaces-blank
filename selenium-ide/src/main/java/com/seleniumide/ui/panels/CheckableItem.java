package com.seleniumide.ui.panels;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

public class CheckableItem {
    private final String text;
    private final BooleanProperty on = new SimpleBooleanProperty();

    public CheckableItem(String text) {
        this.text = text;
    }

    public final BooleanProperty onProperty() {
        return this.on;
    }

    public final boolean isOn() {
        return this.onProperty().get();
    }

    public final void setOn(final boolean on) {
        this.onProperty().set(on);
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return getText();
    }
}