package com.orangehrm.automation.tests;

import com.orangehrm.automation.config.ConfigReader;
import com.orangehrm.automation.pages.DashboardPage;
import com.orangehrm.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LogoutTest extends BaseTest {

    @Test(groups = {"smoke", "logout"}, description = "TC_LOGOUT_01: Logout from the dashboard returns to login")
    public void logoutFromDashboard() {
        LoginPage login = loginAsAdmin().logout();

        Assert.assertTrue(login.isLoaded(), "Login page should be displayed after logout");
        Assert.assertTrue(login.getCurrentUrl().contains("auth/login"));
    }

    @Test(groups = {"regression", "logout"}, description = "TC_LOGOUT_02: Logout works from inside the PIM module")
    public void logoutFromPimModule() {
        LoginPage login = loginAsAdmin().openPim().logout();

        Assert.assertTrue(login.isLoaded(), "Login page should be displayed after logout from PIM");
    }

    @Test(groups = {"regression", "logout", "negative"},
            description = "TC_LOGOUT_03: Protected URL redirects to login after logout")
    public void protectedPageNotAccessibleAfterLogout() {
        loginAsAdmin().logout();

        driver().get(ConfigReader.get("base.url") + DashboardPage.PATH);

        LoginPage login = new LoginPage(driver());
        Assert.assertTrue(login.isLoaded(), "Session must be closed - login page expected");
        Assert.assertTrue(login.getCurrentUrl().contains("auth/login"));
    }

    /*
     * Observed behaviour: Back after logout shows the browser's cached copy of the dashboard
     * (bfcache), but the server session is already gone. The check that matters is that the
     * user cannot use that page: any reload sends them to the login page.
     * The cached page itself is logged as an observation in docs/Test_Cases.md (TC_LOGOUT_04).
     */
    @Test(groups = {"regression", "logout", "negative"},
            description = "TC_LOGOUT_04: After logout, Back + reload does not restore the session")
    public void browserBackAfterLogoutDoesNotRestoreSession() {
        loginAsAdmin().logout();

        driver().navigate().back();
        driver().navigate().refresh();

        LoginPage login = new LoginPage(driver());
        Assert.assertTrue(login.isLoaded(), "Login page expected: session must be closed after logout");
        Assert.assertTrue(login.getCurrentUrl().contains("auth/login"),
                "Dashboard must not be usable after logout, but URL was " + login.getCurrentUrl());
    }

    @Test(groups = {"regression", "logout", "negative"},
            description = "TC_LOGOUT_05: Direct dashboard URL without logging in redirects to login")
    public void dashboardNotAccessibleWithoutLogin() {
        driver().get(ConfigReader.get("base.url") + DashboardPage.PATH);

        Assert.assertTrue(new LoginPage(driver()).isLoaded(), "Anonymous user must be sent to the login page");
    }
}
