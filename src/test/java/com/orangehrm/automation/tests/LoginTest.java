package com.orangehrm.automation.tests;

import com.orangehrm.automation.config.ConfigReader;
import com.orangehrm.automation.listeners.ExtentManager;
import com.orangehrm.automation.pages.DashboardPage;
import com.orangehrm.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

public class LoginTest extends BaseTest {

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        String validUser = ConfigReader.get("app.username");
        String validPass = ConfigReader.get("app.password");
        return new Object[][]{
                // testCaseId, username, password
                {"TC_LOGIN_02", "InvalidUser", validPass},
                {"TC_LOGIN_03", validUser, "WrongPass@123"},
                {"TC_LOGIN_08", "' OR '1'='1", "' OR '1'='1"},
        };
    }

    @Test(groups = {"smoke", "login"}, description = "TC_LOGIN_01: Valid credentials open the dashboard")
    public void validLoginOpensDashboard() {
        DashboardPage dashboard = loginPage()
                .loginAs(ConfigReader.get("app.username"), ConfigReader.get("app.password"));

        Assert.assertTrue(dashboard.isLoaded(), "Dashboard should be displayed after login");
        Assert.assertEquals(dashboard.getHeaderTitle(), "Dashboard");
    }

    @Test(dataProvider = "invalidCredentials", groups = {"regression", "login", "negative"},
            description = "TC_LOGIN_02/03/08: Invalid credentials are rejected")
    public void invalidCredentialsShowError(String testCaseId, String username, String password) {
        ExtentManager.step("Logging in with username '" + username + "'");
        LoginPage login = loginPage().submitCredentials(username, password);

        Assert.assertEquals(login.getErrorMessage(), "Invalid credentials");
        Assert.assertTrue(login.getCurrentUrl().contains("auth/login"), "User must stay on the login page");
    }

    @Test(groups = {"regression", "login", "negative"},
            description = "TC_LOGIN_04: Both fields empty show 'Required' on each field")
    public void emptyCredentialsShowRequiredErrors() {
        LoginPage login = loginPage().submitCredentials("", "");

        List<String> errors = login.getFieldErrors();
        Assert.assertEquals(errors.size(), 2, "Both fields should be flagged: " + errors);
        Assert.assertTrue(errors.stream().allMatch(e -> e.equals("Required")), "Unexpected messages: " + errors);
    }

    @Test(groups = {"regression", "login", "negative"},
            description = "TC_LOGIN_05: Empty username shows 'Required'")
    public void emptyUsernameShowsRequiredError() {
        LoginPage login = loginPage().submitCredentials("", ConfigReader.get("app.password"));

        Assert.assertEquals(login.getFieldErrors(), List.of("Required"));
    }

    @Test(groups = {"regression", "login", "negative"},
            description = "TC_LOGIN_06: Empty password shows 'Required'")
    public void emptyPasswordShowsRequiredError() {
        LoginPage login = loginPage().submitCredentials(ConfigReader.get("app.username"), "");

        Assert.assertEquals(login.getFieldErrors(), List.of("Required"));
    }

    @Test(groups = {"regression", "login"},
            description = "TC_LOGIN_07: Password is masked while typing")
    public void passwordFieldIsMasked() {
        LoginPage login = loginPage().enterPassword("SecretValue1");

        Assert.assertTrue(login.isPasswordMasked(), "Password input type must be 'password'");
    }

    @Test(groups = {"regression", "login"},
            description = "TC_LOGIN_09: 'Forgot your password?' opens the reset page")
    public void forgotPasswordLinkOpensResetPage() {
        LoginPage login = loginPage();
        login.clickForgotPassword();

        Assert.assertTrue(login.isOnPasswordResetPage(), "Should navigate to the password reset page");
    }
}
