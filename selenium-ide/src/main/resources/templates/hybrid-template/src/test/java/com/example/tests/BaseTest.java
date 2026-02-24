package com.example.tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.io.FileReader;
import java.util.Properties;

public class BaseTest {

    protected WebDriver driver;
    protected Properties config;

    @BeforeMethod
    public void setUp() throws Exception {
        System.out.println("[LOG] Reading configuration from system properties...");
        config = System.getProperties();
        
        String url = config.getProperty("url");
        System.out.println("[LOG] Test URL: " + url);

        System.out.println("[LOG] Setting up Chrome WebDriver...");
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        
        System.out.println("[LOG] Navigating to URL: " + url);
        driver.get(url);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            System.out.println("[LOG] Tearing down WebDriver...");
            driver.quit();
        }
    }
}