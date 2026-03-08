package com.seleniumide.keyword;

import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.TestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * OnPageKeyword represents the "On Page" context step.
 * This step sets the context to a specific Page Object for subsequent element-based actions.
 * It ensures that any captured elements are associated with the correct page object file.
 */
public class OnPageKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(OnPageKeyword.class);

    @Override
    public void execute(TestContext context, TestStep testStep) {
        String connectionName = testStep.getOrCreateParameter("Connection Name").getParameterValue().getValue();
        String pageObject = testStep.getOrCreateParameter("Page Object").getParameterValue().getValue();
        
        logger.info("Setting OnPage context - Connection: {}, Page Object: {}", connectionName, pageObject);
        // The actual context management is handled by the test execution engine
        // This keyword primarily serves as a marker/container for nested element-based actions
    }
}
