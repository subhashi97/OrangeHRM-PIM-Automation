package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AddEmployeePage extends PimBasePage {

    public static final String PATH = "/web/index.php/pim/addEmployee";

    private final By firstName = By.name("firstName");
    private final By middleName = By.name("middleName");
    private final By lastName = By.name("lastName");
    private final By employeeId = inputByLabel("Employee Id");
    private final By createLoginToggle = By.cssSelector(".oxd-switch-input");
    private final By username = inputByLabel("Username");
    private final By password = inputByLabel("Password");
    private final By confirmPassword = inputByLabel("Confirm Password");
    private final By saveButton = By.cssSelector("button[type='submit']");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public AddEmployeePage open() {
        openPath(PATH);
        return waitUntilLoaded();
    }

    public AddEmployeePage waitUntilLoaded() {
        waits.urlContains("pim/addEmployee");
        waits.visible(firstName);
        waitForEmployeeIdPrefill();
        return this;
    }

    /** The form pre-fills the next free Employee Id asynchronously; typing before that would be overwritten. */
    private void waitForEmployeeIdPrefill() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                    ExpectedConditions.not(ExpectedConditions.attributeToBe(employeeId, "value", "")));
        } catch (TimeoutException ignored) {
            // field stayed empty - the tests set an explicit id anyway
        }
    }

    public AddEmployeePage enterName(String first, String middle, String last) {
        type(firstName, first);
        type(middleName, middle);
        type(lastName, last);
        return this;
    }

    public AddEmployeePage enterEmployeeId(String id) {
        type(employeeId, id);
        return this;
    }

    public String getEmployeeId() {
        return getValue(employeeId);
    }

    public AddEmployeePage enableLoginDetails() {
        click(createLoginToggle);
        waits.visible(username);
        return this;
    }

    public AddEmployeePage enterLoginDetails(String user, String pass, String confirm) {
        type(username, user);
        type(password, pass);
        type(confirmPassword, confirm);
        return this;
    }

    /** Clicks Save and stays on the page (use when validation errors are expected). */
    public AddEmployeePage save() {
        click(saveButton);
        return this;
    }

    /** Clicks Save and waits for the Personal Details page that opens after a successful save. */
    public PersonalDetailsPage saveExpectingSuccess() {
        click(saveButton);
        return new PersonalDetailsPage(driver).waitUntilLoaded();
    }
}
