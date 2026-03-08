package com.seleniumide.keyword;

import com.seleniumide.model.testcase.Parameter;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.LocatorFactory;
import com.seleniumide.runner.TestContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class HoverKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(HoverKeyword.class);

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
                Actions actions = new Actions(driver);
                actions.moveToElement(element).perform();
                logger.info("Successfully hovered over element with locator: {}", locatorString);
            } catch (Exception e) {
                logger.error("Failed to execute Hover action on locator: {}", locatorString, e);
            }
        } else {
            logger.error("HoverKeyword requires a 'target' parameter.");
        }
    }
}