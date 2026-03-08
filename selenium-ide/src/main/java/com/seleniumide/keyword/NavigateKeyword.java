package com.seleniumide.keyword;

import com.seleniumide.model.testcase.TestStep;

import com.seleniumide.runner.TestContext;

public class NavigateKeyword implements Keyword {

    @Override
    public void execute(TestContext context, TestStep step) {
        if (step.getParameters() != null) {
            for (com.seleniumide.model.testcase.Parameter param : step.getParameters()) {
                if ("url".equalsIgnoreCase(param.getId()) && param.getParameterValue() != null) {
                    context.getDriver().navigate().to(param.getParameterValue().getValue());
                    break;
                }
            }
        }
    }
}