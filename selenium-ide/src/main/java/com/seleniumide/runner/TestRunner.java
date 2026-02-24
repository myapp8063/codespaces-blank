package com.seleniumide.runner;

import com.seleniumide.model.testcase.TestCase;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;

public class TestRunner implements Runnable {

    private final List<TestCase> testCases;
    private final TestExecutor testExecutor;
    private final Properties config;
    private final Consumer<TestExecutionReport> onComplete;
    private final Consumer<String> logger;

    public TestRunner(List<TestCase> testCases, TestExecutor testExecutor, Properties config, Consumer<TestExecutionReport> onComplete, Consumer<String> logger) {
        this.testCases = testCases;
        this.testExecutor = testExecutor;
        this.config = config;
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
        try {
            // Set the loaded config properties as system properties for the test context
            config.forEach((key, value) -> System.setProperty((String) key, (String) value));

            log("Starting test execution for " + testCases.size() + " test case(s).");

            for (TestCase testCase : testCases) {
                log("Executing test case: " + testCase.getTitle());
                TestCaseResult result = testExecutor.execute(testCase);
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
            // Clean up system properties
            config.keySet().forEach(key -> System.clearProperty((String) key));
        }
    }
}