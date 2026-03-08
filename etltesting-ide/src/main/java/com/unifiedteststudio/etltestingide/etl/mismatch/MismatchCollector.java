package com.unifiedteststudio.etltestingide.etl.mismatch;

import java.util.ArrayList;
import java.util.List;

public class MismatchCollector {

    private final List<MismatchRecord> mismatches = new ArrayList<>();

    public void addMismatch(MismatchRecord record) {
        mismatches.add(record);
    }

    public boolean isEmpty() {
        return mismatches.isEmpty();
    }

    public List<MismatchRecord> getMismatches() {
        return mismatches;
    }

    public String getSummary() {
        if (mismatches.isEmpty()) return "No mismatches found.";

        StringBuilder sb = new StringBuilder("Mismatches:\n");
        for (MismatchRecord r : mismatches) {
            sb.append("Source: ").append(r.sourceCol)
              .append(" | Target: ").append(r.targetCol)
              .append(" | Expected: ").append(r.expectedVal)
              .append(" | Actual: ").append(r.actualVal)
              .append("\n");
        }
        return sb.toString();
    }
}