package com.seleniumide.ui.utils;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * UI Manager - Centralized UI utilities and theme management
 */
public class UIManager {
    private static final Logger logger = LoggerFactory.getLogger(UIManager.class);
    
    private static String LIGHT_THEME = "light";
    private static String DARK_THEME = "dark";
    private static String currentTheme = LIGHT_THEME;

    /**
     * Apply theme to scene
     */
    public static void applyTheme(Scene scene, String theme) {
        try {
            scene.getStylesheets().clear();
            
            String cssResource;
            if (DARK_THEME.equalsIgnoreCase(theme)) {
                cssResource = "/styles/dark-theme.css";
                currentTheme = DARK_THEME;
            } else {
                cssResource = "/styles/application.css";
                currentTheme = LIGHT_THEME;
            }
            
            String css = UIManager.class.getResource(cssResource).toExternalForm();
            scene.getStylesheets().add(css);
            logger.info("Theme applied: {}", theme);
        } catch (Exception e) {
            logger.warn("Could not apply theme {}, using default", theme, e);
        }
    }

    /**
     * Get current theme
     */
    public static String getCurrentTheme() {
        return currentTheme;
    }

    /**
     * Show info alert
     */
    public static void showInfo(String title, String header, String content) {
        Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    /**
     * Show warning alert
     */
    public static void showWarning(String title, String header, String content) {
        Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    /**
     * Show error alert
     */
    public static void showError(String title, String header, String content) {
        Platform.runLater(() -> {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    /**
     * Show confirmation dialog
     */
    public static boolean showConfirmation(String title, String header, String content) {
        final boolean[] result = {false};
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        
        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            result[0] = true;
        }
        return result[0];
    }

    /**
     * Get color for status
     */
    public static Color getStatusColor(String status) {
        switch (status.toUpperCase()) {
            case "PASS":
                return Color.web("#107c10"); // Green
            case "FAIL":
                return Color.web("#da3b01"); // Red
            case "SKIP":
                return Color.web("#ffc107"); // Amber
            case "ERROR":
                return Color.web("#d83b01"); // Dark Red
            default:
                return Color.web("#595959"); // Gray
        }
    }

    /**
     * Format execution time
     */
    public static String formatTime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60);
        } else if (minutes > 0) {
            return String.format("%02d:%02d", minutes, seconds % 60);
        } else {
            return String.format("%d.%ds", seconds, (milliseconds % 1000) / 100);
        }
    }

    /**
     * Get icon unicode character
     */
    public static class Icons {
        public static final String PLAY = "▶";
        public static final String STOP = "⏹";
        public static final String PAUSE = "⏸";
        public static final String REFRESH = "↻";
        public static final String CHECK = "✓";
        public static final String CROSS = "✗";
        public static final String WARNING = "⚠";
        public static final String INFO = "ℹ";
        public static final String GEAR = "⚙";
        public static final String PLUS = "+";
        public static final String MINUS = "−";
        public static final String FOLDER = "📁";
        public static final String FILE = "📄";
    }
}
