package com.unifiedteststudio.etltestingide.models;

public class DatabaseConnectionDetails extends ConnectionDetails {

    private String dbType;
    private String host;
    private String port;
    private String databaseName;
    private String username;
    private String password; // Note: In a real app, handle this more securely

    public DatabaseConnectionDetails(String name, String dbType, String host, String port, String databaseName, String username, String password) {
        super(name);
        this.dbType = dbType;
        this.host = host;
        this.port = port;
        this.databaseName = databaseName;
        this.username = username;
        this.password = password;
    }

    @Override
    public String getConnectionType() {
        return "Database";
    }

    // Getters and Setters for all fields
    public String getDbType() { return dbType; }
    public void setDbType(String dbType) { this.dbType = dbType; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public String getPort() { return port; }
    public void setPort(String port) { this.port = port; }
    public String getDatabaseName() { return databaseName; }
    public void setDatabaseName(String databaseName) { this.databaseName = databaseName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
