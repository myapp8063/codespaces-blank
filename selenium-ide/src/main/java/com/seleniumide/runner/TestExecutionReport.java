package com.seleniumide.runner;

import java.util.ArrayList;
import java.util.List;

public class TestExecutionReport {

    private long totalTests;
    private long testsPassed;
    private long testsFailed;
    private long totalDuration;
    private final List<TestCaseResult> testCaseResults;

    public TestExecutionReport() {
        this.testCaseResults = new ArrayList<>();
    }

    public void addTestCaseResult(TestCaseResult testCaseResult) {
        testCaseResults.add(testCaseResult);
    }

    public void calculateSummary() {
        totalTests = testCaseResults.size();
        testsPassed = testCaseResults.stream().filter(r -> r.getStatus() == StepStatus.PASS).count();
        testsFailed = totalTests - testsPassed;
        totalDuration = testCaseResults.stream().mapToLong(TestCaseResult::getDuration).sum();
    }

    public long getTotalTests() {
        return totalTests;
    }

    public long getTestsPassed() {
        return testsPassed;
    }

    public long getTestsFailed() {
        return testsFailed;
    }

    public long getTotalDuration() {
        return totalDuration;
    }

    public List<TestCaseResult> getTestCaseResults() {
        return testCaseResults;
    }
}