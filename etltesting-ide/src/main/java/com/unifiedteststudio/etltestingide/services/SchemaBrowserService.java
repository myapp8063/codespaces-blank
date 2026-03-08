package com.unifiedteststudio.etltestingide.services;

import com.unifiedteststudio.etltestingide.db.metadata.MetadataLoader;

import java.util.List;
import java.util.Map;

public class SchemaBrowserService {

    private final MetadataLoader loader = MetadataLoader.getInstance();

    public List<String> loadTables() {
        return loader.fetchTables();
    }

    public List<String> loadViews() {
        return loader.fetchViews();
    }

    public List<String> loadProcedures() {
        return loader.fetchProcedures();
    }

    public List<String> loadFunctions() {
        return loader.fetchFunctions();
    }

    public List<String> loadTriggers() {
        return loader.fetchTriggers();
    }

    public Map<String, String> getTableDetails(String table) {
        return loader.fetchTableDetails(table);
    }

    public Map<String, String> getViewDetails(String view) {
        return loader.fetchViewDetails(view);
    }

    public Map<String, String> getProcedureDetails(String proc) {
        return loader.fetchProcedureDetails(proc);
    }

    public Map<String, String> getFunctionDetails(String func) {
        return loader.fetchFunctionDetails(func);
    }

    public Map<String, String> getTriggerDetails(String trigger) {
        return loader.fetchTriggerDetails(trigger);
    }
}