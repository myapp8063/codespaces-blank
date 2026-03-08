package com.apitestingide.services;

import com.apitestingide.model.ApiRequest;
import com.apitestingide.model.Collection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.apitestingide.model.HeaderParameter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class DatabaseService {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseService.class);
    private static final String DB_URL = "jdbc:sqlite:apitestingide.db";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DatabaseService() {
        initDatabase();
    }

    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            String createCollectionsTable = "CREATE TABLE IF NOT EXISTS collections (" +
                                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                            "name TEXT NOT NULL UNIQUE);";
            
            String createRequestsTable = "CREATE TABLE IF NOT EXISTS requests (" +
                                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                         "collection_id INTEGER NOT NULL," +
                                         "name TEXT NOT NULL," +
                                         "method TEXT NOT NULL," +
                                         "url TEXT NOT NULL," +
                                         "body TEXT," +
                                         "test_script TEXT," +
                                         "auth_type TEXT," +
                                         "basic_auth_username TEXT," +
                                         "basic_auth_password TEXT," +
                                         "bearer_token TEXT," +
                                         "FOREIGN KEY(collection_id) REFERENCES collections(id));";

            stmt.execute(createCollectionsTable);
            stmt.execute(createRequestsTable);
            
            updateSchema(conn);

            logger.info("Database initialized successfully.");

        } catch (SQLException e) {
            logger.error("Error initializing database", e);
        }
    }

    private void updateSchema(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = conn.getMetaData().getColumns(null, null, "requests", "headers");
            if (!rs.next()) {
                stmt.execute("ALTER TABLE requests ADD COLUMN headers TEXT;");
            }
            rs.close();
            rs = conn.getMetaData().getColumns(null, null, "requests", "test_case_script");
            if (!rs.next()) {
                stmt.execute("ALTER TABLE requests ADD COLUMN test_case_script TEXT;");
            }
            rs.close();
        }
    }

    public void saveCollection(Collection collection) {
        String sql = "INSERT INTO collections(name) VALUES(?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, collection.getName());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    collection.setId(generatedKeys.getInt(1));
                }
            }
            logger.info("Saved new collection: {}", collection.getName());
        } catch (SQLException e) {
            logger.error("Error saving collection: {}", collection.getName(), e);
        }
    }

    public void saveApiRequest(ApiRequest request, int collectionId) {
        String sql = "INSERT INTO requests(collection_id, name, method, url, body, test_script, auth_type, basic_auth_username, basic_auth_password, bearer_token, headers, test_case_script) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, collectionId);
            pstmt.setString(2, request.getName());
            pstmt.setString(3, request.getMethod());
            pstmt.setString(4, request.getUrl());
            pstmt.setString(5, request.getBody());
            pstmt.setString(6, request.getTestScript());
            pstmt.setString(7, request.getAuthType());
            pstmt.setString(8, request.getBasicAuthUsername());
            pstmt.setString(9, request.getBasicAuthPassword());
            pstmt.setString(10, request.getBearerToken());

            String headersJson = objectMapper.writeValueAsString(request.getHeaders());
            pstmt.setString(11, headersJson);
            pstmt.setString(12, request.getTestCaseScript());
            
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    request.setId(generatedKeys.getInt(1));
                }
            }
            logger.info("Saved new request: {}", request.getName());
        } catch (SQLException | JsonProcessingException e) {
            logger.error("Error saving request: {}", request.getName(), e);
        }
    }

    public void updateApiRequest(ApiRequest request) {
        String sql = "UPDATE requests SET name = ?, method = ?, url = ?, body = ?, test_script = ?, auth_type = ?, basic_auth_username = ?, basic_auth_password = ?, bearer_token = ?, headers = ?, test_case_script = ? WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, request.getName());
            pstmt.setString(2, request.getMethod());
            pstmt.setString(3, request.getUrl());
            pstmt.setString(4, request.getBody());
            pstmt.setString(5, request.getTestScript());
            pstmt.setString(6, request.getAuthType());
            pstmt.setString(7, request.getBasicAuthUsername());
            pstmt.setString(8, request.getBasicAuthPassword());
            pstmt.setString(9, request.getBearerToken());

            String headersJson = objectMapper.writeValueAsString(request.getHeaders());
            pstmt.setString(10, headersJson);
            pstmt.setString(11, request.getTestCaseScript());
            pstmt.setInt(12, request.getId());
            
            pstmt.executeUpdate();
            logger.info("Updated request: {}", request.getName());
        } catch (SQLException | JsonProcessingException e) {
            logger.error("Error updating request: {}", request.getName(), e);
        }
    }

    public List<Collection> loadCollections() {
        List<Collection> collections = new ArrayList<>();
        String sqlCollections = "SELECT id, name FROM collections";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rsCollections = stmt.executeQuery(sqlCollections)) {

            while (rsCollections.next()) {
                int collectionId = rsCollections.getInt("id");
                String collectionName = rsCollections.getString("name");
                Collection collection = new Collection(collectionName);
                collection.setId(collectionId);
                
                String sqlRequests = "SELECT * FROM requests WHERE collection_id = ?";
                try (PreparedStatement pstmtRequests = conn.prepareStatement(sqlRequests)) {
                    pstmtRequests.setInt(1, collectionId);
                    ResultSet rsRequests = pstmtRequests.executeQuery();
                    while (rsRequests.next()) {
                        ApiRequest request = new ApiRequest(
                                rsRequests.getString("name"),
                                rsRequests.getString("method"),
                                rsRequests.getString("url"),
                                rsRequests.getString("body")
                        );
                        request.setId(rsRequests.getInt("id"));
                        request.setTestScript(rsRequests.getString("test_script"));
                        request.setAuthType(rsRequests.getString("auth_type"));
                        request.setBasicAuthUsername(rsRequests.getString("basic_auth_username"));
                        request.setBasicAuthPassword(rsRequests.getString("basic_auth_password"));
                        request.setBearerToken(rsRequests.getString("bearer_token"));
                        request.setTestCaseScript(rsRequests.getString("test_case_script"));

                        String headersJson = rsRequests.getString("headers");
                        if (headersJson != null && !headersJson.isEmpty()) {
                            List<HeaderParameter> headers = objectMapper.readValue(headersJson, new TypeReference<List<HeaderParameter>>(){});
                            request.setHeaders(headers);
                        }

                        collection.addRequest(request);
                    }
                }
                collections.add(collection);
            }
            logger.info("Loaded {} collections from database.", collections.size());
        } catch (SQLException | JsonProcessingException e) {
            logger.error("Error loading collections from database", e);
        }
        return collections;
    }
}