package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Common top navigation of the PIM module (Configuration, Employee List, Add Employee, Reports).
 * All PIM pages extend this class so they can navigate to each other like a real user.
 */
public abstract class PimBasePage extends BasePage {

    protected PimBasePage(WebDriver driver) {
        super(driver);
    }

    private By topTab(String name) {
        return By.xpath("//a[contains(@class,'oxd-topbar-body-nav-tab-item')][normalize-space()='" + name + "']");
    }

    public AddEmployeePage openAddEmployee() {
        click(topTab("Add Employee"));
        return new AddEmployeePage(driver).waitUntilLoaded();
    }

    public EmployeeListPage openEmployeeList() {
        click(topTab("Employee List"));
        return new EmployeeListPage(driver).waitUntilLoaded();
    }

    public PimReportsPage openReports() {
        click(topTab("Reports"));
        return new PimReportsPage(driver).waitUntilLoaded();
    }

    /** Configuration (drop-down menu) > Custom Fields. */
    public CustomFieldsPage openCustomFields() {
        click(By.xpath("//span[contains(@class,'oxd-topbar-body-nav-tab-item')][normalize-space()='Configuration']"));
        click(By.xpath("//a[contains(@class,'oxd-topbar-body-nav-tab-link')][normalize-space()='Custom Fields']"));
        return new CustomFieldsPage(driver).waitUntilLoaded();
    }
}
