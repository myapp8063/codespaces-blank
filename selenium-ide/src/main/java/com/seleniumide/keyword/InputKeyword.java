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

public class InputKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(InputKeyword.class);

    @Override
    public void execute(TestContext context, TestStep step) {
        WebDriver driver = context.getDriver();
        Optional<Parameter> targetParameter = step.getParameters().stream()
                .filter(p -> "target".equals(p.getId()))
                .findFirst();
        Optional<Parameter> valueParameter = step.getParameters().stream()
                .filter(p -> "value".equals(p.getId()))
                .findFirst();

        if (targetParameter.isPresent() && valueParameter.isPresent()) {
            String locatorString = targetParameter.get().getParameterValue().getValue();
            String value = valueParameter.get().getParameterValue().getValue();
            try {
                WebElement element = LocatorFactory.findElement(driver, locatorString);
                element.sendKeys(value);
                logger.info("Successfully performed input on element with locator: {}", locatorString);
            } catch (Exception e) {
                logger.error("Failed to execute Input action on locator: {}", locatorString, e);
                throw new RuntimeException("Failed to execute Input action on locator: " + locatorString, e);
            }
        } else {
            logger.error("InputKeyword requires 'target' and 'value' parameters.");
            throw new IllegalArgumentException("InputKeyword requires 'target' and 'value' parameters.");
        }
    }
}