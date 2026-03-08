package com.seleniumide.inspector;

import com.seleniumide.keyword.KeywordRegistry;
import com.seleniumide.model.pom.ElementLocator;
import com.seleniumide.model.testcase.TestStep;
import javafx.application.Platform;
import javafx.scene.control.TreeItem;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HUDInlineEditing {

    private static final Logger logger = LoggerFactory.getLogger(HUDInlineEditing.class);

    private final InspectorHUDController controller;
    private final KeywordRegistry keywordRegistry;
    private ElementEditingPanelInline currentEditingPanel;

    public HUDInlineEditing(InspectorHUDController controller, KeywordRegistry keywordRegistry) {
        this.controller = controller;
        this.keywordRegistry = keywordRegistry;
    }

    public void showInlineEditingMode(TestStep testStep, ElementLocator locator) {
        logger.info("1. showInlineEditingMode called for step: {}", testStep.getTitle());
        // Run on FX Application Thread since this may be called from background threads
        Platform.runLater(() -> {
            if (currentEditingPanel != null) {
                controller.getCenterPanelContainer().getChildren().remove(currentEditingPanel);
            }

            // Check if there's an active OnPage step set - captured elements should be children of it
            TestStep parentOnPageStep = controller.getHudTestStepManager().getActiveOnPageStep();
            
            if (parentOnPageStep == null) {
                // Fallback: check if an "On Page" (Connect) step is selected in tree
                TreeItem<Object> selectedItem = controller.getCapturedElementsTree().getSelectionModel().getSelectedItem();
                if (selectedItem != null && selectedItem.getValue() instanceof TestStep) {
                    TestStep selectedStep = (TestStep) selectedItem.getValue();
                    if ("com.seleniumide.core.Connect".equals(selectedStep.getApiId())) {
                        parentOnPageStep = selectedStep;
                        logger.info("On Page step found from selection - captured elements will be saved as children");
                    }
                }
            }
            
            if (parentOnPageStep != null) {
                logger.info("Active OnPage step found - captured elements will be saved as children of: {}", parentOnPageStep.getTitle());
            }

            // Store parent On Page step for use in save callback
            final TestStep finalParentOnPageStep = parentOnPageStep;

            currentEditingPanel = new ElementEditingPanelInline(
                    controller,
                    testStep,
                    locator,
                    (updatedStep) -> {
                       logger.info("[SAVE_CALLBACK] 3. Save callback received in HUDInlineEditing for step: {}", updatedStep.getTitle());
                       if (updatedStep != null) {
                          // 1. Add the step, passing the parent step if it exists.
                          // The TestStepManager will handle whether it's a root step or a nested step.
                          logger.info("[SAVE_CALLBACK] 3a. Adding step to test case via HUDTestStepManager with parent: {}", (finalParentOnPageStep != null ? finalParentOnPageStep.getTitle() : "null"));
                          controller.getHudTestStepManager().addStep(finalParentOnPageStep, updatedStep);

                          // 2. Trigger the save action in the main controller to persist the step
                          logger.info("[SAVE_CALLBACK] 3b. Triggering saveStep in InspectorHUDController.");
                          controller.saveStep(updatedStep);
                       }
                       // 3. Hide the editing panel and show the main steps UI
                       hideInlineEditingMode();
                   },
                    (v) -> hideInlineEditingMode(), // Cancel action
                    new ElementValidator(controller.getElementInspector().getDriver()),
                    keywordRegistry,
                    controller.getPageObjectFileSelector()
            );

            logger.info("Showing inline editing mode for step: {}", testStep.getTitle());

            // Find the centerPanel (first child in container)
            if (controller.getCenterPanelContainer().getChildren().size() > 0) {
                controller.getCenterPanelContainer().getChildren().get(0).setVisible(false);
                controller.getCenterPanelContainer().getChildren().get(0).setManaged(false);
            }
            
            // Add the editing panel
            controller.getCenterPanelContainer().getChildren().add(currentEditingPanel);
            VBox.setVgrow(currentEditingPanel, Priority.ALWAYS);
        });
    }

    private void hideInlineEditingMode() {
        logger.info("Hiding inline editing mode.");

        if (currentEditingPanel != null) {
            controller.getCenterPanelContainer().getChildren().remove(currentEditingPanel);
            currentEditingPanel = null;
        }

        // Restore the main steps view
        controller.getHudTestStepManager().showStepsUI();
    }
}