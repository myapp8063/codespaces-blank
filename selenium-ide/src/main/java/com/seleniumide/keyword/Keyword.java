package com.seleniumide.keyword;

import com.seleniumide.model.testcase.TestStep;
import org.openqa.selenium.WebDriver;

public interface Keyword {

    /**
     * Executes the keyword's action.
     *
     * @param driver The WebDriver instance to use.
     * @param step The TestStep containing the parameters for this keyword.
     */
    void execute(WebDriver driver, TestStep step);

}