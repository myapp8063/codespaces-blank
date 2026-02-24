package com.seleniumide.runner;

import com.seleniumide.keyword.Keyword;
import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestStep;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TestExecutor {

    private static final Logger logger = LoggerFactory.getLogger(TestExecutor.class);
    private final KeywordRegistry keywordRegistry;
    private WebDriver driver;

    public TestExecutor(KeywordRegistry keywordRegistry) {
        this.keywordRegistry = keywordRegistry;
    }

    public TestCaseResult execute(TestCase testCase) {
        TestCaseResult testCaseResult = new TestCaseResult(testCase.getTitle());
        long startTime = System.currentTimeMillis();

        try {
            for (TestStep step : testCase.getSteps()) {
                TestStepResult stepResult = executeStep(step);
                testCaseResult.addStepResult(stepResult);
                if (stepResult.getStatus() == StepStatus.FAIL) {
                    // Stop test case on first failure
                    break;
                }
            }
        } finally {
            if (driver != null) {
                driver.quit();
            }
            long endTime = System.currentTimeMillis();
            testCaseResult.setDuration(endTime - startTime);
        }
        return testCaseResult;
    }

    private TestStepResult executeStep(TestStep step) {
        long startTime = System.currentTimeMillis();
        String screenshotPath = null;
        String errorMessage = null;
        StepStatus status = StepStatus.PASS;

        Keyword keyword = keywordRegistry.getKeyword(step.getApiId());
        if (keyword != null) {
            try {
                logger.info("Executing step: {}", step.getTitle());
                keyword.execute(driver, step);
            } catch (Exception e) {
                logger.error("Failed to execute step: {}", step.getTitle(), e);
                status = StepStatus.FAIL;
                errorMessage = e.getMessage();
                screenshotPath = takeScreenshot();
            }
        } else {
            logger.warn("No keyword found for apiId: {}", step.getApiId());
            status = StepStatus.SKIPPED;
            errorMessage = "Keyword not found for: " + step.getApiId();
        }

        // Recursively execute nested steps if the current step passed
        if (status == StepStatus.PASS && step.getNestedSteps() != null) {
            for (com.seleniumide.model.testcase.NestedSteps nested : step.getNestedSteps()) {
                for (TestStep nestedStep : nested.getSteps()) {
                    TestStepResult nestedResult = executeStep(nestedStep);
                    // If a nested step fails, propagate the failure up
                    if (nestedResult.getStatus() == StepStatus.FAIL) {
                        status = StepStatus.FAIL;
                        errorMessage = "Failure in nested step: " + nestedResult.getDescription();
                        screenshotPath = nestedResult.getScreenshotPath(); // Use screenshot from nested failure
                        break;
                    }
                }
                if(status == StepStatus.FAIL) break;
            }
        }
        
        long endTime = System.currentTimeMillis();
        return new TestStepResult(step.getTitle(), status, endTime - startTime, errorMessage, screenshotPath);
    }

    private String takeScreenshot() {
        if (driver instanceof TakesScreenshot) {
            File screenshotFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            try {
                Path screenshotDir = Paths.get("screenshots");
                Files.createDirectories(screenshotDir);
                String timestamp = new SimpleDateFormat("yyyyMMdd-HHmmss-SSS").format(new Date());
                Path targetPath = screenshotDir.resolve("error-" + timestamp + ".png");
                Files.copy(screenshotFile.toPath(), targetPath);
                logger.info("Screenshot taken: {}", targetPath.toAbsolutePath());
                return targetPath.toAbsolutePath().toString();
            } catch (IOException e) {
                logger.error("Failed to save screenshot", e);
            }
        }
        return null;
    }
}