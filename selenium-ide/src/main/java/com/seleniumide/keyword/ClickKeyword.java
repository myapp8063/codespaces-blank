package com.seleniumide.keyword;

import com.seleniumide.model.testcase.Parameter;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.LocatorFactory;
import com.seleniumide.runner.TestContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class ClickKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(ClickKeyword.class);

    @Override
    public void execute(TestContext context, TestStep step) {
        WebDriver driver = context.getDriver();
        Optional<Parameter> targetParameter = step.getParameters().stream()
                .filter(p -> "target".equals(p.getId()))
                .findFirst();

        if (targetParameter.isPresent()) {
            String locatorString = targetParameter.get().getParameterValue().getValue();
            try {
                WebElement element = LocatorFactory.findElement(driver, locatorString);
                element.click();
                logger.info("Successfully performed click on element with locator: {}", locatorString);
            } catch (Exception e) {
                logger.error("Failed to execute Click action on locator: {}", locatorString, e);
                throw new RuntimeException("Failed to execute Click action on locator: " + locatorString, e);
            }
        } else {
            logger.error("ClickKeyword requires a 'target' parameter with a locator string.");
            throw new IllegalArgumentException("ClickKeyword requires a 'target' parameter.");
        }
    }
}