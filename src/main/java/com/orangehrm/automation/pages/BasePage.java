package com.orangehrm.automation.pages;

import com.orangehrm.automation.config.ConfigReader;
import com.orangehrm.automation.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Parent of every page object. Holds the reusable element actions (click, type, select...)
 * and the pieces that appear on every OrangeHRM page (toast messages, validation errors,
 * top-right user menu, delete confirmation dialog).
 */
public abstract class BasePage {

    private static final By TOAST_MESSAGE = By.cssSelector(".oxd-toast .oxd-text--toast-message");
    private static final By FIELD_ERRORS = By.cssSelector(".oxd-input-field-error-message");
    private static final By USER_DROPDOWN = By.cssSelector(".oxd-userdropdown-tab");
    private static final By LOGOUT_LINK = By.xpath("//a[normalize-space()='Logout']");
    private static final By CONFIRM_DELETE = By.xpath("//button[normalize-space()='Yes, Delete']");

    protected final WebDriver driver;
    protected final WaitUtils waits;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waits = new WaitUtils(driver);
    }

    // ------------------------------------------------------------------ navigation

    protected void openPath(String path) {
        driver.get(ConfigReader.get("base.url") + path);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ------------------------------------------------------------------ generic element actions

    protected void click(By locator) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                waits.loaderGone();
                waits.clickable(locator).click();
                return;
            } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
                if (attempt == 3) {
                    throw e;
                }
            }
        }
    }

    /** Clears the field the way a user would (select all + delete) and types the text. */
    protected void type(By locator, String text) {
        click(locator); // waits for the loader overlay and retries if the click is intercepted
        WebElement element = waits.visible(locator);
        Keys selectAllKey = System.getProperty("os.name").toLowerCase().contains("mac") ? Keys.COMMAND : Keys.CONTROL;
        element.sendKeys(Keys.chord(selectAllKey, "a"));
        element.sendKeys(Keys.BACK_SPACE);
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected String getText(By locator) {
        return waits.visible(locator).getText().trim();
    }

    protected String getValue(By locator) {
        String value = waits.visible(locator).getAttribute("value");
        return value == null ? "" : value;
    }

    protected boolean isDisplayed(By locator) {
        return waits.isVisible(locator);
    }

    protected void jsClick(By locator) {
        WebElement element = waits.visible(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    // ------------------------------------------------------------------ OrangeHRM form helpers

    /**
     * Nearest ancestor whose class list contains the exact token "oxd-input-group".
     * A plain contains(@class,'oxd-input-group') would also match the inner
     * "oxd-input-group__label-wrapper" div, which holds only the label and no input.
     */
    private static final String INPUT_GROUP =
            "/ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' oxd-input-group ')][1]";

    /** Text input that belongs to the label with this exact text. */
    protected final By inputByLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']" + INPUT_GROUP + "//input");
    }

    /** Custom OrangeHRM dropdown that belongs to the label with this exact text. */
    protected final By selectByLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']" + INPUT_GROUP
                + "//div[contains(@class,'oxd-select-text-input')]");
    }

    /** Opens the dropdown for the label and picks the option with this exact text. */
    protected void selectOption(String label, String option) {
        By optionLocator = By.xpath("//div[@role='listbox']//span[normalize-space()='" + option + "']");
        // The list can close if the form re-renders while it is opening, so reopen it once if needed.
        for (int attempt = 1; attempt <= 2; attempt++) {
            click(selectByLabel(label));
            if (waits.isVisible(optionLocator)) {
                click(optionLocator);
                return;
            }
        }
        waits.visible(optionLocator); // final attempt: fails with a clear timeout message
        click(optionLocator);
    }

    // ------------------------------------------------------------------ messages

    /** True if a toast containing the text appears (e.g. "Successfully Saved"). */
    public boolean waitForToast(String text) {
        return waits.textPresent(TOAST_MESSAGE, text);
    }

    /** All inline validation messages currently on screen (e.g. "Required"). Empty list if none. */
    public List<String> getFieldErrors() {
        if (!waits.isVisible(FIELD_ERRORS)) {
            return java.util.Collections.emptyList();
        }
        return driver.findElements(FIELD_ERRORS).stream()
                .map(e -> e.getText().trim())
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ table rows (shared by list pages)

    private By rowWithText(String text) {
        return By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + text + "']]");
    }

    public boolean isRowPresent(String text) {
        return waits.isVisible(rowWithText(text));
    }

    /** Clicks the trash icon of the row containing the text, then confirms in the dialog. */
    protected void deleteRow(String text) {
        click(By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + text
                + "']]//button[.//i[contains(@class,'bi-trash')]]"));
        click(CONFIRM_DELETE);
        waitForToast("Successfully Deleted");
        waits.forLoader();
    }

    public int getRowCount() {
        return driver.findElements(By.cssSelector(".oxd-table-card")).size();
    }

    // ------------------------------------------------------------------ sidebar / header

    protected void openSidebarMenu(String name) {
        click(By.xpath("//a[contains(@class,'oxd-main-menu-item')][normalize-space()='" + name + "']"));
    }

    /** Logs out through the user menu in the top-right corner (available on every page). */
    public LoginPage logout() {
        click(USER_DROPDOWN);
        click(LOGOUT_LINK);
        return new LoginPage(driver).waitUntilLoaded();
    }
}
