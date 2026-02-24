package com.seleniumide.runner;

public class TestStepResult {

    private final String description;
    private final StepStatus status;
    private final long duration;
    private final String errorMessage;
    private final String screenshotPath;

    public TestStepResult(String description, StepStatus status, long duration, String errorMessage, String screenshotPath) {
        this.description = description;
        this.status = status;
        this.duration = duration;
        this.errorMessage = errorMessage;
        this.screenshotPath = screenshotPath;
    }

    public String getDescription() {
        return description;
    }

    public StepStatus getStatus() {
        return status;
    }

    public long getDuration() {
        return duration;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public String getScreenshotPath() {
        return screenshotPath;
    }
}