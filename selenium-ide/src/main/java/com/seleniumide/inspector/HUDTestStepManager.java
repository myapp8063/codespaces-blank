package com.seleniumide.inspector;

import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.StepStatus;
import javafx.application.Platform;
import javafx.scene.control.TreeItem;
import org.slf4j.Logger;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class HUDTestStepManager {

    private static final Logger logger = LoggerFactory.getLogger(HUDTestStepManager.class);
    private final InspectorHUDController controller;
    private TestCase inMemoryTestCase;
    private static TestStep clipboardStep;
    private TestStep activeStep;
    private TestStep activeOnPageStep; // Track the current OnPage context step for nested elements
    private final Map<String, StepStatus> stepStatusMap = new HashMap<>();

    public HUDTestStepManager(InspectorHUDController controller) {
        this.controller = controller;
    }

    public TestCase getInMemoryTestCase() {
        return inMemoryTestCase;
    }

    public void loadTestCaseIntoMemory(String testCasePath) {
        if (testCasePath != null && !testCasePath.isEmpty()) {
            try {
                inMemoryTestCase = TestModelManager.loadFromFile(new File(testCasePath));
            } catch (Exception e) {
                logger.error("Could not load initial test case into memory: " + testCasePath, e);
                inMemoryTestCase = new TestCase(); // Fallback to an empty test case
            }
        } else {
            inMemoryTestCase = new TestCase();
        }
        refreshTreeView();
    }

    public void addOrUpdateStep(TestStep stepToUpdate) {
        if (inMemoryTestCase == null) {
            logger.warn("Cannot add or update a step, no test case is loaded in memory. Loading now.");
            loadTestCaseIntoMemory(controller.getTestcaseFileSelector().getSelectedFile());
            if (inMemoryTestCase == null) {
                logger.error("Failed to load or create a test case. Aborting step add/update.");
                return;
            }
        }

        boolean stepFound = false;
        // Check if the step already exists and update it
        for (int i = 0; i < inMemoryTestCase.getSteps().size(); i++) {
            if (inMemoryTestCase.getSteps().get(i).getGuid().equals(stepToUpdate.getGuid())) {
                inMemoryTestCase.getSteps().set(i, stepToUpdate);
                stepFound = true;
                logger.debug("Updated existing step in memory: {}", stepToUpdate.getTitle());
                break;
            }
        }

        // If it's a new step, add it
        if (!stepFound) {
            // If it's an element action and there's an active "On Page" step, nest it
            if (activeOnPageStep != null && !"com.seleniumide.core.Connect".equals(stepToUpdate.getApiId()) && !"com.seleniumide.core.Navigate".equals(stepToUpdate.getApiId())) {
                if (activeOnPageStep.getNestedSteps().isEmpty()) {
                    activeOnPageStep.getNestedSteps().add(new com.seleniumide.model.testcase.NestedSteps());
                }
                activeOnPageStep.getNestedSteps().get(0).getSteps().add(stepToUpdate);
                logger.debug("Added new nested step to memory under '{}': {}", activeOnPageStep.getTitle(), stepToUpdate.getTitle());
            } else {
                // Otherwise, add it as a root-level step
                inMemoryTestCase.getSteps().add(stepToUpdate);
                logger.debug("Added new root step to memory: {}", stepToUpdate.getTitle());
            }
        }

        refreshTreeView();
        markAssociatedFilesAsDirty();
    }

    public void addStep(TestStep parent, TestStep child) {
        logger.info("[ADD_STEP] Attempting to add step '{}' to parent '{}'", (child != null ? child.getTitle() : "null"), (parent != null ? parent.getTitle() : "null"));
        if (child == null) {
            logger.warn("[ADD_STEP] Child step is null. Aborting.");
            return;
        }

        if (parent != null) {
            // Add as a nested child step
            if (parent.getNestedSteps().isEmpty()) {
                parent.getNestedSteps().add(new com.seleniumide.model.testcase.NestedSteps());
                logger.info("[ADD_STEP] Created new NestedSteps container for parent '{}'", parent.getTitle());
            }
            parent.getNestedSteps().get(0).getSteps().add(child);
            logger.info("[ADD_STEP] Successfully added child '{}' to parent '{}'", child.getTitle(), parent.getTitle());

            refreshTreeView();
            markAssociatedFilesAsDirty();
        } else {
            logger.info("[ADD_STEP] No parent provided. Adding as a root-level step.");
            // Add as a root-level step
            addOrUpdateStep(child);
        }
    }
    public List<TestStep> getFlattenedSteps() {
        List<TestStep> flattenedList = new ArrayList<>();
        if (inMemoryTestCase != null) {
            for (TestStep step : inMemoryTestCase.getSteps()) {
                flattenedList.add(step);
                if (step.getNestedSteps() != null && !step.getNestedSteps().isEmpty()) {
                    for (com.seleniumide.model.testcase.NestedSteps nestedStepContainer : step.getNestedSteps()) {
                        flattenedList.addAll(nestedStepContainer.getSteps());
                    }
                }
            }
        }
        return flattenedList;
    }

    private void markAssociatedFilesAsDirty() {
        String testCasePath = controller.getTestcaseFileSelector().getSelectedFile();
        if (testCasePath != null && !testCasePath.isEmpty()) {
            DirtyFilesManager.getInstance().markAsDirty(new File(testCasePath));
            logger.debug("Marked test case {} as dirty.", testCasePath);
        }

        String pageObjectPath = controller.getPageObjectFileSelector().getSelectedFile();
        if (pageObjectPath != null && !pageObjectPath.isEmpty()) {
            DirtyFilesManager.getInstance().markAsDirty(new File(pageObjectPath));
            logger.debug("Marked page object {} as dirty.", pageObjectPath);
        }
    }

    public void refreshTreeView() {
        logger.info("[REFRESH_TREE] Refreshing TreeView.");
        if (controller.getCapturedElementsTree() != null) {
            TreeItem<Object> root = new TreeItem<>("Test Steps");
            root.setExpanded(true);
            if (inMemoryTestCase != null) {
                logger.info("[REFRESH_TREE] In-memory test case has {} root steps.", inMemoryTestCase.getSteps().size());
                for (TestStep step : inMemoryTestCase.getSteps()) {
                    TreeItem<Object> stepItem = new TreeItem<>(step);
                    root.getChildren().add(stepItem);
                    logger.info("[REFRESH_TREE] Added root step to tree: {}", step.getTitle());
                    
                    // Add nested steps as children if any
                    if (step.getNestedSteps() != null && !step.getNestedSteps().isEmpty()) {
                        logger.info("[REFRESH_TREE] Step '{}' has nested steps.", step.getTitle());
                        for (com.seleniumide.model.testcase.NestedSteps nestedStepContainer : step.getNestedSteps()) {
                            for (TestStep nestedStep : nestedStepContainer.getSteps()) {
                                TreeItem<Object> nestedItem = new TreeItem<>(nestedStep);
                                stepItem.getChildren().add(nestedItem);
                                logger.info("[REFRESH_TREE] Added nested step '{}' to parent '{}'", nestedStep.getTitle(), step.getTitle());
                            }
                        }
                    }
                }
            } else {
                 logger.warn("[REFRESH_TREE] In-memory test case is null.");
            }
            Platform.runLater(() -> {
                controller.getCapturedElementsTree().setRoot(root);
                logger.info("[REFRESH_TREE] Set new root on TreeView on FX thread.");
            });
        } else {
            logger.warn("[REFRESH_TREE] Captured elements tree is null.");
        }
    }
    
    public void moveStep(TestStep draggedStep, TreeItem<Object> dropTargetItem, double y, double cellHeight) {
        TreeItem<Object> oldParentItem = findParent(controller.getCapturedElementsTree().getRoot(), draggedStep);

        if (oldParentItem != null) {
            if (oldParentItem.getValue() instanceof TestStep) {
                ((TestStep) oldParentItem.getValue()).getNestedSteps().get(0).getSteps().remove(draggedStep);
            } else {
                inMemoryTestCase.getSteps().remove(draggedStep);
            }
        }

        Object dropTargetValue = dropTargetItem.getValue();
        TreeItem<Object> newParentItem = dropTargetItem.getParent();
        
        if (newParentItem == null) {
            logger.warn("Cannot move step to a null parent.");
            return;
        }

        int targetIndexInNewParent = newParentItem.getChildren().indexOf(dropTargetItem);

        if (y < cellHeight / 3) { // Drop Above
            if (newParentItem.getValue() instanceof TestStep) {
                ((TestStep) newParentItem.getValue()).getNestedSteps().get(0).getSteps().add(targetIndexInNewParent, draggedStep);
            } else {
                inMemoryTestCase.getSteps().add(targetIndexInNewParent, draggedStep);
            }
        } else if (y > cellHeight * 2 / 3) { // Drop Below
            if (newParentItem.getValue() instanceof TestStep) {
                ((TestStep) newParentItem.getValue()).getNestedSteps().get(0).getSteps().add(targetIndexInNewParent + 1, draggedStep);
            } else {
                inMemoryTestCase.getSteps().add(targetIndexInNewParent + 1, draggedStep);
            }
        } else { // Drop Onto
            if (dropTargetValue instanceof TestStep) {
                TestStep targetStep = (TestStep) dropTargetValue;
                if (targetStep.getNestedSteps().isEmpty()) {
                    targetStep.getNestedSteps().add(new com.seleniumide.model.testcase.NestedSteps());
                }
                targetStep.getNestedSteps().get(0).getSteps().add(draggedStep);
            }
        }
        
        refreshTreeView();
    }
    
    private TreeItem<Object> findParent(TreeItem<Object> root, TestStep stepToFind) {
        for (TreeItem<Object> child : root.getChildren()) {
            if (child.getValue().equals(stepToFind)) {
                return root; // Found the parent
            }
            // Recursively search in children
            TreeItem<Object> found = findParent(child, stepToFind);
            if (found != null) {
                return found;
            }
        }
        return null; // Not found
    }

    public void copyStep() {
        TreeItem<Object> selectedItem = controller.getCapturedElementsTree().getSelectionModel().getSelectedItem();
        if (selectedItem != null && selectedItem.getValue() instanceof TestStep) {
            clipboardStep = new TestStep((TestStep) selectedItem.getValue());
        }
    }

    public void pasteStep() {
        if (clipboardStep != null) {
            TreeItem<Object> selectedItem = controller.getCapturedElementsTree().getSelectionModel().getSelectedItem();
            TreeItem<Object> parent = (selectedItem != null) ? selectedItem.getParent() : controller.getCapturedElementsTree().getRoot();
            if (parent != null) {
                int index = (selectedItem != null) ? parent.getChildren().indexOf(selectedItem) + 1 : parent.getChildren().size();
                parent.getChildren().add(index, new TreeItem<>(new TestStep(clipboardStep)));
            }
        }
    }

    public void duplicateStep() {
        TreeItem<Object> selectedItem = controller.getCapturedElementsTree().getSelectionModel().getSelectedItem();
        if (selectedItem != null && selectedItem.getValue() instanceof TestStep) {
            TreeItem<Object> parent = selectedItem.getParent();
            if (parent != null) {
                int index = parent.getChildren().indexOf(selectedItem) + 1;
                parent.getChildren().add(index, new TreeItem<>(new TestStep((TestStep) selectedItem.getValue())));
            }
        }
    }

    public void removeStep() {
        TreeItem<Object> selectedItem = controller.getCapturedElementsTree().getSelectionModel().getSelectedItem();
        if (selectedItem != null && selectedItem.getParent() != null) {
            Object value = selectedItem.getValue();
            if (value instanceof TestStep) {
                inMemoryTestCase.getSteps().remove(value);
            }
            selectedItem.getParent().getChildren().remove(selectedItem);
            logger.debug("Removed step from memory and tree.");
            markAssociatedFilesAsDirty();
        }
    }

    public void showStepsUI() {
        if (controller.getCenterPanelContainer() != null && !controller.getCenterPanelContainer().getChildren().isEmpty()) {
            // Assume the main view (the ScrollPane containing the TreeView) is the first child
            controller.getCenterPanelContainer().getChildren().get(0).setVisible(true);
            controller.getCenterPanelContainer().getChildren().get(0).setManaged(true);
            logger.debug("Made main steps UI visible.");
        }
    }

    public void setActiveStep(TestStep step) {
        this.activeStep = step;
        refreshTreeView();
    }

    public TestStep getActiveStep() {
        return activeStep;
    }

    public void stepForward() {
        if (inMemoryTestCase != null && activeStep != null) {
            int currentIndex = inMemoryTestCase.getSteps().indexOf(activeStep);
            if (currentIndex < inMemoryTestCase.getSteps().size() - 1) {
                setActiveStep(inMemoryTestCase.getSteps().get(currentIndex + 1));
            }
        }
    }

    public void stepBackward() {
        if (inMemoryTestCase != null && activeStep != null) {
            int currentIndex = inMemoryTestCase.getSteps().indexOf(activeStep);
            if (currentIndex > 0) {
                setActiveStep(inMemoryTestCase.getSteps().get(currentIndex - 1));
            }
        }
    }

    public void setStepStatus(TestStep step, StepStatus status) {
        if (step != null) {
            stepStatusMap.put(step.getGuid(), status);
            refreshTreeView();
        }
    }

    public StepStatus getStepStatus(TestStep step) {
        return step != null ? stepStatusMap.get(step.getGuid()) : null;
    }

    public void clearAllStepStatus() {
        stepStatusMap.clear();
        refreshTreeView();
    }

    public TestStep getActiveOnPageStep() {
        return activeOnPageStep;
    }

    public void setActiveOnPageStep(TestStep onPageStep) {
        this.activeOnPageStep = onPageStep;
        logger.debug("Active OnPage step set to: {}", onPageStep != null ? onPageStep.getTitle() : "null");
    }
}