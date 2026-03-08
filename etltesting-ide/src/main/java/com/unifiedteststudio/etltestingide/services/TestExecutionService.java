package com.unifiedteststudio.etltestingide.services;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import com.unifiedteststudio.etltestingide.models.*;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TestExecutionService {

    private final ConnectionStorageService connectionService;

    public TestExecutionService() {
        this.connectionService = new ConnectionStorageService();
    }

    public List<TestResult> executeTest(TestCase testCase) throws Exception {
        List<TestResult> results = new ArrayList<>();
        
        ConnectionDetails sourceConn = findConnectionByName(testCase.getSourceConnectionName());
        ConnectionDetails targetConn = findConnectionByName(testCase.getTargetConnectionName());

        for (ValidationRule rule : testCase.getRules()) {
            TestResult result = new TestResult(rule.getRuleType(), rule.getDetails());
            try {
                if (rule instanceof RowCountMatchRule) {
                    executeRowCountMatch(sourceConn, targetConn, result);
                } else if (rule instanceof ColumnDataMatchRule) {
                    executeColumnDataMatch(sourceConn, targetConn, (ColumnDataMatchRule) rule, result);
                } else if (rule instanceof CustomTransformationRule) {
                    executeCustomTransformation(sourceConn, targetConn, (CustomTransformationRule) rule, result);
                }
                results.add(result);
            } catch (Exception e) {
                result.setStatus(TestResult.TestStatus.ERROR);
                result.setDetails("Error during execution: " + e.getMessage());
                results.add(result);
                e.printStackTrace(); // For debugging
            }
        }
        return results;
    }

    private void executeRowCountMatch(ConnectionDetails source, ConnectionDetails target, TestResult result) throws Exception {
        long sourceCount = getRowCount(source);
        long targetCount = getRowCount(target);

        if (sourceCount == targetCount) {
            result.setStatus(TestResult.TestStatus.PASS);
            result.setDetails(String.format("Row counts match: %d", sourceCount));
        } else {
            result.setStatus(TestResult.TestStatus.FAIL);
            result.setDetails(String.format("Row count mismatch. Source: %d, Target: %d", sourceCount, targetCount));
        }
    }

    private void executeColumnDataMatch(ConnectionDetails source, ConnectionDetails target, ColumnDataMatchRule rule, TestResult result) throws Exception {
        // For CSV, we assume the first column is the join key. This is a simplification.
        Map<String, String[]> sourceData = readCsvToMap(source, 0); 
        Map<String, String[]> targetData = readCsvToMap(target, 0);

        List<String> headerSource = new DataSourceReaderService().getColumns(source, null);
        List<String> headerTarget = new DataSourceReaderService().getColumns(target, null);

        int sourceColIndex = headerSource.indexOf(rule.getSourceColumn());
        int targetColIndex = headerTarget.indexOf(rule.getTargetColumn());

        if (sourceColIndex == -1 || targetColIndex == -1) {
            throw new Exception("Column not found in source or target file.");
        }

        List<String> failures = new ArrayList<>();
        for (Map.Entry<String, String[]> entry : sourceData.entrySet()) {
            String key = entry.getKey();
            String[] sourceRow = entry.getValue();
            String[] targetRow = targetData.get(key);

            if (targetRow == null) {
                failures.add(String.format("Key '%s' found in source but not in target.", key));
                continue;
            }

            String sourceValue = sourceRow[sourceColIndex];
            String targetValue = targetRow[targetColIndex];

            if (!sourceValue.equals(targetValue)) {
                failures.add(String.format("Mismatch for key '%s': Source value is '%s', Target value is '%s'", key, sourceValue, targetValue));
            }
        }
        
        if(failures.isEmpty()) {
            result.setStatus(TestResult.TestStatus.PASS);
            result.setDetails(String.format("All values in column '%s' match column '%s'.", rule.getSourceColumn(), rule.getTargetColumn()));
        } else {
            result.setStatus(TestResult.TestStatus.FAIL);
            result.setDetails(String.join("\n", failures));
        }
    }

    private void executeCustomTransformation(ConnectionDetails source, ConnectionDetails target, CustomTransformationRule rule, TestResult result) throws Exception {
        Map<String, String[]> sourceData = readCsvToMap(source, 0);
        Map<String, String[]> targetData = readCsvToMap(target, 0);

        List<String> headerSource = new DataSourceReaderService().getColumns(source, null);
        List<String> headerTarget = new DataSourceReaderService().getColumns(target, null);

        int targetColIndex = headerTarget.indexOf(rule.getTargetColumn());
        if (targetColIndex == -1) {
            throw new Exception("Target column not found in target file.");
        }

        List<String> failures = new ArrayList<>();
        for (Map.Entry<String, String[]> entry : sourceData.entrySet()) {
            String key = entry.getKey();
            String[] sourceRow = entry.getValue();
            String[] targetRow = targetData.get(key);

            if (targetRow == null) {
                failures.add(String.format("Key '%s' found in source but not in target.", key));
                continue;
            }

            String transformedValue = evaluateExpression(rule.getSourceTransformation(), sourceRow, headerSource);
            String targetValue = targetRow[targetColIndex];

            if (!transformedValue.equals(targetValue)) {
                failures.add(String.format("Mismatch for key '%s': Transformed value is '%s', Target value is '%s'", key, transformedValue, targetValue));
            }
        }

        if (failures.isEmpty()) {
            result.setStatus(TestResult.TestStatus.PASS);
            result.setDetails("All transformed values match the target column.");
        } else {
            result.setStatus(TestResult.TestStatus.FAIL);
            result.setDetails(String.join("\n", failures));
        }
    }

    private String evaluateExpression(String expression, String[] row, List<String> header) {
        // This is a very basic parser for demo purposes.
        // It only supports concat(col, 'literal', ...).
        if (expression.toLowerCase().startsWith("concat(") && expression.endsWith(")")) {
            StringBuilder concatenated = new StringBuilder();
            String inner = expression.substring(7, expression.length() - 1);
            String[] parts = inner.split(",");

            for (String part : parts) {
                part = part.trim();
                if (part.startsWith("'") && part.endsWith("'")) {
                    concatenated.append(part.substring(1, part.length() - 1));
                } else {
                    int colIndex = header.indexOf(part);
                    if (colIndex != -1) {
                        concatenated.append(row[colIndex]);
                    }
                }
            }
            return concatenated.toString();
        }
        // Default to just returning the expression as a literal if not a recognized function
        return expression;
    }
    
    private Map<String, String[]> readCsvToMap(ConnectionDetails connection, int keyColumnIndex) throws IOException, CsvException {
        if (!(connection instanceof CsvConnectionDetails)) {
            throw new UnsupportedOperationException("Only CSV supported for this operation.");
        }
        try (CSVReader reader = new CSVReader(new FileReader(((CsvConnectionDetails) connection).getFilePath()))) {
            List<String[]> allRows = reader.readAll();
            // Skip header row for data mapping
            return allRows.stream().skip(1).collect(Collectors.toMap(row -> row[keyColumnIndex], row -> row, (a, b) -> b));
        }
    }

    private long getRowCount(ConnectionDetails connection) throws Exception {
        if (connection instanceof CsvConnectionDetails) {
            try (CSVReader reader = new CSVReader(new FileReader(((CsvConnectionDetails) connection).getFilePath()))) {
                // readAll includes the header, so subtract 1
                return Math.max(0, reader.readAll().size() - 1);
            }
        }
        // TODO: Add logic for database connections
        throw new UnsupportedOperationException("Only CSV connections are supported for row counting currently.");
    }
    
    private ConnectionDetails findConnectionByName(String name) throws Exception {
        return connectionService.loadConnections().stream()
                .filter(c -> c.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new Exception("Connection not found: " + name));
    }
}
