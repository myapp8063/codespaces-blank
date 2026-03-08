package com.seleniumide.runner;

import com.seleniumide.keyword.Keyword;
import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestStep;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import com.seleniumide.model.testcase.TestModelManager;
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
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

public class TestExecutor {

    private static final Logger logger = LoggerFactory.getLogger(TestExecutor.class);
    private final KeywordRegistry keywordRegistry;
    private TestContext context;
    private final AtomicBoolean isPaused = new AtomicBoolean(false);
    private final AtomicBoolean isStopped = new AtomicBoolean(false);
    private final AtomicInteger currentStepIndex = new AtomicInteger(0);

    public TestExecutor(KeywordRegistry keywordRegistry) {
        this.keywordRegistry = keywordRegistry;
    }

    public void setContext(TestContext context) {
        this.context = context;
    }

    public TestContext getContext() {
        return context;
    }


    public void runTests(String testCasePath, java.util.function.Consumer<String> progressReporter) {
        new Thread(() -> {
            TestContext context = new TestContext();
            try {
                File testFile = new File(testCasePath);
                TestCase testCase = TestModelManager.loadFromFile(testFile);
                TestCaseResult result = this.execute(testCase, context);

                final String summary = String.format("[INFO] Test run finished. Total Steps: %d, Passed: %d, Failed: %d. Duration: %.2f sec",
                        result.getStepResults().size(),
                        result.getStepResults().stream().filter(r -> r.getStatus() == StepStatus.PASS).count(),
                        result.getStepResults().stream().filter(r -> r.getStatus() == StepStatus.FAIL).count(),
                        result.getDuration() / 1000.0);
                progressReporter.accept(summary);

            } catch (Exception e) {
                final String errorMessage = "[ERROR] An unexpected error occurred during test execution: " + e.getMessage();
                logger.error(errorMessage, e);
                progressReporter.accept(errorMessage);
            } finally {
                if (context.getDriver() != null) {
                    context.getDriver().quit();
                    progressReporter.accept("[INFO] Browser closed.");
                }
            }
        }).start();
    }

    public void stopExecution() {
        isStopped.set(true);
        // Do not quit the driver here, as the HUD manages it.
    }

    public void pauseExecution() {
        isPaused.set(true);
    }

    public void resumeExecution() {
        isPaused.set(false);
        synchronized (this) {
            notify();
        }
    }

    public void stepForward(TestCase testCase) {
        if (currentStepIndex.get() < testCase.getSteps().size()) {
            executeStep(testCase.getSteps().get(currentStepIndex.getAndIncrement()));
        }
    }

    public void stepBackward() {
        if (currentStepIndex.get() > 0) {
            currentStepIndex.getAndDecrement();
        }
    }

    public TestCaseResult execute(TestCase testCase, TestContext context) {
        return execute(testCase, context, 0, null);
    }

    public TestCaseResult execute(TestCase testCase, TestContext context, int startStepIndex, BiConsumer<TestStep, TestStepResult> stepCallback) {
        this.context = context;
        TestCaseResult testCaseResult = new TestCaseResult(testCase.getTitle());
        long startTime = System.currentTimeMillis();

        isStopped.set(false);
        isPaused.set(false);
        currentStepIndex.set(startStepIndex);

        List<TestStep> steps = testCase.getSteps();
        while (currentStepIndex.get() < steps.size() && !isStopped.get()) {
            synchronized (this) {
                while (isPaused.get()) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        logger.error("Test execution interrupted", e);
                        break;
                    }
                }
            }

            TestStep step = steps.get(currentStepIndex.get());
            if (step == null) {
                logger.warn("Encountered a null test step at index {}. Skipping.", currentStepIndex.get());
                currentStepIndex.incrementAndGet();
                continue;
            }
            TestStepResult stepResult = executeStep(step);
            testCaseResult.addStepResult(stepResult);
            
            if (stepCallback != null) {
                stepCallback.accept(step, stepResult);
            }

            currentStepIndex.incrementAndGet();

            if (stepResult.getStatus() == StepStatus.FAIL) {
                break; // Stop on failure
            }
        }

        long endTime = System.currentTimeMillis();
        testCaseResult.setDuration(endTime - startTime);
        return testCaseResult;
    }

    public TestStepResult executeSingleStep(TestStep step) {
        long startTime = System.currentTimeMillis();
        String screenshotPath = null;
        String errorMessage = null;
        StepStatus status = StepStatus.PASS;

        Keyword keyword = keywordRegistry.getKeyword(step.getApiId());
        if (keyword != null) {
            try {
                logger.info("Executing single step: {}", step.getTitle());
                keyword.execute(context, step);
            } catch (Exception e) {
                logger.error("Failed to execute step: {}", step.getTitle(), e);
                status = StepStatus.FAIL;
                errorMessage = e.getMessage();
                screenshotPath = takeScreenshot(context.getDriver());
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

    public TestStepResult executeStep(TestStep step) {
        return executeSingleStep(step);
    }

    private String takeScreenshot(WebDriver driverToUse) {
        if (driverToUse instanceof TakesScreenshot) {
            File screenshotFile = ((TakesScreenshot) driverToUse).getScreenshotAs(OutputType.FILE);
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