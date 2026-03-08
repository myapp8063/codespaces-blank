package com.seleniumide.inspector;

import com.seleniumide.keyword.Keyword;
import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.TestContext;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HUDTestExecutor {

    private static final Logger logger = LoggerFactory.getLogger(HUDTestExecutor.class);
    private final KeywordRegistry keywordRegistry;

    public HUDTestExecutor(KeywordRegistry keywordRegistry) {
        this.keywordRegistry = keywordRegistry;
    }

    public void executeSingleStep(TestStep step, WebDriver driver) {
        if (driver == null) {
            logger.error("WebDriver is not available. Cannot execute step.");
            return;
        }

        TestContext context = new TestContext();
        context.setDriver(driver);

        Keyword keyword = keywordRegistry.getKeyword(step.getApiId());
        if (keyword != null) {
            try {
                logger.info("Executing single step from HUD: {}", step.getTitle());
                keyword.execute(context, step);
            } catch (Exception e) {
                logger.error("Failed to execute step from HUD: {}", step.getTitle(), e);
            }
        } else {
            logger.warn("No keyword found for apiId: {}", step.getApiId());
        }
    }

    public void execute(com.seleniumide.model.testcase.TestCase testCase, int startIndex, java.util.function.BiConsumer<TestStep, com.seleniumide.runner.TestStepResult> stepCallback, WebDriver driver) {
        new Thread(() -> {
            com.seleniumide.runner.TestContext context = new com.seleniumide.runner.TestContext();
            context.setDriver(driver);
            com.seleniumide.runner.TestExecutor executor = new com.seleniumide.runner.TestExecutor(keywordRegistry);
            executor.setContext(context);

            java.util.List<TestStep> steps = testCase.getSteps();
            for (int i = startIndex; i < steps.size(); i++) {
                TestStep step = steps.get(i);
                com.seleniumide.runner.TestStepResult result = executor.executeStep(step);
                if (stepCallback != null) {
                    javafx.application.Platform.runLater(() -> stepCallback.accept(step, result));
                }
                if (result.getStatus() == com.seleniumide.runner.StepStatus.FAIL) {
                    break;
                }
            }
        }).start();
    }
}