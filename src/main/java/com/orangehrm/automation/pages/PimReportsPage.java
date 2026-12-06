package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** PIM > Reports (list of predefined and custom employee reports). */
public class PimReportsPage extends PimBasePage {

    public static final String PATH = "/web/index.php/pim/viewDefinedPredefinedReports";

    private final By heading = By.xpath("//h5[normalize-space()='Employee Reports']");
    private final By reportNameInput = inputByLabel("Report Name");
    private final By searchButton = By.xpath("//button[normalize-space()='Search']");
    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By firstReportName = By.cssSelector(".oxd-table-card .oxd-table-cell:nth-child(2) div");
    private final By recordsSummary = By.xpath("//span[contains(normalize-space(),'Found')]");

    public PimReportsPage(WebDriver driver) {
        super(driver);
    }

    public PimReportsPage open() {
        openPath(PATH);
        return waitUntilLoaded();
    }

    public PimReportsPage waitUntilLoaded() {
        waits.urlContains("pim/viewDefinedPredefinedReports");
        waits.visible(heading);
        waits.visible(addButton);
        waits.forLoader();
        return this;
    }

    public boolean isHeadingDisplayed() {
        return isDisplayed(heading);
    }

    public String getFirstReportName() {
        return getText(firstReportName);
    }

    /** Types the report name, picks the suggestion when the field offers one, then searches. */
    public PimReportsPage searchByReportName(String name) {
        type(reportNameInput, name);
        By suggestion = By.xpath("//div[@role='listbox']//span[normalize-space()='" + name + "']");
        if (waits.isVisible(suggestion)) {
            click(suggestion);
        }
        click(searchButton);
        waits.forLoader();
        return this;
    }

    public String getRecordsSummary() {
        return getText(recordsSummary);
    }

    public boolean isReportListed(String name) {
        return isRowPresent(name);
    }

    public AddReportPage clickAdd() {
        click(addButton);
        return new AddReportPage(driver).waitUntilLoaded();
    }

    public PimReportsPage deleteReport(String name) {
        deleteRow(name);
        return this;
    }
}
