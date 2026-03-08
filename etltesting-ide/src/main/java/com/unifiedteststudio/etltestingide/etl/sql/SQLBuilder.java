package com.unifiedteststudio.etltestingide.etl.sql;

import com.unifiedteststudio.etltestingide.model.mapping.ColumnMap;
import com.unifiedteststudio.etltestingide.model.mapping.TableMappingModel;

public class SQLBuilder {

    public static String rowCount(String table) {
        return "SELECT COUNT(*) FROM " + table;
    }

    public static String fieldCompareSQL(TableMappingModel map) {

        StringBuilder sb = new StringBuilder("SELECT ");

        // Build select for expected
        for (ColumnMap cm : map.getMappings()) {
            sb.append(transformed(cm)).append(" AS expected_").append(cm.getTarget()).append(", ");
            sb.append(map.getTargetTableName()).append(".").append(cm.getTarget())
                    .append(" AS actual_").append(cm.getTarget()).append(", ");
        }
        sb.delete(sb.length() - 2, sb.length()); // Remove last comma

        sb.append(" FROM ").append(map.getSourceTableName()).append(" src ");
        sb.append(" JOIN ").append(map.getTargetTableName()).append(" tgt ");
        sb.append(" ON src.id = tgt.id "); // For now. You can enhance using PK.

        return sb.toString();
    }

    private static String transformed(ColumnMap cm) {
        String expr = cm.getSource();
        switch (String.valueOf(cm.getTransformation()).toUpperCase()) {
            case "UPPER": return "UPPER(" + expr + ")";
            case "LOWER": return "LOWER(" + expr + ")";
            case "TRIM": return "TRIM(" + expr + ")";
            case "YEAR": return "YEAR(" + expr + ")";
            case "MONTH": return "MONTH(" + expr + ")";
            case "CAST": return "CAST(" + expr + " AS CHAR)";
            default: return expr;
        }
    }
}