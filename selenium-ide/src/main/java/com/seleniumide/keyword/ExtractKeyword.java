package com.seleniumide.keyword;

import com.seleniumide.model.testcase.Parameter;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.LocatorFactory;
import com.seleniumide.runner.TestContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class ExtractKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(ExtractKeyword.class);

    @Override
    public void execute(TestContext context, TestStep step) {
        WebDriver driver = context.getDriver();
        Optional<Parameter> targetParameter = step.getParameters().stream()
                .filter(p -> "target".equals(p.getId()))
                .findFirst();
        Optional<Parameter> variableNameParameter = step.getParameters().stream()
                .filter(p -> "variableName".equals(p.getId()))
                .findFirst();

        if (targetParameter.isPresent() && variableNameParameter.isPresent()) {
            String locatorString = targetParameter.get().getParameterValue().getValue();
            String variableName = variableNameParameter.get().getParameterValue().getValue();
            try {
                WebElement element = LocatorFactory.findElement(driver, locatorString);
                String extractedValue = element.getText(); // Or getAttribute("value"), etc.

                context.setVariable(variableName, extractedValue);

                logger.info("Successfully extracted value '{}' into variable '{}' from element with locator: {}", extractedValue, variableName, locatorString);
            } catch (Exception e) {
                logger.error("Failed to execute Extract action on locator: {}", locatorString, e);
            }
        } else {
            logger.error("ExtractKeyword requires 'target' and 'variableName' parameters.");
        }
    }
}