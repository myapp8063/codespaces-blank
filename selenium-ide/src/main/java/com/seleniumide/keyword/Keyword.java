package com.seleniumide.keyword;

import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.TestContext;

public interface Keyword {

    /**
     * Executes the keyword's action.
     *
     * @param context The TestContext containing the WebDriver instance and other state.
     * @param step The TestStep containing the parameters for this keyword.
     */
    void execute(TestContext context, TestStep step);

}