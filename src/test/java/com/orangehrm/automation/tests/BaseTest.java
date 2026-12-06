package com.orangehrm.automation.tests;

import com.orangehrm.automation.config.ConfigReader;
import com.orangehrm.automation.driver.DriverFactory;
import com.orangehrm.automation.pages.AddEmployeePage;
import com.orangehrm.automation.pages.DashboardPage;
import com.orangehrm.automation.pages.EmployeeListPage;
import com.orangehrm.automation.pages.LoginPage;
import com.orangehrm.automation.pages.PimReportsPage;
import com.orangehrm.automation.pages.CustomFieldsPage;
import com.orangehrm.automation.utils.DataGenerator;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Every test starts with a fresh browser on the login page and ends by removing the data it created.
 * Tests stay independent: they can run alone, in any order, or in parallel.
 */
public abstract class BaseTest {

    private final ThreadLocal<Deque<Runnable>> cleanups = ThreadLocal.withInitial(ArrayDeque::new);

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        driver().get(ConfigReader.get("base.url") + LoginPage.PATH);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        Deque<Runnable> tasks = cleanups.get();
        while (!tasks.isEmpty()) {
            try {
                tasks.pop().run();
            } catch (RuntimeException e) {
                System.err.println("[cleanup] skipped: " + e.getMessage());
            }
        }
        cleanups.remove();
        DriverFactory.quitDriver();
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    protected LoginPage loginPage() {
        return new LoginPage(driver()).waitUntilLoaded();
    }

    protected DashboardPage loginAsAdmin() {
        return loginPage().loginAs(ConfigReader.get("app.username"), ConfigReader.get("app.password"));
    }

    /** Registers an action that runs after the test (last registered runs first), even if the test fails. */
    protected void registerCleanup(Runnable task) {
        cleanups.get().push(task);
    }

    // ------------------------------------------------------------------ data helpers (shared by several test classes)

    /** Creates an employee through the UI (direct URL, already logged in) and schedules its deletion. */
    protected String createEmployee(String firstName, String lastName) {
        String id = DataGenerator.employeeId();
        registerCleanup(() -> deleteEmployeeIfExists(id));
        new AddEmployeePage(driver()).open()
                .enterName(firstName, "", lastName)
                .enterEmployeeId(id)
                .saveExpectingSuccess();
        return id;
    }

    protected void deleteEmployeeIfExists(String employeeId) {
        EmployeeListPage list = new EmployeeListPage(driver()).open();
        list.searchByEmployeeId(employeeId);
        if (list.isEmployeeListed(employeeId)) {
            list.deleteEmployee(employeeId);
        }
    }

    protected void deleteReportIfExists(String reportName) {
        PimReportsPage reports = new PimReportsPage(driver()).open();
        reports.searchByReportName(reportName);
        if (reports.isReportListed(reportName)) {
            reports.deleteReport(reportName);
        }
    }

    protected void deleteCustomFieldIfExists(String fieldName) {
        CustomFieldsPage fields = new CustomFieldsPage(driver()).open();
        if (fields.isCustomFieldListed(fieldName)) {
            fields.deleteCustomField(fieldName);
        }
    }
}
