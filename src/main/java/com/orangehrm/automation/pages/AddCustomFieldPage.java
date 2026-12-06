package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** PIM > Configuration > Custom Fields > Add. */
public class AddCustomFieldPage extends PimBasePage {

    private final By fieldName = inputByLabel("Field Name");
    private final By selectOptions = inputByLabel("Select Options");
    private final By saveButton = By.cssSelector("button[type='submit']");
    private final By cancelButton = By.xpath("//button[normalize-space()='Cancel']");

    public AddCustomFieldPage(WebDriver driver) {
        super(driver);
    }

    public AddCustomFieldPage waitUntilLoaded() {
        waits.urlContains("pim/saveCustomField");
        waits.visible(fieldName);
        waits.forLoader();
        return this;
    }

    public AddCustomFieldPage enterFieldName(String name) {
        type(fieldName, name);
        return this;
    }

    /** e.g. "Personal Details" */
    public AddCustomFieldPage chooseScreen(String screen) {
        selectOption("Screen", screen);
        return this;
    }

    /** "Text or Number" or "Drop Down" */
    public AddCustomFieldPage chooseType(String type) {
        selectOption("Type", type);
        return this;
    }

    /** Only shown when the type is "Drop Down"; comma separated, e.g. "Red,Green,Blue". */
    public AddCustomFieldPage enterDropDownOptions(String commaSeparatedOptions) {
        type(selectOptions, commaSeparatedOptions);
        return this;
    }

    public AddCustomFieldPage save() {
        click(saveButton);
        return this;
    }

    /** Save and wait until the list page is shown again (successful save). */
    public CustomFieldsPage saveExpectingSuccess() {
        click(saveButton);
        return new CustomFieldsPage(driver).waitUntilLoaded();
    }

    public CustomFieldsPage cancel() {
        click(cancelButton);
        return new CustomFieldsPage(driver).waitUntilLoaded();
    }
}
