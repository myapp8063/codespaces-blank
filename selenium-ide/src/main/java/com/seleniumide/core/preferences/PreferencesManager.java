package com.seleniumide.core.preferences;

import com.seleniumide.core.database.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * PreferencesManager - simple key/value persistence using user_preferences table
 */
public class PreferencesManager {
    private static final Logger logger = LoggerFactory.getLogger(PreferencesManager.class);
    private static PreferencesManager instance;
    private final DatabaseManager db;

    private PreferencesManager(DatabaseManager db) {
        this.db = db;
    }

    public static synchronized PreferencesManager getInstance(DatabaseManager db) {
        if (instance == null) {
            instance = new PreferencesManager(db);
        }
        return instance;
    }

    public String getPreference(String key, String defaultValue) {
        String sql = "SELECT pref_value FROM user_preferences WHERE pref_key = ? LIMIT 1";
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String v = rs.getString("pref_value");
                rs.close();
                return v;
            }
            rs.close();
        } catch (SQLException e) {
            logger.warn("Failed to read preference {}", key, e);
        }
        return defaultValue;
    }

    public void setPreference(String key, String value) {
        String update = "UPDATE user_preferences SET pref_value = ?, modified_date = CURRENT_TIMESTAMP WHERE pref_key = ?";
        try (PreparedStatement ps = db.prepareStatement(update)) {
            ps.setString(1, value);
            ps.setString(2, key);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                String insert = "INSERT INTO user_preferences(pref_key, pref_value, data_type) VALUES (?, ?, 'STRING')";
                try (PreparedStatement ip = db.prepareStatement(insert)) {
                    ip.setString(1, key);
                    ip.setString(2, value);
                    ip.executeUpdate();
                }
            }
        } catch (SQLException e) {
            logger.warn("Failed to set preference {}", key, e);
        }
    }
}
