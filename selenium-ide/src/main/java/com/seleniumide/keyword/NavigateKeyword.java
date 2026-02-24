package com.seleniumide.keyword;

import com.seleniumide.model.testcase.TestStep;
import org.openqa.selenium.WebDriver;

public class NavigateKeyword implements Keyword {

    @Override
    public void execute(WebDriver driver, TestStep step) {
        if (step.getParameters() != null) {
            for (com.seleniumide.model.testcase.Parameter param : step.getParameters()) {
                if ("url".equalsIgnoreCase(param.getId()) && param.getParameterValue() != null) {
                    driver.navigate().to(param.getParameterValue().getValue());
                    break;
                }
            }
        }
    }
}