package com.seleniumide.inspector;

import com.seleniumide.model.testcase.TestStep;

@FunctionalInterface
public interface HUDSaveAction {
    void onSave(TestStep testStep);
}