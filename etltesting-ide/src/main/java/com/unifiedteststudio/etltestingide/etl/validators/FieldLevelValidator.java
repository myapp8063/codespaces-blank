package com.unifiedteststudio.etltestingide.etl.validators;

import com.unifiedteststudio.etltestingide.etl.ETLStepResult;
import com.unifiedteststudio.etltestingide.etl.mismatch.MismatchCollector;
import com.unifiedteststudio.etltestingide.etl.mismatch.MismatchRecord;
import com.unifiedteststudio.etltestingide.etl.sql.SQLBuilder;
import com.unifiedteststudio.etltestingide.model.mapping.ColumnMap;
import com.unifiedteststudio.etltestingide.model.mapping.TableMappingModel;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class FieldLevelValidator {

    private final Connection src;
    private final TableMappingModel model;
    private final MismatchCollector collector;

    public FieldLevelValidator(Connection s,
                               TableMappingModel m, MismatchCollector c) {
        this.src = s;
        this.model = m;
        this.collector = c;
    }

    public ETLStepResult validate() {
        try {
            String sql = SQLBuilder.fieldCompareSQL(model);
            try (Statement st = src.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                while (rs.next()) {
                    for (ColumnMap map : model.getMappings()) {
                        String expected = rs.getString("expected_" + map.getTarget());
                        String actual = rs.getString("actual_" + map.getTarget());

                        if (expected == null && actual == null) continue;
                        if (!String.valueOf(expected).equals(String.valueOf(actual))) {
                            collector.addMismatch(new MismatchRecord(
                                    map.getSource(), map.getTarget(), expected, actual
                            ));
                        }
                    }
                }
            }
            return new ETLStepResult(
                    "Field-Level Validation",
                    collector.isEmpty(),
                    collector.getSummary()
            );
        } catch (Exception e) {
            return new ETLStepResult("Field-Level Validation", false, e.getMessage());
        }
    }
}