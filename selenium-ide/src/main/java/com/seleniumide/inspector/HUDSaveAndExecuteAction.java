package com.seleniumide.inspector;

import com.seleniumide.model.testcase.TestStep;

@FunctionalInterface
public interface HUDSaveAndExecuteAction {
    void onSaveAndExecute(TestStep testStep);
}