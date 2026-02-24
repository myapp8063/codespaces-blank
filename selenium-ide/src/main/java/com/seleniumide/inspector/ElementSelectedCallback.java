package com.seleniumide.inspector;

import com.seleniumide.model.pom.ElementLocator;

@FunctionalInterface
public interface ElementSelectedCallback {
    void onElementSelected(ElementLocator locator);
}