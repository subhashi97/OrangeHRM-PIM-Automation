package com.orangehrm.automation.utils;

import com.orangehrm.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Central place for explicit waits. No Thread.sleep anywhere in the framework.
 */
public class WaitUtils {

    /** OrangeHRM shows these overlays while a form or table is loading. */
    private static final By LOADER = By.cssSelector(".oxd-form-loader, .oxd-loading-spinner");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds", 20)));
        this.wait.ignoring(StaleElementReferenceException.class);
        this.shortWait = new WebDriverWait(driver,
                Duration.ofSeconds(ConfigReader.getInt("short.wait.seconds", 8)));
        this.shortWait.ignoring(StaleElementReferenceException.class);
    }

    public WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Waits until the element has non-blank visible text (for content loaded after the element appears). */
    public void textNotEmpty(By locator) {
        wait.until(d -> !d.findElement(locator).getText().trim().isEmpty());
    }

    public void urlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    /** Waits for the loading overlay to go away (returns at once if there is none). */
    public void loaderGone() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(LOADER));
    }

    /**
     * Use after an action that triggers a reload (Search, Save...).
     * Gives the overlay a moment to appear, then waits for it to disappear.
     */
    public void forLoader() {
        try {
            new WebDriverWait(driver, Duration.ofMillis(1500))
                    .until(ExpectedConditions.presenceOfElementLocated(LOADER));
        } catch (TimeoutException ignored) {
            // loader never appeared - nothing to wait for
        }
        loaderGone();
    }

    /** True if the element becomes visible within the short timeout; never throws. */
    public boolean isVisible(By locator) {
        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** True if the element's text contains the value within the short timeout; never throws. */
    public boolean textPresent(By locator, String text) {
        try {
            return shortWait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isGone(By locator) {
        try {
            return shortWait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            return false;
        }
    }
}
