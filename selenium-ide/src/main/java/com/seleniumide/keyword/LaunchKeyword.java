package com.seleniumide.keyword;

import com.seleniumide.model.testcase.TestStep;
import org.openqa.selenium.WebDriver;
import com.seleniumide.runner.WebDriverFactory;
import com.seleniumide.runner.TestContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LaunchKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(LaunchKeyword.class);

    @Override
    public void execute(TestContext context, TestStep testStep) {
        if (context.getDriver() != null) {
            logger.warn("LaunchKeyword called, but a WebDriver instance already exists. Skipping creation.");
            return;
        }
        String browser = testStep.getOrCreateParameter("browser").getParameterValue().getValue();
        logger.info("Executing LaunchKeyword for browser: {}", browser);
        WebDriver newDriver = WebDriverFactory.createWebDriver(browser, false);
        context.setDriver(newDriver);
    }
}