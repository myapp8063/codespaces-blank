package com.seleniumide.keyword;

import com.seleniumide.model.testcase.TestStep;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public class ConnectKeyword implements Keyword {

    @Override
    public void execute(WebDriver driver, TestStep step) {
        String browser = "Chrome"; // default
        if (step.getParameters() != null) {
            for (com.seleniumide.model.testcase.Parameter param : step.getParameters()) {
                if ("browser".equalsIgnoreCase(param.getId()) && param.getParameterValue() != null) {
                    browser = param.getParameterValue().getValue();
                    break;
                }
            }
        }

        if ("Firefox".equalsIgnoreCase(browser)) {
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver();
        } else {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        }
    }
}