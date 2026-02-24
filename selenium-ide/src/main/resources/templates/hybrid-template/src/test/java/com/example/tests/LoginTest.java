package com.example.tests;

import com.example.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    public void validLoginTest() {
        System.out.println("[LOG] --- Starting validLoginTest ---");
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isReady(), "The login page should be ready.");

        loginPage.enterUsername(config.getProperty("username"));
        loginPage.enterPassword(config.getProperty("password"));
        loginPage.clickLoginButton();

        // A simple assertion to check if the URL changes after login,
        // indicating a successful login. A more robust check would be to
        // verify an element on the resulting page.
        String initialUrl = config.getProperty("url");
        System.out.println("[LOG] Initial URL: " + initialUrl);
        String newUrl = driver.getCurrentUrl();
        System.out.println("[LOG] New URL: " + newUrl);
        Assert.assertNotEquals(newUrl, initialUrl, "URL should change after successful login.");
        System.out.println("[LOG] --- Finished validLoginTest ---");
    }

    @Test
    public void invalidLoginTest() {
        System.out.println("[LOG] --- Starting invalidLoginTest ---");
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isReady(), "The login page should be ready.");

        loginPage.enterUsername("invalid_user");
        loginPage.enterPassword("invalid_password");
        loginPage.clickLoginButton();

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "An error message should be displayed for invalid login.");
        System.out.println("[LOG] --- Finished invalidLoginTest ---");
    }
}
