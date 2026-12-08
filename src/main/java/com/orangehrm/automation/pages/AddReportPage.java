package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** PIM > Reports > Add (define a custom report). */
public class AddReportPage extends PimBasePage {

    private final By reportName = inputByLabel("Report Name");
    // The "+" button that sits next to the "Select Display Field" drop-down (same grid item)
    private final By addDisplayFieldButton = By.xpath(
            "//label[normalize-space()='Select Display Field']"
                    + "/ancestor::div[contains(@class,'oxd-grid-item')][1]//button[contains(@class,'orangehrm-report-icon')]");
    private final By saveButton = By.cssSelector("button[type='submit']");

    public AddReportPage(WebDriver driver) {
        super(driver);
    }

    public AddReportPage waitUntilLoaded() {
        waits.urlContains("pim/definePredefinedReport");
        waits.visible(reportName);
        waits.forLoader();
        return this;
    }

    public AddReportPage enterReportName(String name) {
        type(reportName, name);
        return this;
    }

    /** Chooses a field group + field (e.g. "Personal" / "Employee Id") and adds it to the report. */
    public AddReportPage addDisplayField(String group, String field) {
        selectOption("Select Display Field Group", group);
        selectOption("Select Display Field", field);
        click(addDisplayFieldButton);
        return this;
    }

    /** Clicks Save and stays on the form (use when validation errors are expected). */
    public AddReportPage save() {
        click(saveButton);
        return this;
    }

    /**
     * Clicks Save and waits for the success outcome: a "Successfully Saved" toast, then the app
     * opens the new report (pim/displayPredefinedReport/{id}). Waiting for that navigation matters:
     * navigating away while it is still in flight makes the next page load race with it.
     * Returns true if the toast was seen.
     */
    public boolean saveExpectingSuccess() {
        click(saveButton);
        boolean toastShown = waitForToast("Successfully Saved");
        waits.urlContains("pim/displayPredefinedReport");
        waits.forLoader();
        return toastShown;
    }
}
