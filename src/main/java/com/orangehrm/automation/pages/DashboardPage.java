package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DashboardPage extends BasePage {

    public static final String PATH = "/web/index.php/dashboard/index";

    private final By breadcrumbTitle = By.cssSelector(".oxd-topbar-header-breadcrumb-module");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public DashboardPage waitUntilLoaded() {
        waits.urlContains("/dashboard/index");
        waits.visible(breadcrumbTitle);
        return this;
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("/dashboard/index") && isDisplayed(breadcrumbTitle);
    }

    public String getHeaderTitle() {
        return getText(breadcrumbTitle);
    }

    /** Opens the PIM module from the left menu; PIM lands on the Employee List. */
    public EmployeeListPage openPim() {
        openSidebarMenu("PIM");
        return new EmployeeListPage(driver).waitUntilLoaded();
    }
}
