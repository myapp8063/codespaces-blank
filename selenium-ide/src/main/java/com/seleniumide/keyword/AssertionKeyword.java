package com.seleniumide.keyword;

import com.seleniumide.model.testcase.Parameter;
import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.LocatorFactory;
import com.seleniumide.runner.TestContext;
import org.testng.Assert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class AssertionKeyword implements Keyword {

    private static final Logger logger = LoggerFactory.getLogger(AssertionKeyword.class);

    @Override
    public void execute(TestContext context, TestStep step) {
        WebDriver driver = context.getDriver();
        Optional<Parameter> targetParameter = step.getParameters().stream()
                .filter(p -> "target".equals(p.getId()))
                .findFirst();
        Optional<Parameter> assertionTypeParameter = step.getParameters().stream()
                .filter(p -> "assertionType".equals(p.getId()))
                .findFirst();

        if (targetParameter.isPresent() && assertionTypeParameter.isPresent()) {
            String locatorString = targetParameter.get().getParameterValue().getValue();
            String assertionType = assertionTypeParameter.get().getParameterValue().getValue();
            try {
                WebElement element = LocatorFactory.findElement(driver, locatorString);

                switch (assertionType.toLowerCase()) {
                    case "text":
                        // Assuming value to assert is another parameter
                        String expectedText = step.getOrCreateParameter("value").getParameterValue().getValue();
                        String actualText = element.getText();
                        if (actualText == null || actualText.isEmpty()) {
                            actualText = element.getAttribute("textContent");
                        }
                        Assert.assertEquals(actualText != null ? actualText.trim() : "", expectedText);
                        break;
                    case "attribute":
                        String attributeName = step.getOrCreateParameter("attributeName").getParameterValue().getValue();
                        String expectedAttributeValue = step.getOrCreateParameter("value").getParameterValue().getValue();
                        Assert.assertEquals(element.getAttribute(attributeName), expectedAttributeValue);
                        break;
                    case "element exists":
                        Assert.assertTrue(true); // Element is found, so it exists.
                        break;
                    case "element not exists":
                        Assert.fail("Element should not exist, but it was found.");
                        break;
                    default:
                        logger.warn("Unsupported assertion type: {}", assertionType);
                }
                logger.info("Successfully performed assertion on element with locator: {}", locatorString);
            } catch (Exception e) {
                if ("element not exists".equalsIgnoreCase(assertionTypeParameter.get().getParameterValue().getValue())) {
                    logger.info("Successfully asserted that element with locator {} does not exist.", targetParameter.get().getParameterValue().getValue());
                } else {
                    logger.error("Failed to execute Assertion action on locator: {}", targetParameter.get().getParameterValue().getValue(), e);
                }
            }
        } else {
            logger.error("AssertionKeyword requires 'target' and 'assertionType' parameters.");
        }
    }
}