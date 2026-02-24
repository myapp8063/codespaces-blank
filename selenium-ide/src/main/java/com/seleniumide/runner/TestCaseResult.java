package com.seleniumide.runner;

import java.util.ArrayList;
import java.util.List;

public class TestCaseResult {

    private final String testCaseName;
    private StepStatus status;
    private long duration;
    private final List<TestStepResult> stepResults;

    public TestCaseResult(String testCaseName) {
        this.testCaseName = testCaseName;
        this.status = StepStatus.PASS; // Assume pass until a failure occurs
        this.stepResults = new ArrayList<>();
    }

    public void addStepResult(TestStepResult stepResult) {
        stepResults.add(stepResult);
        if (stepResult.getStatus() == StepStatus.FAIL) {
            this.status = StepStatus.FAIL;
        }
    }

    public String getTestCaseName() {
        return testCaseName;
    }

    public StepStatus getStatus() {
        return status;
    }

    public void setStatus(StepStatus status) {
        this.status = status;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public List<TestStepResult> getStepResults() {
        return stepResults;
    }
}