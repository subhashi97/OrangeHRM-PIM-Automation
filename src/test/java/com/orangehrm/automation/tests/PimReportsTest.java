package com.orangehrm.automation.tests;

import com.orangehrm.automation.pages.AddReportPage;
import com.orangehrm.automation.pages.PimReportsPage;
import com.orangehrm.automation.utils.AssertUtils;
import com.orangehrm.automation.utils.DataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class PimReportsTest extends BaseTest {

    private PimReportsPage openReports() {
        return loginAsAdmin().openPim().openReports();
    }

    @Test(groups = {"smoke", "pim", "reports"},
            description = "TC_REP_01: Reports page opens and lists the predefined reports")
    public void reportsPageLoads() {
        PimReportsPage reports = openReports();

        Assert.assertTrue(reports.isHeadingDisplayed(), "'Employee Reports' heading expected");
        Assert.assertTrue(reports.getRowCount() > 0, "At least one predefined report is expected");
    }

    @Test(groups = {"regression", "pim", "reports"},
            description = "TC_REP_02: Search for an existing report by name")
    public void searchExistingReportByName() {
        PimReportsPage reports = openReports();
        String existingName = reports.getFirstReportName();

        reports.searchByReportName(existingName);

        Assert.assertTrue(reports.isReportListed(existingName), "Report '" + existingName + "' should be listed");
        Assert.assertTrue(reports.getRecordsSummary().contains("Found"));
    }

    @Test(groups = {"regression", "pim", "reports", "negative"},
            description = "TC_REP_03: Search for an unknown report shows no result")
    public void searchUnknownReportShowsNoResult() {
        PimReportsPage reports = openReports();

        reports.searchByReportName(DataGenerator.uniqueName("NoSuchReport"));

        // The field may either flag the text as invalid or the search may return nothing - both mean "not found".
        boolean noRecords = reports.getRowCount() == 0;
        boolean flaggedInvalid = reports.getFieldErrors().stream().anyMatch(e -> e.toLowerCase().contains("invalid"));
        Assert.assertTrue(noRecords || flaggedInvalid,
                "Unknown report must not return results (rows=" + reports.getRowCount() + ")");
    }

    @Test(groups = {"regression", "pim", "reports"},
            description = "TC_REP_04: Create a custom report and delete it")
    public void createAndDeleteCustomReport() {
        String name = DataGenerator.uniqueName("AutoReport");
        registerCleanup(() -> deleteReportIfExists(name));

        boolean saved = openReports().clickAdd()
                .enterReportName(name)
                .addDisplayField("Personal", "Employee Id")
                .saveExpectingSuccess();
        Assert.assertTrue(saved, "Success message expected after saving");

        PimReportsPage reports = new PimReportsPage(driver()).open().searchByReportName(name);
        Assert.assertTrue(reports.isReportListed(name), "New report should be in the list");

        reports.deleteReport(name);
        reports.searchByReportName(name);
        Assert.assertFalse(reports.isReportListed(name), "Report should be gone after delete");
    }

    @Test(groups = {"regression", "pim", "reports", "negative"},
            description = "TC_REP_05: Report name is mandatory")
    public void reportNameIsRequired() {
        AddReportPage addReport = openReports().clickAdd()
                .addDisplayField("Personal", "Employee Id")
                .save();

        Assert.assertTrue(addReport.getFieldErrors().contains("Required"),
                "Required error expected on Report Name: " + addReport.getFieldErrors());
        Assert.assertTrue(addReport.getCurrentUrl().contains("definePredefinedReport"), "Must stay on Add Report");
    }

    @Test(groups = {"regression", "pim", "reports", "negative"},
            description = "TC_REP_06: Duplicate report name is rejected")
    public void duplicateReportNameIsRejected() {
        String name = DataGenerator.uniqueName("AutoReport");
        registerCleanup(() -> deleteReportIfExists(name));

        boolean firstSaved = openReports().clickAdd()
                .enterReportName(name)
                .addDisplayField("Personal", "Employee Id")
                .saveExpectingSuccess();
        Assert.assertTrue(firstSaved, "Precondition: first report must be saved");

        AddReportPage second = new PimReportsPage(driver()).open().clickAdd()
                .enterReportName(name)
                .addDisplayField("Personal", "Employee Id")
                .save();

        List<String> errors = second.getFieldErrors();
        AssertUtils.assertAnyContains(errors, "already exists");
    }
}
