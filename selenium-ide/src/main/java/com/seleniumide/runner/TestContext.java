package com.seleniumide.runner;

import org.openqa.selenium.WebDriver;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TestContext {

    private WebDriver driver;
    private UUID driverId;
    private String draggedElementLocator;
    private final Map<String, String> variables = new HashMap<>();

    public WebDriver getDriver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public void setDriverId(UUID driverId) {
        this.driverId = driverId;
    }

    public UUID getDriverId() {
        return driverId;
    }

    public String getDraggedElementLocator() {
        return draggedElementLocator;
    }

    public void setDraggedElementLocator(String draggedElementLocator) {
        this.draggedElementLocator = draggedElementLocator;
    }

    public Map<String, String> getVariables() {
        return variables;
    }

    public void setVariable(String name, String value) {
        this.variables.put(name, value);
    }

    public String getVariable(String name) {
        return this.variables.get(name);
    }
}