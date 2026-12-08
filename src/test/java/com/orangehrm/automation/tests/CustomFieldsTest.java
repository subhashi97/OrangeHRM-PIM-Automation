package com.orangehrm.automation.tests;

import com.orangehrm.automation.pages.AddCustomFieldPage;
import com.orangehrm.automation.pages.CustomFieldsPage;
import com.orangehrm.automation.utils.AssertUtils;
import com.orangehrm.automation.utils.DataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * PIM > Configuration > Custom Fields.
 * Note: OrangeHRM allows a maximum of 10 custom fields. Each test deletes the field it creates,
 * but if the shared demo site is already full, clear old fields manually first.
 */
public class CustomFieldsTest extends BaseTest {

    private CustomFieldsPage openCustomFields() {
        return loginAsAdmin().openPim().openCustomFields();
    }

    @Test(groups = {"smoke", "pim", "custom-fields"},
            description = "TC_CF_01: Custom Fields page opens from Configuration menu")
    public void customFieldsPageLoads() {
        CustomFieldsPage page = openCustomFields();

        Assert.assertTrue(page.isHeadingDisplayed(), "'Custom Fields' heading expected");
        Assert.assertTrue(page.isAddButtonDisplayed(), "Add button expected");
    }

    @Test(groups = {"regression", "pim", "custom-fields"},
            description = "TC_CF_02: Add a Text or Number custom field")
    public void addTextCustomField() {
        String name = DataGenerator.uniqueName("AutoText");
        registerCleanup(() -> deleteCustomFieldIfExists(name));

        CustomFieldsPage list = openCustomFields().clickAdd()
                .enterFieldName(name)
                .chooseScreen("Personal Details")
                .chooseType("Text or Number")
                .saveExpectingSuccess();

        Assert.assertTrue(list.isCustomFieldListed(name), "New custom field should appear in the list");
    }

    @Test(groups = {"regression", "pim", "custom-fields"},
            description = "TC_CF_03: Add a Drop Down custom field with options")
    public void addDropDownCustomField() {
        String name = DataGenerator.uniqueName("AutoDrop");
        registerCleanup(() -> deleteCustomFieldIfExists(name));

        CustomFieldsPage list = openCustomFields().clickAdd()
                .enterFieldName(name)
                .chooseScreen("Personal Details")
                .chooseType("Drop Down")
                .enterDropDownOptions("Red,Green,Blue")
                .saveExpectingSuccess();

        Assert.assertTrue(list.isCustomFieldListed(name), "New drop-down field should appear in the list");
    }

    @Test(groups = {"regression", "pim", "custom-fields"},
            description = "TC_CF_04: Delete a custom field")
    public void deleteCustomField() {
        String name = DataGenerator.uniqueName("AutoDel");
        registerCleanup(() -> deleteCustomFieldIfExists(name));

        CustomFieldsPage list = openCustomFields().clickAdd()
                .enterFieldName(name)
                .chooseScreen("Personal Details")
                .chooseType("Text or Number")
                .saveExpectingSuccess();
        Assert.assertTrue(list.isCustomFieldListed(name), "Precondition: field must exist");

        list.deleteCustomField(name);

        Assert.assertFalse(list.isCustomFieldListed(name), "Custom field should be removed after delete");
    }

    @Test(groups = {"regression", "pim", "custom-fields"},
            description = "TC_CF_05: Cancel returns to the list without saving")
    public void cancelDoesNotSaveCustomField() {
        String name = DataGenerator.uniqueName("AutoCancel");
        registerCleanup(() -> deleteCustomFieldIfExists(name));

        CustomFieldsPage list = openCustomFields().clickAdd()
                .enterFieldName(name)
                .chooseScreen("Personal Details")
                .chooseType("Text or Number")
                .cancel();

        Assert.assertFalse(list.isCustomFieldListed(name), "Cancelled field must not be saved");
    }

    @Test(groups = {"regression", "pim", "custom-fields", "negative"},
            description = "TC_CF_06: Empty form shows 'Required' for Field Name, Screen and Type")
    public void emptyFormShowsRequiredErrors() {
        AddCustomFieldPage form = openCustomFields().clickAdd().save();

        List<String> errors = form.getFieldErrors();
        Assert.assertEquals(errors.size(), 3, "Field Name, Screen and Type must be flagged: " + errors);
        Assert.assertTrue(errors.stream().allMatch(e -> e.equals("Required")), "Unexpected messages: " + errors);
        Assert.assertTrue(form.getCurrentUrl().contains("saveCustomField"), "Must stay on the form");
    }

    @Test(groups = {"regression", "pim", "custom-fields", "negative"},
            description = "TC_CF_07: Drop Down type requires options")
    public void dropDownWithoutOptionsShowsRequiredError() {
        AddCustomFieldPage form = openCustomFields().clickAdd()
                .enterFieldName(DataGenerator.uniqueName("AutoNoOpt"))
                .chooseScreen("Personal Details")
                .chooseType("Drop Down")
                .save();

        Assert.assertTrue(form.getFieldErrors().contains("Required"),
                "Select Options should be flagged as Required: " + form.getFieldErrors());
        Assert.assertTrue(form.getCurrentUrl().contains("saveCustomField"), "Must stay on the form");
    }

    @Test(groups = {"regression", "pim", "custom-fields", "negative"},
            description = "TC_CF_08: Duplicate custom field name is rejected")
    public void duplicateCustomFieldNameIsRejected() {
        String name = DataGenerator.uniqueName("AutoDup");
        registerCleanup(() -> deleteCustomFieldIfExists(name));

        CustomFieldsPage list = openCustomFields().clickAdd()
                .enterFieldName(name)
                .chooseScreen("Personal Details")
                .chooseType("Text or Number")
                .saveExpectingSuccess();
        Assert.assertTrue(list.isCustomFieldListed(name), "Precondition: first field must exist");

        AddCustomFieldPage form = list.clickAdd()
                .enterFieldName(name)
                .chooseScreen("Personal Details")
                .chooseType("Text or Number")
                .save();

        AssertUtils.assertAnyContains(form.getFieldErrors(), "already exists");
    }
}
