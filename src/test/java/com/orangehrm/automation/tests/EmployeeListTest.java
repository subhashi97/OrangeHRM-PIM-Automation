package com.orangehrm.automation.tests;

import com.orangehrm.automation.pages.EmployeeListPage;
import com.orangehrm.automation.utils.DataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

public class EmployeeListTest extends BaseTest {

    @Test(groups = {"smoke", "pim", "employee-list"},
            description = "TC_LIST_01: Employee List opens from the PIM menu and shows records")
    public void employeeListPageLoads() {
        EmployeeListPage list = loginAsAdmin().openPim();

        Assert.assertTrue(list.isHeadingDisplayed(), "'Employee Information' heading expected");
        Assert.assertTrue(list.getRecordsSummary().contains("Found"), "Record count text expected");
        Assert.assertTrue(list.getRowCount() > 0, "Demo site should list at least one employee");
    }

    @Test(groups = {"regression", "pim", "employee-list"},
            description = "TC_LIST_02: Search by Employee Id returns exactly the matching employee")
    public void searchByEmployeeIdFindsEmployee() {
        loginAsAdmin();
        String id = createEmployee(DataGenerator.uniqueName("Auto"), DataGenerator.uniqueName("Search"));

        EmployeeListPage list = new EmployeeListPage(driver()).open().searchByEmployeeId(id);

        Assert.assertTrue(list.isEmployeeListed(id), "Employee " + id + " should be in the results");
        Assert.assertEquals(list.getRecordsSummary(), "(1) Record Found");
    }

    @Test(groups = {"regression", "pim", "employee-list"},
            description = "TC_LIST_03: Search by Employee Name (choosing the suggestion) finds the employee")
    public void searchByEmployeeNameFindsEmployee() {
        loginAsAdmin();
        String first = DataGenerator.uniqueName("Auto");
        String last = DataGenerator.uniqueName("Named");
        String id = createEmployee(first, last);

        EmployeeListPage list = new EmployeeListPage(driver()).open()
                .searchByEmployeeName(first + " " + last);

        Assert.assertTrue(list.isEmployeeListed(id), "Employee " + id + " should be in the results");
    }

    @Test(groups = {"regression", "pim", "employee-list", "negative"},
            description = "TC_LIST_04: Search with an unknown Employee Id shows 'No Records Found'")
    public void searchUnknownEmployeeIdShowsNoRecords() {
        EmployeeListPage list = loginAsAdmin().openPim().searchByEmployeeId("0000000000");

        Assert.assertEquals(list.getRecordsSummary(), "No Records Found");
        Assert.assertEquals(list.getRowCount(), 0);
    }

    @Test(groups = {"regression", "pim", "employee-list"},
            description = "TC_LIST_05: Reset clears the search filters")
    public void resetClearsSearchFilters() {
        EmployeeListPage list = loginAsAdmin().openPim().searchByEmployeeId("0000000000");
        Assert.assertEquals(list.getRecordsSummary(), "No Records Found");

        list.reset();

        Assert.assertEquals(list.getEmployeeIdFieldValue(), "", "Employee Id filter should be cleared");
        Assert.assertTrue(list.getRowCount() > 0, "Full list should be shown again after Reset");
    }

    @Test(groups = {"regression", "pim", "employee-list"},
            description = "TC_LIST_06: Deleting an employee removes it from the list")
    public void deleteEmployeeRemovesItFromList() {
        loginAsAdmin();
        String id = createEmployee(DataGenerator.uniqueName("Auto"), DataGenerator.uniqueName("Delete"));

        EmployeeListPage list = new EmployeeListPage(driver()).open().searchByEmployeeId(id);
        Assert.assertTrue(list.isEmployeeListed(id), "Precondition: employee must exist");

        list.deleteEmployee(id);
        list.searchByEmployeeId(id);

        Assert.assertEquals(list.getRecordsSummary(), "No Records Found");
    }

    @Test(groups = {"regression", "pim", "employee-list", "negative"},
            description = "TC_LIST_07: Searching by an Employee Name that matches no employee returns no records")
    public void unknownEmployeeNameReturnsNoRecords() {
        EmployeeListPage list = loginAsAdmin().openPim()
                .searchByUnselectedName(DataGenerator.uniqueName("NoSuchEmployee"));

        Assert.assertEquals(list.getRecordsSummary(), "No Records Found",
                "Free-text name search with no match should return an empty list");
    }
}
