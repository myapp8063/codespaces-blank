package com.unifiedteststudio.integrations;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UnifiedSettingsManager {

    private static final Logger logger = LoggerFactory.getLogger(UnifiedSettingsManager.class);
    private static final String SETTINGS_FILE_NAME = "unified-settings.properties";
    private static final String SETTINGS_DIR = ".";
    private static UnifiedSettingsManager instance;
    private final Properties properties;

    private UnifiedSettingsManager() {
        this.properties = new Properties();
        File settingsDir = new File(SETTINGS_DIR);
        if (!settingsDir.exists()) {
            logger.info("Settings directory not found. Attempting to create: {}", settingsDir.getAbsolutePath());
            boolean created = settingsDir.mkdirs();
            if (!created) {
                logger.error("FATAL: Could not create settings directory. Please check permissions.");
            } else {
                logger.info("Settings directory created successfully.");
            }
        }
        loadProperties();
    }

    public static synchronized UnifiedSettingsManager getInstance() {
        if (instance == null) {
            instance = new UnifiedSettingsManager();
        }
        return instance;
    }

    private void loadProperties() {
        File settingsFile = new File(SETTINGS_DIR, SETTINGS_FILE_NAME);
        if (!settingsFile.exists()) {
            logger.warn("Settings file not found: {}. A new one will be created on first save.", settingsFile.getAbsolutePath());
            return;
        }
        try (FileInputStream in = new FileInputStream(settingsFile)) {
            properties.load(in);
            logger.info("Loaded settings from {}", settingsFile.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Error loading settings file: {}", settingsFile.getAbsolutePath(), e);
        }
    }

    public String getSetting(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public void setSetting(String key, String value) {
        properties.setProperty(key, value);
        saveProperties();
    }

    private void saveProperties() {
        File settingsFile = new File(SETTINGS_DIR, SETTINGS_FILE_NAME);
        try (FileOutputStream out = new FileOutputStream(settingsFile)) {
            properties.store(out, "Unified Test Studio Integration Settings");
            logger.info("Saved settings to {}", settingsFile.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Error saving settings file: {}", settingsFile.getAbsolutePath(), e);
        }
    }
}