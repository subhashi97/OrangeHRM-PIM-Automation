package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public static final String PATH = "/web/index.php/auth/login";

    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By errorAlert = By.cssSelector(".oxd-alert-content-text");
    private final By forgotPasswordLink = By.cssSelector(".orangehrm-login-forgot-header");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        openPath(PATH);
        return waitUntilLoaded();
    }

    public LoginPage waitUntilLoaded() {
        waits.visible(usernameInput);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(usernameInput) && isDisplayed(loginButton);
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    /** Fills the form and clicks Login; stays on this page object (use for negative scenarios). */
    public LoginPage submitCredentials(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        click(loginButton);
        return this;
    }

    /** Successful login: returns the dashboard once it has loaded. */
    public DashboardPage loginAs(String username, String password) {
        submitCredentials(username, password);
        return new DashboardPage(driver).waitUntilLoaded();
    }

    public String getErrorMessage() {
        return getText(errorAlert);
    }

    public boolean isPasswordMasked() {
        return "password".equals(waits.visible(passwordInput).getAttribute("type"));
    }

    public void clickForgotPassword() {
        click(forgotPasswordLink);
    }

    public boolean isOnPasswordResetPage() {
        try {
            waits.urlContains("requestPasswordResetCode");
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
