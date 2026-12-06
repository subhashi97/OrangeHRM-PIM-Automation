package com.orangehrm.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** PIM > Configuration > Custom Fields (list). */
public class CustomFieldsPage extends PimBasePage {

    public static final String PATH = "/web/index.php/pim/listCustomFields";

    private final By heading = By.xpath("//*[self::h5 or self::h6][normalize-space()='Custom Fields']");
    private final By addButton = By.xpath("//button[normalize-space()='Add']");

    public CustomFieldsPage(WebDriver driver) {
        super(driver);
    }

    public CustomFieldsPage open() {
        openPath(PATH);
        return waitUntilLoaded();
    }

    public CustomFieldsPage waitUntilLoaded() {
        waits.urlContains("pim/listCustomFields");
        waits.visible(heading);
        waits.visible(addButton);
        waits.forLoader();
        return this;
    }

    public boolean isHeadingDisplayed() {
        return isDisplayed(heading);
    }

    public boolean isAddButtonDisplayed() {
        return isDisplayed(addButton);
    }

    public AddCustomFieldPage clickAdd() {
        click(addButton);
        return new AddCustomFieldPage(driver).waitUntilLoaded();
    }

    public boolean isCustomFieldListed(String fieldName) {
        return isRowPresent(fieldName);
    }

    public CustomFieldsPage deleteCustomField(String fieldName) {
        deleteRow(fieldName);
        return this;
    }
}
