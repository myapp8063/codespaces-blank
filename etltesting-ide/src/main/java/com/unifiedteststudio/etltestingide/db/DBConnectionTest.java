package com.unifiedteststudio.etltestingide.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnectionTest {

    public static String test(DBType type, String host, String port,
                              String database, String user, String pass) throws Exception {

        String url = switch (type) {
            case MYSQL -> "jdbc:mysql://" + host + ":" + port + "/" + database;
            case POSTGRESQL -> "jdbc:postgresql://" + host + ":" + port + "/" + database;
            case SQLSERVER -> "jdbc:sqlserver://" + host + ":" + port + ";databaseName=" + database;
            case ORACLE -> "jdbc:oracle:thin:@" + host + ":" + port + ":" + database;
            case SNOWFLAKE -> "jdbc:snowflake://" + host + "/" + database;
            case SQLITE -> "jdbc:sqlite:" + database + ".db";
        };

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            return "Connected successfully!";
        }
    }
}