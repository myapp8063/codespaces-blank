package com.seleniumide.inspector;

import com.seleniumide.model.pom.ElementLocator;
import com.seleniumide.model.pom.PageObject;
import com.seleniumide.model.pom.PageObjectManager;
import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.model.testcase.TestModelManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HUDFileManager {

    private static final Logger logger = LoggerFactory.getLogger(HUDFileManager.class);

    private final InspectorHUDController controller;
    private final Map<String, List<ElementLocator>> pendingLocators = new HashMap<>();

    public HUDFileManager(InspectorHUDController controller) {
        this.controller = controller;
    }

    public PageObject getPageObject(File file) {
        try {
            // This method will be fixed in PageObjectManager
            return PageObjectManager.loadPageObject(file);
        } catch (Exception e) {
            logger.error("Error loading page object from file: {}", file.getAbsolutePath(), e);
            return new PageObject();
        }
    }

    public void addPendingLocator(String filePath, ElementLocator locator) {
        pendingLocators.computeIfAbsent(filePath, k -> new ArrayList<>()).add(locator);
        logger.debug("Added pending locator '{}' for file {}", locator.getName(), filePath);
    }

    public Map<String, List<ElementLocator>> getPendingLocators() {
        return pendingLocators;
    }

    public void clearPendingLocatorsForFile(String filePath) {
        if (pendingLocators.containsKey(filePath)) {
            pendingLocators.get(filePath).clear();
            logger.debug("Cleared all pending locators for file {}", filePath);
        }
    }

    public void createNewTestcaseFile(String name) {
        File projectDir = controller.getProjectDirectory();
        if (projectDir == null) return;
        File file = new File(projectDir, "src/test/java/com/example/tests/" + name + ".utstest");
        try {
            file.getParentFile().mkdirs();
            if (file.createNewFile()) {
                TestCase newTestCase = new TestCase();
                newTestCase.setName(name);

                // Add default steps: Launch, Navigate, OnPage
                TestStep launchStep = new TestStep();
                launchStep.setApiId("com.seleniumide.core.Launch");
                launchStep.setTitle("Launch Browser");
                newTestCase.getSteps().add(launchStep);

                TestStep navigateStep = new TestStep();
                navigateStep.setApiId("com.seleniumide.core.Navigate");
                navigateStep.setTitle("Navigate to URL");
                navigateStep.getOrCreateParameter("url").getParameterValue().setValue("https://www.google.com");
                newTestCase.getSteps().add(navigateStep);

                TestStep onPageStep = new TestStep();
                onPageStep.setApiId("com.seleniumide.core.Connect");
                onPageStep.setTitle("On Page - Main");
                onPageStep.getOrCreateParameter("Connection Name").getParameterValue().setValue("Default");
                onPageStep.getOrCreateParameter("Page Object").getParameterValue().setValue("");
                newTestCase.getSteps().add(onPageStep);

                TestModelManager.saveToFile(newTestCase, file);
                logger.info("Created new test case with default steps: {}", file.getAbsolutePath());
                if (controller.getTestcaseFileSelector() != null) {
                    controller.getTestcaseFileSelector().addFile(file.getAbsolutePath());
                    controller.getTestcaseFileSelector().setSelectedFile(file.getAbsolutePath());
                }
            }
        } catch (IOException | jakarta.xml.bind.JAXBException e) {
            logger.error("Failed to create new test case file", e);
        }
    }

    public void createNewPageObjectFile(String name) {
        File projectDir = controller.getProjectDirectory();
        if (projectDir == null) return;
        File file = new File(projectDir, "src/test/java/com/example/pages/" + name + ".utpom");
        try {
            file.getParentFile().mkdirs();
            if (file.createNewFile()) {
                PageObject newPageObject = new PageObject();
                newPageObject.setClassName(name);
                PageObjectManager.addElementsToPageObject(file, new ArrayList<>()); // Create empty file
                logger.info("Created new page object: {}", file.getAbsolutePath());
                if (controller.getPageObjectFileSelector() != null) {
                    controller.getPageObjectFileSelector().addFile(file.getAbsolutePath());
                    controller.getPageObjectFileSelector().setSelectedFile(file.getAbsolutePath());
                }
            }
        } catch (IOException e) {
            logger.error("Failed to create new page object file", e);
        }
    }
}