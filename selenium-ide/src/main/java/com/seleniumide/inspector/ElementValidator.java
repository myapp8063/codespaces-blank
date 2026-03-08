package com.seleniumide.inspector;

import com.seleniumide.runner.LocatorFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Validates locators against the current web page.
 * Returns the count of matching elements for a given locator type and value.
 * Used for live validation in the element editing UI.
 */
public class ElementValidator {
    private static final Logger logger = LoggerFactory.getLogger(ElementValidator.class);

    private WebDriver driver;

    public ElementValidator(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Validates a locator by finding elements matching the locator type and value.
     * 
     * @param locatorType The type of locator (id, name, css, xpath, link, javascript)
     * @param locatorValue The locator value/expression
     * @return ValidationResult containing element count and validation message
     */
    public ValidationResult validateLocator(String locatorType, String locatorValue) {
        if (driver == null || locatorType == null || locatorType.isEmpty() || 
            locatorValue == null || locatorValue.isEmpty()) {
            return new ValidationResult(0, "Invalid locator type or value", ValidationStatus.ERROR);
        }

        try {
            String fullLocator = locatorType + "=" + locatorValue;
            List<WebElement> elements = LocatorFactory.findElements(driver, fullLocator);
            int count = elements.size();

            if (count == 0) {
                return new ValidationResult(0, "No elements found", ValidationStatus.ERROR);
            } else if (count == 1) {
                return new ValidationResult(1, "1 element identified", ValidationStatus.SUCCESS);
            } else {
                return new ValidationResult(count, count + " elements identified", ValidationStatus.WARNING);
            }
        } catch (Exception e) {
            logger.debug("Error validating locator: type={}, value={}, error={}", locatorType, locatorValue, e.getMessage());
            return new ValidationResult(0, "Invalid locator: " + e.getMessage(), ValidationStatus.ERROR);
        }
    }

    /**
     * Result of a locator validation
     */
    public static class ValidationResult {
        private final int elementCount;
        private final String message;
        private final ValidationStatus status;

        public ValidationResult(int elementCount, String message, ValidationStatus status) {
            this.elementCount = elementCount;
            this.message = message;
            this.status = status;
        }

        public int getElementCount() {
            return elementCount;
        }

        public String getMessage() {
            return message;
        }

        public ValidationStatus getStatus() {
            return status;
        }

        public String getStatusColor() {
            switch (status) {
                case SUCCESS:
                    return "#00aa00"; // Green
                case WARNING:
                    return "#ff8800"; // Orange
                case ERROR:
                default:
                    return "#cc0000"; // Red
            }
        }
    }

    public enum ValidationStatus {
        SUCCESS,    // 1 element found
        WARNING,    // Multiple elements found
        ERROR       // 0 elements found or invalid locator
    }
}
