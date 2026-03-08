package com.seleniumide.ui.dialogs;

import com.seleniumide.core.preferences.PreferencesManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class NewTestCaseDialog extends Dialog<String> {

    private static final Logger logger = LoggerFactory.getLogger(NewTestCaseDialog.class);
    private TextField testNameField;
    private CheckBox launchScriptBuilderCheckBox;
    private ComboBox<String> browserComboBox;
    private TextField urlField;

    public NewTestCaseDialog(File folder, File projectDir, PreferencesManager preferencesManager) {
        setTitle("New Test Case");
        setHeaderText("Create a new test case in: " + folder.getName());

        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        testNameField = new TextField();
        testNameField.setPromptText("Test Case Name");

        browserComboBox = new ComboBox<>(FXCollections.observableArrayList("Chrome", "Firefox", "Edge", "IE"));
        browserComboBox.setValue(preferencesManager.getPreference("browser", "Chrome"));

        String url = "";
        if (projectDir != null) {
            File configFile = new File(projectDir, "src/main/resources/config.properties");
            if (configFile.exists()) {
                Properties props = new Properties();
                try (FileInputStream in = new FileInputStream(configFile)) {
                    props.load(in);
                    url = props.getProperty("url", "");
                } catch (IOException e) {
                    logger.error("Failed to load project config for URL", e);
                }
            }
        }
        
        urlField = new TextField(url);
        urlField.setPromptText("URL to navigate to");

        launchScriptBuilderCheckBox = new CheckBox("Launch Script Builder and Browser");
        launchScriptBuilderCheckBox.setSelected(true);

        grid.add(new Label("Test Name:"), 0, 0);
        grid.add(testNameField, 1, 0);
        grid.add(new Label("Browser:"), 0, 1);
        grid.add(browserComboBox, 1, 1);
        grid.add(new Label("URL:"), 0, 2);
        grid.add(urlField, 1, 2);
        grid.add(launchScriptBuilderCheckBox, 1, 3);

        getDialogPane().setContent(grid);

        setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                return testNameField.getText();
            }
            return null;
        });
    }

    public TextField getTestNameField() {
        return testNameField;
    }

    public boolean isLaunchScriptBuilderSelected() {
        return launchScriptBuilderCheckBox.isSelected();
    }

    public String getBrowser() {
        return browserComboBox.getValue();
    }

    public String getUrl() {
        return urlField.getText();
    }
}