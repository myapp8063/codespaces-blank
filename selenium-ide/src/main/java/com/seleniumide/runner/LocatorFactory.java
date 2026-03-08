package com.seleniumide.runner;

import org.openqa.selenium.*;
import java.util.Collections;
import java.util.List;

public class LocatorFactory {

    public static List<WebElement> findElements(WebDriver driver, String locatorString) {
        if (locatorString == null || locatorString.isEmpty()) {
            throw new IllegalArgumentException("Locator string cannot be null or empty.");
        }

        String[] parts = locatorString.split("=", 2);
        if (parts.length != 2) {
            // For javascript, the script is the locator, no '=' is needed.
            if (locatorString.trim().toLowerCase().startsWith("javascript")) {
                parts = new String[]{"javascript", locatorString.substring("javascript".length()).trim()};
                if(parts[1].startsWith("=")){
                    parts[1] = parts[1].substring(1);
                }
            } else {
                throw new IllegalArgumentException("Invalid locator format. Expected 'type=value', but got: " + locatorString);
            }
        }

        String type = parts[0].trim();
        String value = parts[1].trim();

        if ("javascript".equalsIgnoreCase(type) || "js".equalsIgnoreCase(type)) {
            Object result = ((JavascriptExecutor) driver).executeScript(value);
            if (result instanceof WebElement) {
                return Collections.singletonList((WebElement) result);
            } else if (result instanceof List) {
                @SuppressWarnings("unchecked")
                List<WebElement> elements = (List<WebElement>) result;
                return elements;
            } else {
                return Collections.emptyList();
            }
        }

        return driver.findElements(createBy(type, value));
    }

    public static WebElement findElement(WebDriver driver, String locatorString) {
        List<WebElement> elements = findElements(driver, locatorString);
        if (elements.isEmpty()) {
            throw new NoSuchElementException("No element found for locator: " + locatorString);
        }
        return elements.get(0);
    }

    private static By createBy(String type, String value) {
        switch (type.toLowerCase()) {
            case "id":
                return By.id(value);
            case "name":
                return By.name(value);
            case "css":
            case "cssselector":
                return By.cssSelector(value);
            case "xpath":
                return By.xpath(value);
            case "linktext":
            case "link":
                return By.linkText(value);
            case "partiallinktext":
                return By.partialLinkText(value);
            case "tagname":
                return By.tagName(value);
            case "classname":
                return By.className(value);
            default:
                throw new IllegalArgumentException("Unsupported locator type: " + type);
        }
    }
}