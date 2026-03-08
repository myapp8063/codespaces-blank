package com.yourcompany.etlide.services;

import com.yourcompany.etlide.db.DBType;
import com.yourcompany.etlide.storage.DBConfigStore;

import java.util.HashMap;
import java.util.Map;

public class ConnectionService {

    public void saveConnection(DBType type, String host, String port,
                               String dbName, String user, String pass) {

        Map<String, String> map = new HashMap<>();
        map.put("type", type.name());
        map.put("host", host);
        map.put("port", port);
        map.put("dbName", dbName);
        map.put("user", user);
        map.put("pass", pass);

        DBConfigStore.save(type + "_" + host, map);
    }
}