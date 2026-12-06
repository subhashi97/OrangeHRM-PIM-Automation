package com.orangehrm.automation.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

public final class ScreenshotUtils {

    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");

    private ScreenshotUtils() {
    }

    public static String asBase64(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
    }

    /** Saves a PNG under target/screenshots and returns its path (null if it could not be saved). */
    public static Path save(WebDriver driver, String name) {
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            byte[] bytes = Base64.getDecoder().decode(asBase64(driver));
            Path file = SCREENSHOT_DIR.resolve(name.replaceAll("[^a-zA-Z0-9-_]", "_") + ".png");
            Files.write(file, bytes);
            return file;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
