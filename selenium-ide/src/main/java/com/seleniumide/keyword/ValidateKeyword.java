package com.seleniumide.keyword;

import com.seleniumide.model.testcase.Parameter;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.LocatorFactory;
import com.seleniumide.runner.TestContext;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class ValidateKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(ValidateKeyword.class);

    @Override
    public void execute(TestContext context, TestStep step) {
        WebDriver driver = context.getDriver();
        Optional<Parameter> targetParameter = step.getParameters().stream()
                .filter(p -> "target".equals(p.getId()))
                .findFirst();

        if (targetParameter.isPresent()) {
            String locatorString = targetParameter.get().getParameterValue().getValue();
            try {
                LocatorFactory.findElement(driver, locatorString);
                logger.info("Successfully validated element with locator: {}", locatorString);
            } catch (Exception e) {
                logger.error("Failed to validate element with locator: {}", locatorString, e);
            }
        } else {
            logger.error("ValidateKeyword requires a 'target' parameter.");
        }
    }
}