package com.seleniumide.ui.dialogs;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import com.seleniumide.ui.utils.EncryptionUtil;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigDialog extends Dialog<Void> {
    private static final Logger logger = LoggerFactory.getLogger(ConfigDialog.class);
    private final File configFile;
    private final Properties properties = new Properties();

    private TextField envField;
    private TextField browserField;
    private TextField timeoutField;
    private CheckBox headlessCheck;
    private TextField urlField;
    private TextField usernameField;
    private PasswordField passwordField;

    public ConfigDialog(File configFile) {
        this.configFile = configFile;
        setTitle("Configuration");
        setHeaderText("Edit project configuration");

        loadProperties();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Environment:"), 0, 0);
        envField = new TextField(properties.getProperty("env"));
        grid.add(envField, 1, 0);

        grid.add(new Label("Browser:"), 0, 1);
        browserField = new TextField(properties.getProperty("browser"));
        grid.add(browserField, 1, 1);

        grid.add(new Label("Timeout (seconds):"), 0, 2);
        timeoutField = new TextField(properties.getProperty("timeout"));
        grid.add(timeoutField, 1, 2);

        headlessCheck = new CheckBox("Run headless");
        headlessCheck.setSelected(Boolean.parseBoolean(properties.getProperty("headless")));
        grid.add(headlessCheck, 1, 3);

        grid.add(new Separator(), 0, 4, 2, 1);

        grid.add(new Label("Application URL:"), 0, 5);
        urlField = new TextField(properties.getProperty("url"));
        grid.add(urlField, 1, 5);

        grid.add(new Label("Username:"), 0, 6);
        usernameField = new TextField(properties.getProperty("username"));
        grid.add(usernameField, 1, 6);

        grid.add(new Label("Password:"), 0, 7);
        passwordField = new PasswordField();
        TextField visiblePasswordField = new TextField();
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        StackPane passwordContainer = new StackPane(passwordField, visiblePasswordField);
        visiblePasswordField.setVisible(false);

        ToggleButton showPwdButton = new ToggleButton("Show");
        showPwdButton.selectedProperty().addListener((obs, oldVal, newVal) -> {
            visiblePasswordField.setVisible(newVal);
            passwordField.setVisible(!newVal);
            showPwdButton.setText(newVal ? "Hide" : "Show");
        });

        HBox passwordBox = new HBox(5, passwordContainer, showPwdButton);
        grid.add(passwordBox, 1, 7);
        
        passwordField.setText(EncryptionUtil.decrypt(properties.getProperty("password")));

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                saveProperties();
            }
            return null;
        });
    }

    private void loadProperties() {
        try (FileInputStream in = new FileInputStream(configFile)) {
            properties.load(in);
        } catch (IOException e) {
            logger.error("Failed to load config file: " + configFile.getAbsolutePath(), e);
        }
    }

    private void saveProperties() {
        properties.setProperty("env", envField.getText());
        properties.setProperty("browser", browserField.getText());
        properties.setProperty("timeout", timeoutField.getText());
        properties.setProperty("headless", String.valueOf(headlessCheck.isSelected()));
        properties.setProperty("url", urlField.getText());
        properties.setProperty("username", usernameField.getText());
        properties.setProperty("password", EncryptionUtil.encrypt(passwordField.getText()));

        try (FileOutputStream out = new FileOutputStream(configFile)) {
            properties.store(out, "Updated from SeleniumIDE");
        } catch (IOException e) {
            logger.error("Failed to save config file: " + configFile.getAbsolutePath(), e);
        }
    }
}