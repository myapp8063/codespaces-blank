package com.seleniumide.runner;

import com.seleniumide.model.testcase.TestCase;
import org.openqa.selenium.WebDriver;
import java.util.List;
import java.util.function.Consumer;

public class TestRunner implements Runnable {

    private final List<TestCase> testCases;
    private final TestExecutor testExecutor;
    private final Consumer<TestExecutionReport> onComplete;
    private final Consumer<String> logger;

    public TestRunner(List<TestCase> testCases, TestExecutor testExecutor, Consumer<TestExecutionReport> onComplete, Consumer<String> logger) {
        this.testCases = testCases;
        this.testExecutor = testExecutor;
        this.onComplete = onComplete;
        this.logger = logger;
    }
    
    private void log(String message) {
        if (logger != null) {
            javafx.application.Platform.runLater(() -> logger.accept("[RUN] " + message));
        }
    }

    @Override
    public void run() {
        TestExecutionReport report = new TestExecutionReport();
        TestContext context = new TestContext();
        WebDriver driver = null;
        try {
            log("Starting test execution for " + testCases.size() + " test case(s).");

            // WebDriver will be initialized by a keyword (e.g., Launch) within the test case.
            // boolean headless = Boolean.parseBoolean(config.getProperty("headless", "false"));
            // driver = WebDriverFactory.createWebDriver(config.getProperty("browser", "chrome"), headless);
            // context.setDriver(driver);

            for (TestCase testCase : testCases) {
                log("Executing test case: " + testCase.getTitle());
                TestCaseResult result = testExecutor.execute(testCase, context);
                report.addTestCaseResult(result);
                log("Finished test case: " + testCase.getTitle() + " with status: " + result.getStatus());
            }
            
            report.calculateSummary();
            log("Test execution finished.");
            log("Summary: " + report.getTestsPassed() + " passed, " + report.getTestsFailed() + " failed.");

            if (onComplete != null) {
                onComplete.accept(report);
            }

        } catch (Exception e) {
            log("A critical error occurred during test execution: " + e.getMessage());
            e.printStackTrace();
            // Create a fallback report for critical failures
            if (onComplete != null) {
                // Populate report with whatever partial data we have, or create a new one
                 if(report.getTestCaseResults().isEmpty()) {
                    TestCaseResult fallbackResult = new TestCaseResult("Critical Failure");
                    fallbackResult.setStatus(StepStatus.FAIL);
                    fallbackResult.addStepResult(new TestStepResult("Execution failed", StepStatus.FAIL, 0, e.getMessage(), null));
                    report.addTestCaseResult(fallbackResult);
                }
                report.calculateSummary();
                onComplete.accept(report);
            }
        } finally {
            driver = context.getDriver();
            if (driver != null) {
                driver.quit();
                log("Browser closed.");
            }
        }
    }
}