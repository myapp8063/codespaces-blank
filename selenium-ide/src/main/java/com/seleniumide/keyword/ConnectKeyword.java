package com.seleniumide.keyword;

import com.seleniumide.model.testcase.TestStep;
import com.seleniumide.runner.TestContext;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public class ConnectKeyword implements Keyword {

    @Override
    public void execute(TestContext context, TestStep step) {
        // If a driver already exists, do nothing.
        if (context.getDriver() != null) {
            return;
        }
        
        String browser = "Chrome"; // default
        if (step.getParameters() != null) {
            for (com.seleniumide.model.testcase.Parameter param : step.getParameters()) {
                if ("browser".equalsIgnoreCase(param.getId()) && param.getParameterValue() != null) {
                    browser = param.getParameterValue().getValue();
                    break;
                }
            }
        }

        WebDriver driver;
        if ("Firefox".equalsIgnoreCase(browser)) {
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver();
        } else {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        }
        context.setDriver(driver);
    }
}