package com.unifiedteststudio.etltestingide.etl;

import com.unifiedteststudio.etltestingide.etl.validators.*;
import com.unifiedteststudio.etltestingide.etl.mismatch.MismatchCollector;
import com.unifiedteststudio.etltestingide.model.mapping.TableMappingModel;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class ETLPipeline {

    private final Connection sourceConn;
    private final Connection targetConn;
    private final TableMappingModel mapping;
    private final MismatchCollector mismatchCollector = new MismatchCollector();

    public ETLPipeline(Connection src, Connection tgt, TableMappingModel map) {
        this.sourceConn = src;
        this.targetConn = tgt;
        this.mapping = map;
    }

    public List<ETLStepResult> run() {

        List<ETLStepResult> results = new ArrayList<>();

        // Step 1: Row Count Validation
        RowCountValidator rowValidator =
                new RowCountValidator(sourceConn, targetConn, mapping);
        results.add(rowValidator.validate());

        // Step 2: Column Count Validation
        ColumnCountValidator colValidator =
                new ColumnCountValidator(sourceConn, targetConn, mapping);
        results.add(colValidator.validate());

        // Step 3: Field-Level Validation
        FieldLevelValidator fldValidator =
                new FieldLevelValidator(sourceConn, mapping, mismatchCollector);
        results.add(fldValidator.validate());

        return results;
    }

    public MismatchCollector getMismatchCollector() {
        return mismatchCollector;
    }
}