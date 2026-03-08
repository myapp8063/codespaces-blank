package com.unifiedteststudio.etltestingide.services;

import com.opencsv.CSVReader;
import com.unifiedteststudio.etltestingide.models.ConnectionDetails;
import com.unifiedteststudio.etltestingide.models.CsvConnectionDetails;
import com.unifiedteststudio.etltestingide.models.DatabaseConnectionDetails;

import java.io.FileReader;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class DataSourceReaderService {

    public List<String> getTables(ConnectionDetails connectionDetails) throws Exception {
        if (connectionDetails instanceof DatabaseConnectionDetails) {
            return getTablesFromDb((DatabaseConnectionDetails) connectionDetails);
        }
        // For CSV, there are no "tables", so we return an empty list.
        return new ArrayList<>();
    }

    public List<String> getColumns(ConnectionDetails connectionDetails, String tableName) throws Exception {
        if (connectionDetails instanceof CsvConnectionDetails) {
            return getColumnsFromCsv((CsvConnectionDetails) connectionDetails);
        } else if (connectionDetails instanceof DatabaseConnectionDetails) {
            return getColumnsFromDb((DatabaseConnectionDetails) connectionDetails, tableName);
        }
        return new ArrayList<>();
    }

    private List<String> getTablesFromDb(DatabaseConnectionDetails details) throws Exception {
        List<String> tables = new ArrayList<>();
        String url = buildJdbcUrl(details);

        try (Connection conn = DriverManager.getConnection(url, details.getUsername(), details.getPassword())) {
            DatabaseMetaData metaData = conn.getMetaData();
            // Fetch tables from the current schema. Adjust "public" for other DBs or schema needs.
            try (ResultSet rs = metaData.getTables(null, "public", "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME"));
                }
            }
        }
        return tables;
    }
    
    private List<String> getColumnsFromDb(DatabaseConnectionDetails details, String tableName) throws Exception {
        List<String> columns = new ArrayList<>();
        String url = buildJdbcUrl(details);

        try (Connection conn = DriverManager.getConnection(url, details.getUsername(), details.getPassword())) {
            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet rs = metaData.getColumns(null, "public", tableName, "%")) {
                while (rs.next()) {
                    columns.add(rs.getString("COLUMN_NAME"));
                }
            }
        }
        return columns;
    }

    // This is the original getColumns method, now specialized for CSV
    public List<String> getColumnsFromCsv(CsvConnectionDetails details) throws Exception {
        try (CSVReader reader = new CSVReader(new FileReader(details.getFilePath()))) {
            String[] headers = reader.readNext();
            if (headers != null) {
                return Arrays.asList(headers);
            }
            return new ArrayList<>();
        }
    }
    
    private String buildJdbcUrl(DatabaseConnectionDetails details) {
        String dbType = details.getDbType().toLowerCase();
        // Basic URL construction. A real-world app would need more robust logic.
        if (dbType.contains("postgresql")) {
            return String.format("jdbc:postgresql://%s:%s/%s", details.getHost(), details.getPort(), details.getDatabaseName());
        } else if (dbType.contains("mysql")) {
            return String.format("jdbc:mysql://%s:%s/%s", details.getHost(), details.getPort(), details.getDatabaseName());
        }
        throw new IllegalArgumentException("Unsupported database type: " + details.getDbType());
    }
}
