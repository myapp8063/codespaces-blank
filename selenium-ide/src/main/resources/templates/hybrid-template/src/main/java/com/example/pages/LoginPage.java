package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {

    private final WebDriver driver;

    // Locators
    private final By usernameField = By.id("user-name");
    private final By passwordField = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorContainer = By.cssSelector(".error-message-container.error");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void enterUsername(String username) {
        System.out.println("[LOG] Entering username: " + username);
        driver.findElement(usernameField).sendKeys(username);
    }

    public void enterPassword(String password) {
        System.out.println("[LOG] Entering password...");
        driver.findElement(passwordField).sendKeys(password);
    }

    public void clickLoginButton() {
        System.out.println("[LOG] Clicking login button...");
        driver.findElement(loginButton).click();
    }

    public boolean isErrorMessageDisplayed() {
        return driver.findElement(errorContainer).isDisplayed();
    }

    public boolean isReady() {
        return driver.findElement(loginButton).isDisplayed();
    }
}
