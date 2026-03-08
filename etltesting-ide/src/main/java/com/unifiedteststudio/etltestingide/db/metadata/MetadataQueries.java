package com.unifiedteststudio.etltestingide.db.metadata;

public class MetadataQueries {

    // Generic metadata queries
    public static String TABLES_SQL =
            "SELECT table_name FROM information_schema.tables WHERE table_type='BASE TABLE';";

    public static String VIEWS_SQL =
            "SELECT table_name FROM information_schema.views;";

    public static String PROCEDURES_SQL =
            "SELECT routine_name FROM information_schema.routines WHERE routine_type='PROCEDURE';";

    public static String FUNCTIONS_SQL =
            "SELECT routine_name FROM information_schema.routines WHERE routine_type='FUNCTION';";

    public static String TRIGGERS_SQL =
            "SELECT trigger_name FROM information_schema.triggers;";

    // Details queries
    public static String tableDetails(String table) {
        return "SELECT column_name, data_type, is_nullable " +
                "FROM information_schema.columns WHERE table_name='" + table + "'";
    }

    public static String viewDetails(String view) {
        return "SELECT view_definition FROM information_schema.views WHERE table_name='" + view + "'";
    }

    public static String procedureDetails(String proc) {
        return "SELECT routine_name, routine_definition FROM information_schema.routines " +
                "WHERE routine_name='" + proc + "'";
    }

    public static String functionDetails(String func) {
        return "SELECT routine_name, routine_definition FROM information_schema.routines " +
                "WHERE routine_name='" + func + "'";
    }

    public static String triggerDetails(String trg) {
        return "SELECT * FROM information_schema.triggers WHERE trigger_name='" + trg + "'";
    }
}