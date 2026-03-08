package com.seleniumide.inspector;

import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.model.testcase.TestStep;
import javafx.application.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import com.seleniumide.model.pom.ElementLocator;

public class HUDEventHandlers {

    private static final Logger logger = LoggerFactory.getLogger(HUDEventHandlers.class);

    private final InspectorHUDController controller;

    public HUDEventHandlers(InspectorHUDController controller) {
        this.controller = controller;
    }

    public void launchBrowser(String url, Consumer<ElementLocator> onElementCaptured) {
        if (controller.getElementInspector() != null) {
            logger.info("Launching browser and starting inspection for URL: {}", url);
            
            // Launch and Navigate steps are no longer created automatically.
            // The user is expected to add them manually from the IDE.

            // The OnPage step is now managed by the TestStepManager
            
            controller.getElementInspector().startPersistent(
                    url,
                    onElementCaptured,
                    controller.getHudStage()
            );
        }
    }

    public void stopInspection() {
        if (controller.getElementInspector() != null) {
            controller.getElementInspector().stop();
            logger.info("Inspection stopped.");
        }
    }

    public void loadTestStepsFromFile(String filePath) {
        Platform.runLater(() -> {
            try {
                File testCaseFile = new File(filePath);
                if (testCaseFile.exists()) {
                    TestCase testCase = TestModelManager.loadFromFile(testCaseFile);
                    controller.getCapturedElementsTree().getRoot().setValue(testCase.getTitle());
                    controller.getCapturedElementsTree().getRoot().getChildren().clear();

                    Map<String, javafx.scene.control.TreeItem<Object>> pageObjectNodes = new HashMap<>();

                    for (TestStep step : testCase.getSteps()) {
                        String pageObjectFileName = getPageObjectFileFromStep(step);
                        if (pageObjectFileName != null) {
                            javafx.scene.control.TreeItem<Object> pageNode = pageObjectNodes.computeIfAbsent(pageObjectFileName, k -> {
                                javafx.scene.control.TreeItem<Object> item = new javafx.scene.control.TreeItem<>(new File(k).getName());
                                return item;
                            });
                            pageNode.getChildren().add(new javafx.scene.control.TreeItem<>(step));
                            if (!controller.getCapturedElementsTree().getRoot().getChildren().contains(pageNode)) {
                                controller.getCapturedElementsTree().getRoot().getChildren().add(pageNode);
                            }
                        } else {
                            controller.getCapturedElementsTree().getRoot().getChildren().add(new javafx.scene.control.TreeItem<>(step));
                        }
                    }
                    controller.getCapturedElementsTree().refresh();
                    logger.info("Loaded {} steps from test case: {}", testCase.getSteps().size(), testCase.getTitle());
                }
            } catch (Exception e) {
                logger.error("Failed to load test steps from file: {}", filePath, e);
                controller.getHudUIManager().updateStatus("Error loading test case: " + e.getMessage(), true);
            }
        });
    }

    private String getPageObjectFileFromStep(TestStep step) {
        if (step.getParameters() != null) {
            for (com.seleniumide.model.testcase.Parameter param : step.getParameters()) {
                if ("pageObject".equalsIgnoreCase(param.getId()) && param.getParameterValue() != null) {
                    return param.getParameterValue().getValue();
                }
            }
        }
        return null;
    }
}