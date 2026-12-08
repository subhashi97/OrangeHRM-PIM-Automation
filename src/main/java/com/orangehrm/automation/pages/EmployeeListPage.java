package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EmployeeListPage extends PimBasePage {

    public static final String PATH = "/web/index.php/pim/viewEmployeeList";

    private final By heading = By.xpath("//h5[normalize-space()='Employee Information']");
    private final By nameInput = inputByLabel("Employee Name");
    private final By idInput = inputByLabel("Employee Id");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By resetButton = By.xpath("//button[normalize-space()='Reset']");
    private final By recordsSummary = By.xpath("//span[contains(normalize-space(),'Found')]");

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public EmployeeListPage open() {
        openPath(PATH);
        return waitUntilLoaded();
    }

    public EmployeeListPage waitUntilLoaded() {
        waits.urlContains("pim/viewEmployeeList");
        waits.visible(heading);
        waits.visible(searchButton);
        waits.forLoader();
        return this;
    }

    public boolean isHeadingDisplayed() {
        return isDisplayed(heading);
    }

    private void clickSearch() {
        click(searchButton);
        waits.forLoader();
    }

    public EmployeeListPage searchByEmployeeId(String id) {
        type(idInput, id);
        clickSearch();
        return this;
    }

    /** Types the name and picks the matching suggestion (the field only accepts suggested employees). */
    public EmployeeListPage searchByEmployeeName(String fullName) {
        type(nameInput, fullName);
        click(By.xpath("//div[@role='listbox']//span[contains(normalize-space(),'" + fullName + "')]"));
        clickSearch();
        return this;
    }

    /** Types a name without choosing a suggestion, then clicks Search (used for the unknown-name scenario). */
    public EmployeeListPage searchByUnselectedName(String text) {
        type(nameInput, text);
        clickSearch();
        return this;
    }

    public EmployeeListPage reset() {
        click(resetButton);
        waits.forLoader();
        return this;
    }

    public String getEmployeeNameFieldValue() {
        return getValue(nameInput);
    }

    public String getEmployeeIdFieldValue() {
        return getValue(idInput);
    }

    /** "(1) Record Found", "(25) Records Found" or "No Records Found". */
    public String getRecordsSummary() {
        return getText(recordsSummary);
    }

    public boolean isEmployeeListed(String employeeId) {
        return isRowPresent(employeeId);
    }

    public EmployeeListPage deleteEmployee(String employeeId) {
        deleteRow(employeeId);
        return this;
    }
}
