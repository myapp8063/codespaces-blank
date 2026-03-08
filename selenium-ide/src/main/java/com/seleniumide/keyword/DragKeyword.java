package com.seleniumide.keyword;

import com.seleniumide.model.testcase.Parameter;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.LocatorFactory;
import com.seleniumide.runner.TestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class DragKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(DragKeyword.class);

    @Override
    public void execute(TestContext context, TestStep step) {
        Optional<Parameter> targetParameter = step.getParameters().stream()
                .filter(p -> "target".equals(p.getId()))
                .findFirst();

        if (targetParameter.isPresent()) {
            String locatorString = targetParameter.get().getParameterValue().getValue();
            try {
                // We just need to validate the locator, not find the element yet.
                LocatorFactory.findElements(context.getDriver(), locatorString);
                context.setDraggedElementLocator(locatorString);
                logger.info("Successfully identified element to drag with locator: {}", locatorString);
            } catch (Exception e) {
                logger.error("Failed to execute Drag action on locator: {}", locatorString, e);
            }
        } else {
            logger.error("DragKeyword requires a 'target' parameter.");
        }
    }
}