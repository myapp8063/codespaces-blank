package com.seleniumide.inspector;

import com.seleniumide.model.testcase.TestCase;
import com.seleniumide.model.testcase.TestModelManager;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

public class ControlToolbarFactory {
    private static final Logger logger = LoggerFactory.getLogger(ControlToolbarFactory.class);

    public static ToolBar create(InspectorHUDController controller) {
        ToolBar toolbar = new ToolBar();

        Button stepBackButton = new Button("Step Back");
        stepBackButton.setOnAction(e -> controller.getTestExecutor().stepBackward());

        Button runButton = new Button("Run");
        runButton.setOnAction(e -> {
            String testCasePath = controller.getTestcaseFileSelector().getSelectedFile();
            if (testCasePath != null && !testCasePath.isEmpty()) {
                // This will be handled by the main run button for now.
                // new Thread(() -> controller.getTestExecutor().runTests(testCasePath)).start();
            }
        });

        Button stepForwardButton = new Button("Step Forward");
        stepForwardButton.setOnAction(e -> {
            String testCasePath = controller.getTestcaseFileSelector().getSelectedFile();
            if (testCasePath != null && !testCasePath.isEmpty()) {
                try {
                    TestCase testCase = TestModelManager.loadFromFile(new File(testCasePath));
                    controller.getTestExecutor().stepForward(testCase);
                } catch (Exception ex) {
                    logger.error("Failed to load test case for step forward", ex);
                }
            }
        });

        Button pauseButton = new Button("Pause");
        pauseButton.setOnAction(e -> {
            if ("Pause".equals(pauseButton.getText())) {
                controller.getTestExecutor().pauseExecution();
                pauseButton.setText("Resume");
            } else {
                controller.getTestExecutor().resumeExecution();
                pauseButton.setText("Pause");
            }
        });

        Button stopButton = new Button("Stop");
        stopButton.setOnAction(e -> controller.getTestExecutor().stopExecution());
        controller.setStopButton(stopButton);

        toolbar.getItems().addAll(stepBackButton, runButton, stepForwardButton, pauseButton, stopButton);
        return toolbar;
    }
}