package com.unifiedteststudio.etltestingide.db.metadata;

import java.sql.*;
import java.util.*;

public class MetadataLoader {

    private static MetadataLoader instance;
    private Connection connection;

    private MetadataLoader() {}

    public static MetadataLoader getInstance() {
        if (instance == null) instance = new MetadataLoader();
        return instance;
    }

    public void setConnection(Connection conn) {
        this.connection = conn;
    }

    public List<String> fetchTables() {
        return executeMetadataList(MetadataQueries.TABLES_SQL);
    }

    public List<String> fetchViews() {
        return executeMetadataList(MetadataQueries.VIEWS_SQL);
    }

    public List<String> fetchProcedures() {
        return executeMetadataList(MetadataQueries.PROCEDURES_SQL);
    }

    public List<String> fetchFunctions() {
        return executeMetadataList(MetadataQueries.FUNCTIONS_SQL);
    }

    public List<String> fetchTriggers() {
        return executeMetadataList(MetadataQueries.TRIGGERS_SQL);
    }

    public Map<String, String> fetchTableDetails(String table) {
        return executeDetails(MetadataQueries.tableDetails(table));
    }

    public Map<String, String> fetchViewDetails(String view) {
        return executeDetails(MetadataQueries.viewDetails(view));
    }

    public Map<String, String> fetchProcedureDetails(String proc) {
        return executeDetails(MetadataQueries.procedureDetails(proc));
    }

    public Map<String, String> fetchFunctionDetails(String func) {
        return executeDetails(MetadataQueries.functionDetails(func));
    }

    public Map<String, String> fetchTriggerDetails(String trigger) {
        return executeDetails(MetadataQueries.triggerDetails(trigger));
    }

    private List<String> executeMetadataList(String sql) {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            List<String> list = new ArrayList<>();
            while (rs.next()) list.add(rs.getString(1));
            return list;
        } catch (Exception e) {
            return List.of();
        }
    }

    private Map<String, String> executeDetails(String sql) {
        Map<String, String> map = new LinkedHashMap<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData md = rs.getMetaData();
            int colCount = md.getColumnCount();
            while (rs.next()) {
                for (int i = 1; i <= colCount; i++) {
                    map.put(md.getColumnName(i), rs.getString(i));
                }
            }
        } catch (Exception ignored) {}
        return map;
    }
}