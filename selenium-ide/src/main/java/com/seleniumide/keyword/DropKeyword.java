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

public class DropKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(DropKeyword.class);

    @Override
    public void execute(TestContext context, TestStep step) {
        WebDriver driver = context.getDriver();
        Optional<Parameter> targetParameter = step.getParameters().stream()
                .filter(p -> "target".equals(p.getId()))
                .findFirst();
        String draggedElementLocator = context.getDraggedElementLocator();

        if (targetParameter.isPresent() && draggedElementLocator != null) {
            String dropTargetLocatorString = targetParameter.get().getParameterValue().getValue();
            try {
                WebElement draggedElement = LocatorFactory.findElement(driver, draggedElementLocator);
                WebElement dropTargetElement = LocatorFactory.findElement(driver, dropTargetLocatorString);

                Actions actions = new Actions(driver);
                actions.dragAndDrop(draggedElement, dropTargetElement).perform();

                logger.info("Successfully dropped element onto target with locator: {}", dropTargetLocatorString);
            } catch (Exception e) {
                logger.error("Failed to execute Drop action on locator: {}", dropTargetLocatorString, e);
            } finally {
                context.setDraggedElementLocator(null);
            }
        } else {
            logger.error("DropKeyword requires a 'target' parameter and a preceding DragKeyword action.");
        }
    }
}