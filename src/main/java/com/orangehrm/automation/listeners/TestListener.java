package com.orangehrm.automation.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.orangehrm.automation.driver.DriverFactory;
import com.orangehrm.automation.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Connects TestNG results to the Extent HTML report and captures a screenshot on failure.
 * Registered in the suite XML files.
 */
public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            name += " [" + params[0] + "]";
        }
        ExtentTest test = ExtentManager.getInstance().createTest(name, result.getMethod().getDescription());
        String[] groups = result.getMethod().getGroups();
        if (groups.length > 0) {
            test.assignCategory(groups);
        }
        ExtentManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().pass("Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            try {
                String base64 = ScreenshotUtils.asBase64(driver);
                test.fail(result.getThrowable(),
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64, "Failure screenshot").build());
                ScreenshotUtils.save(driver, result.getMethod().getMethodName());
                return;
            } catch (RuntimeException ignored) {
                // browser already closed - fall through and report without a screenshot
            }
        }
        test.fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.skip(result.getThrowable() == null ? "Test skipped" : result.getThrowable().toString());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getInstance().flush();
    }
}
