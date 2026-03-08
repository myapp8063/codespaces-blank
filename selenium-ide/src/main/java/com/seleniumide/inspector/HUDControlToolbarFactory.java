package com.seleniumide.inspector;

import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestStep;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class HUDControlToolbarFactory {

    private static final Logger logger = LoggerFactory.getLogger(HUDControlToolbarFactory.class);

    private final InspectorHUDController controller;

    public HUDControlToolbarFactory(InspectorHUDController controller) {
        this.controller = controller;
    }

    public ToolBar create() {
        ToolBar toolbar = new ToolBar();

        Button inspectButton = new Button("Inspect");
        inspectButton.setOnAction(event -> {
            if (controller.getElementInspector() != null) {
                controller.getElementInspector().reinitializeInspector();
            }
        });

        Button stepBackButton = new Button("Step Back");
        stepBackButton.setOnAction(e -> controller.getHudTestStepManager().stepBackward());

        Button runButton = new Button("Run");
        runButton.setOnAction(e -> {
            TestCase originalTestCase = controller.getHudTestStepManager().getInMemoryTestCase();
            TestStep activeStep = controller.getHudTestStepManager().getActiveStep();

            if (originalTestCase != null && activeStep != null) {
                if (controller.getElementInspector() == null || controller.getElementInspector().getDriver() == null) {
                    logger.error("No active WebDriver session found. Cannot execute test.");
                    return; // Exit if no driver is available
                }

                java.util.List<TestStep> flattenedSteps = controller.getHudTestStepManager().getFlattenedSteps();
                TestCase executionTestCase = new TestCase();
                executionTestCase.getSteps().addAll(flattenedSteps);
                executionTestCase.setTitle(originalTestCase.getTitle());

                int startIndex = flattenedSteps.indexOf(activeStep);

                if (startIndex != -1) {
                    controller.getHudTestExecutor().execute(executionTestCase, startIndex, (step, result) -> {
                        Platform.runLater(() -> {
                            controller.getHudTestStepManager().setStepStatus(step, result.getStatus());
                        });
                    }, controller.getElementInspector().getDriver());
                } else {
                    logger.warn("Active step not found in the flattened execution list. Cannot run.");
                }
            }
        });

        Button stepForwardButton = new Button("Step Forward");
        stepForwardButton.setOnAction(e -> controller.getHudTestStepManager().stepForward());

        toolbar.getItems().addAll(inspectButton, stepBackButton, runButton, stepForwardButton);
        return toolbar;
    }
}