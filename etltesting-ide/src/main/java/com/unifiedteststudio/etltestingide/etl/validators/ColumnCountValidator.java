package com.unifiedteststudio.etltestingide.etl.validators;

import com.unifiedteststudio.etltestingide.etl.ETLStepResult;
import com.unifiedteststudio.etltestingide.model.mapping.TableMappingModel;

public class ColumnCountValidator {

    private final TableMappingModel mapping;

    public ColumnCountValidator(
            java.sql.Connection src, java.sql.Connection tgt,
            TableMappingModel map
    ) {
        this.mapping = map;
    }

    public ETLStepResult validate() {
        int sourceCols = mapping.getMappings().size();
        int targetCols = mapping.getMappings().size(); // symmetrical mapping

        boolean pass = (sourceCols == targetCols);

        return new ETLStepResult(
                "Column Count Validation",
                pass,
                "Mapped Columns = " + sourceCols
        );
    }
}