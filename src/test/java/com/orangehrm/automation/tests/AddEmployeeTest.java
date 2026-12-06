package com.orangehrm.automation.tests;

import com.orangehrm.automation.pages.AddEmployeePage;
import com.orangehrm.automation.pages.PersonalDetailsPage;
import com.orangehrm.automation.utils.AssertUtils;
import com.orangehrm.automation.utils.DataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class AddEmployeeTest extends BaseTest {

    private static final String VALID_PASSWORD = "Test@1234";

    /** Logs in and opens PIM > Add Employee through the menus, like a user. */
    private AddEmployeePage openAddEmployee() {
        return loginAsAdmin().openPim().openAddEmployee();
    }

    // ------------------------------------------------------------------ positive

    @Test(groups = {"smoke", "pim", "add-employee"},
            description = "TC_ADD_01: Add employee with first and last name only")
    public void addEmployeeWithMandatoryFields() {
        String first = DataGenerator.uniqueName("Auto");
        String last = DataGenerator.uniqueName("User");
        String id = DataGenerator.employeeId();
        registerCleanup(() -> deleteEmployeeIfExists(id));

        PersonalDetailsPage details = openAddEmployee()
                .enterName(first, "", last)
                .enterEmployeeId(id)
                .saveExpectingSuccess();

        Assert.assertTrue(details.isLoaded(), "Personal Details page should open after save");
        Assert.assertEquals(details.getEmployeeName(), first + " " + last);
    }

    @Test(groups = {"regression", "pim", "add-employee"},
            description = "TC_ADD_02: Add employee with first, middle and last name and a custom Employee Id")
    public void addEmployeeWithAllNameFields() {
        String first = DataGenerator.uniqueName("Auto");
        String middle = DataGenerator.uniqueName("Mid");
        String last = DataGenerator.uniqueName("User");
        String id = DataGenerator.employeeId();
        registerCleanup(() -> deleteEmployeeIfExists(id));

        PersonalDetailsPage details = openAddEmployee()
                .enterName(first, middle, last)
                .enterEmployeeId(id)
                .saveExpectingSuccess();

        Assert.assertTrue(details.isLoaded());
        Assert.assertTrue(details.getEmployeeName().contains(first) && details.getEmployeeName().contains(last),
                "Header should show the entered name but was: " + details.getEmployeeName());
    }

    @Test(groups = {"regression", "pim", "add-employee"},
            description = "TC_ADD_03: Add employee with login details")
    public void addEmployeeWithLoginDetails() {
        String id = DataGenerator.employeeId();
        registerCleanup(() -> deleteEmployeeIfExists(id));

        PersonalDetailsPage details = openAddEmployee()
                .enterName(DataGenerator.uniqueName("Auto"), "", DataGenerator.uniqueName("Login"))
                .enterEmployeeId(id)
                .enableLoginDetails()
                .enterLoginDetails(DataGenerator.username(), VALID_PASSWORD, VALID_PASSWORD)
                .saveExpectingSuccess();

        Assert.assertTrue(details.isLoaded(), "Employee with login details should be saved");
    }

    @Test(groups = {"regression", "pim", "add-employee", "boundary"},
            description = "TC_ADD_09: First name of exactly 30 characters is accepted (boundary)")
    public void firstNameWithExactly30CharactersIsAccepted() {
        String first = DataGenerator.stringOfLength(30);
        String id = DataGenerator.employeeId();
        registerCleanup(() -> deleteEmployeeIfExists(id));

        PersonalDetailsPage details = openAddEmployee()
                .enterName(first, "", DataGenerator.uniqueName("User"))
                .enterEmployeeId(id)
                .saveExpectingSuccess();

        Assert.assertTrue(details.isLoaded(), "30 characters is the maximum allowed and must be accepted");
    }

    // ------------------------------------------------------------------ negative

    @Test(groups = {"regression", "pim", "add-employee", "negative"},
            description = "TC_ADD_04: First name is mandatory")
    public void firstNameIsRequired() {
        AddEmployeePage page = openAddEmployee()
                .enterName("", "", DataGenerator.uniqueName("User"))
                .save();

        Assert.assertEquals(page.getFieldErrors(), List.of("Required"));
        Assert.assertTrue(page.getCurrentUrl().contains("pim/addEmployee"), "Must stay on Add Employee");
    }

    @Test(groups = {"regression", "pim", "add-employee", "negative"},
            description = "TC_ADD_05: Last name is mandatory")
    public void lastNameIsRequired() {
        AddEmployeePage page = openAddEmployee()
                .enterName(DataGenerator.uniqueName("Auto"), "", "")
                .save();

        Assert.assertEquals(page.getFieldErrors(), List.of("Required"));
    }

    @Test(groups = {"regression", "pim", "add-employee", "negative"},
            description = "TC_ADD_06: Saving an empty form flags first and last name")
    public void emptyFormShowsTwoRequiredErrors() {
        AddEmployeePage page = openAddEmployee()
                .enterName("", "", "")
                .save();

        List<String> errors = page.getFieldErrors();
        Assert.assertEquals(errors.size(), 2, "First and last name must be flagged: " + errors);
        Assert.assertTrue(errors.stream().allMatch(e -> e.equals("Required")));
    }

    @Test(groups = {"regression", "pim", "add-employee", "negative"},
            description = "TC_ADD_07: Duplicate Employee Id is rejected")
    public void duplicateEmployeeIdIsRejected() {
        loginAsAdmin();
        String existingId = createEmployee(DataGenerator.uniqueName("Auto"), DataGenerator.uniqueName("First"));

        AddEmployeePage page = new AddEmployeePage(driver()).open()
                .enterName(DataGenerator.uniqueName("Auto"), "", DataGenerator.uniqueName("Second"))
                .enterEmployeeId(existingId)
                .save();

        AssertUtils.assertAnyContains(page.getFieldErrors(), "already exists");
        Assert.assertTrue(page.getCurrentUrl().contains("pim/addEmployee"), "Second employee must not be saved");
    }

    @Test(groups = {"regression", "pim", "add-employee", "negative"},
            description = "TC_ADD_11: Password and confirm password must match")
    public void passwordMismatchIsRejected() {
        AddEmployeePage page = openAddEmployee()
                .enterName(DataGenerator.uniqueName("Auto"), "", DataGenerator.uniqueName("User"))
                .enableLoginDetails()
                .enterLoginDetails(DataGenerator.username(), VALID_PASSWORD, VALID_PASSWORD + "9")
                .save();

        AssertUtils.assertAnyContains(page.getFieldErrors(), "do not match");
    }

    // ------------------------------------------------------------------ edge / boundary

    @Test(groups = {"regression", "pim", "add-employee", "boundary", "negative"},
            description = "TC_ADD_08: First name longer than 30 characters is rejected (boundary)")
    public void firstNameOver30CharactersIsRejected() {
        AddEmployeePage page = openAddEmployee()
                .enterName(DataGenerator.stringOfLength(31), "", DataGenerator.uniqueName("User"))
                .save();

        AssertUtils.assertAnyContains(page.getFieldErrors(), "exceed 30");
    }

    @Test(groups = {"regression", "pim", "add-employee", "boundary", "negative"},
            description = "TC_ADD_10: Employee Id longer than 10 characters is rejected (boundary)")
    public void employeeIdOver10CharactersIsRejected() {
        AddEmployeePage page = openAddEmployee()
                .enterName(DataGenerator.uniqueName("Auto"), "", DataGenerator.uniqueName("User"))
                .enterEmployeeId("12345678901")
                .save();

        AssertUtils.assertAnyContains(page.getFieldErrors(), "exceed 10");
    }

    @Test(groups = {"regression", "pim", "add-employee", "boundary", "negative"},
            description = "TC_ADD_12: Password shorter than 7 characters is rejected")
    public void shortPasswordIsRejected() {
        AddEmployeePage page = openAddEmployee()
                .enterName(DataGenerator.uniqueName("Auto"), "", DataGenerator.uniqueName("User"))
                .enableLoginDetails()
                .enterLoginDetails(DataGenerator.username(), "Ab1", "Ab1")
                .save();

        AssertUtils.assertAnyContains(page.getFieldErrors(), "at least 7");
    }

    @Test(groups = {"regression", "pim", "add-employee", "boundary", "negative"},
            description = "TC_ADD_13: Username shorter than 5 characters is rejected")
    public void shortUsernameIsRejected() {
        AddEmployeePage page = openAddEmployee()
                .enterName(DataGenerator.uniqueName("Auto"), "", DataGenerator.uniqueName("User"))
                .enableLoginDetails()
                .enterLoginDetails("abc", VALID_PASSWORD, VALID_PASSWORD)
                .save();

        AssertUtils.assertAnyContains(page.getFieldErrors(), "at least 5");
    }
}
