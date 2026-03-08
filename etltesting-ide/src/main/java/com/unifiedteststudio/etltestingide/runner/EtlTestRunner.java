package com.unifiedteststudio.etltestingide.runner;

import com.unifiedteststudio.integrations.spi.ITestRunner;
import com.unifiedteststudio.etltestingide.models.TestCase;
import com.unifiedteststudio.etltestingide.models.TestResult;
import com.unifiedteststudio.etltestingide.services.TestCaseStorageService;
import com.unifiedteststudio.etltestingide.services.TestExecutionService;

import java.util.List;
import java.util.Optional;

public class EtlTestRunner implements ITestRunner {

    @Override
    public String getType() {
        return "etl";
    }

    @Override
    public void run(String... args) throws Exception {
        if (args.length < 2 || !args[0].equalsIgnoreCase("--testcase")) {
            throw new IllegalArgumentException("Usage: --testcase \"Test Case Name\"");
        }

        String testCaseName = args[1];
        System.out.println("ETL Runner: Attempting to run test case: " + testCaseName);

        TestCaseStorageService testCaseStorage = new TestCaseStorageService();
        TestExecutionService testExecutionService = new TestExecutionService();

        List<TestCase> allTestCases = testCaseStorage.loadTestCases();
        Optional<TestCase> testCaseToRun = allTestCases.stream()
            .filter(tc -> tc.getName().equals(testCaseName))
            .findFirst();

        if (testCaseToRun.isEmpty()) {
            throw new Exception("Test case '" + testCaseName + "' not found.");
        }

        List<TestResult> results = testExecutionService.executeTest(testCaseToRun.get());
        
        printResults(results);
        
        boolean hasFailures = results.stream().anyMatch(r -> r.getStatus() != TestResult.TestStatus.PASS);
        if (hasFailures) {
            throw new Exception("One or more validation rules failed.");
        }
    }

    private void printResults(List<TestResult> results) {
        System.out.println("\n--- ETL TEST EXECUTION RESULTS ---");
        for (TestResult result : results) {
            System.out.printf("[%s] %s%n", result.getStatus(), result.getRuleType());
            String details = result.getDetails().replaceAll("\n", "\n     > ");
            System.out.printf("     > %s%n", details);
        }
        System.out.println("--------------------------------\n");
    }
}
