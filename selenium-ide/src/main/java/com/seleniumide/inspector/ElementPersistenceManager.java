package com.seleniumide.inspector;

import com.seleniumide.model.pom.ElementLocator;
import com.seleniumide.model.pom.PageObjectManager;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import com.seleniumide.model.testcase.TestStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Collections;

public class ElementPersistenceManager {

    private static final Logger logger = LoggerFactory.getLogger(ElementPersistenceManager.class);
    private final InspectorHUDController controller;

    public ElementPersistenceManager(InspectorHUDController controller) {
        this.controller = controller;
    }

    public void persistStep(TestStep testStep) {
        logger.info("5. persistStep in ElementPersistenceManager triggered for step: {}", testStep.getTitle());

        // Extract locator info from the TestStep itself
        String elementName = testStep.getTitle();
        String fullLocator = testStep.getOrCreateParameter("target").getParameterValue().getValue();
        String locatorType = "";
        String locatorValue = "";
        if (fullLocator != null && fullLocator.contains("=")) {
            String[] parts = fullLocator.split("=", 2);
            locatorType = parts[0];
            locatorValue = parts[1];
        } else {
            logger.warn("Could not parse locator from TestStep target: {}", fullLocator);
        }

        // 1. Persist the Element Locator to the Page Object file
        File pageObjectFile = getSelectedPageObjectFile();
        if (pageObjectFile != null && !elementName.isEmpty() && !locatorType.isEmpty()) {
            ElementLocator newLocator = new ElementLocator(elementName, locatorType, locatorValue);
            logger.info("6a. Persisting locator to Page Object file: {}", pageObjectFile.getAbsolutePath());
            persistLocator(newLocator, pageObjectFile);
        } else {
            logger.warn("No Page Object file selected, or locator info is incomplete. Cannot save element locator.");
        }

        // 2. Persist the Test Step to the Test Case file
        File testCaseFile = getSelectedTestCaseFile();
        if (testCaseFile != null) {
            TestCase testCase = controller.getHudTestStepManager().getInMemoryTestCase();
            if (testCase != null) {
                logger.info("6b. Persisting test case to file: {}", testCaseFile.getAbsolutePath());
                // The test step is already added to the in-memory test case by HUDTestStepManager
                persistTestCase(testCase, testCaseFile);
            }
        } else {
            logger.warn("No Test Case file selected. Cannot save test step.");
        }
    }

    private void persistLocator(ElementLocator locator, File pageObjectFile) {
        try {
            // Attempt to auto-save directly to the file
            PageObjectManager.addElementsToPageObject(pageObjectFile, Collections.singletonList(locator));
            logger.info("Auto-saved locator '{}' to {}", locator.getName(), pageObjectFile.getName());
            // Ensure it's not marked as dirty if a previous attempt failed
            DirtyFilesManager.getInstance().markAsClean(pageObjectFile);

        } catch (Exception e) {
            logger.error("Auto-save failed for locator '{}' to {}. Adding to pending list.", locator.getName(), pageObjectFile.getName(), e);

            // If auto-save fails, add to in-memory pending list and mark as dirty
            controller.getHudFileManager().addPendingLocator(pageObjectFile.getAbsolutePath(), locator);
            DirtyFilesManager.getInstance().markAsDirty(pageObjectFile);
        }
    }

    private void persistTestCase(TestCase testCase, File testCaseFile) {
        try {
            // Attempt to auto-save directly to the file
            TestModelManager.saveToFile(testCase, testCaseFile);
            logger.info("Auto-saved test case to {}", testCaseFile.getName());
            // Ensure it's not marked as dirty if a previous attempt failed
            DirtyFilesManager.getInstance().markAsClean(testCaseFile);

        } catch (Exception e) {
            logger.error("Auto-save failed for test case {}. Marking as dirty.", testCaseFile.getName(), e);

            // If auto-save fails, just mark the file as dirty.
            // The in-memory model is already held by HUDTestStepManager.
            DirtyFilesManager.getInstance().markAsDirty(testCaseFile);
        }
    }

    private File getSelectedPageObjectFile() {
        if (controller.getPageObjectFileSelector() != null) {
            String path = controller.getPageObjectFileSelector().getSelectedFile();
            if (path != null && !path.isEmpty()) {
                return new File(path);
            }
        }
        return null;
    }

    private File getSelectedTestCaseFile() {
        if (controller.getTestcaseFileSelector() != null) {
            String path = controller.getTestcaseFileSelector().getSelectedFile();
            if (path != null && !path.isEmpty()) {
                return new File(path);
            }
        }
        return null;
    }
}