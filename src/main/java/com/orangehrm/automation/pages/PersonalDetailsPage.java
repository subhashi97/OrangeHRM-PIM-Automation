package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page shown right after an employee has been saved. */
public class PersonalDetailsPage extends PimBasePage {

    private final By employeeNameHeader = By.cssSelector(".orangehrm-edit-employee-name h6");

    public PersonalDetailsPage(WebDriver driver) {
        super(driver);
    }

    public PersonalDetailsPage waitUntilLoaded() {
        waits.urlContains("pim/viewPersonalDetails");
        waits.visible(employeeNameHeader);
        // The header is rendered empty first and filled in when the employee record arrives.
        waits.textNotEmpty(employeeNameHeader);
        return this;
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("pim/viewPersonalDetails");
    }

    /** Name shown above the employee record (first + last name). */
    public String getEmployeeName() {
        return getText(employeeNameHeader);
    }
}
