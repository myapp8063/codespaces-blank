package com.unifiedteststudio.etltestingide.etl.validators;

import com.unifiedteststudio.etltestingide.etl.ETLStepResult;
import com.unifiedteststudio.etltestingide.etl.sql.SQLBuilder;
import com.unifiedteststudio.etltestingide.model.mapping.TableMappingModel;

import java.sql.*;

public class RowCountValidator {

    private final Connection src;
    private final Connection tgt;
    private final TableMappingModel mapping;

    public RowCountValidator(Connection s, Connection t, TableMappingModel m) {
        this.src = s;
        this.tgt = t;
        this.mapping = m;
    }

    public ETLStepResult validate() {
        try {
            String srcSQL = SQLBuilder.rowCount(mapping.getSourceTableName());
            String tgtSQL = SQLBuilder.rowCount(mapping.getTargetTableName());

            long srcCount = fetchCount(src, srcSQL);
            long tgtCount = fetchCount(tgt, tgtSQL);

            boolean pass = srcCount == tgtCount;
            return new ETLStepResult(
                    "Row Count Validation",
                    pass,
                    "Source = " + srcCount + ", Target = " + tgtCount
            );

        } catch (Exception e) {
            return new ETLStepResult("Row Count Validation", false, e.getMessage());
        }
    }

    private long fetchCount(Connection conn, String sql) throws Exception {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }
}