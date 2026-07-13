package com.orangehrm.automation.stepdefinitions;

import com.orangehrm.automation.pages.DashboardPage;
import com.orangehrm.automation.pages.LoginPage;
import com.orangehrm.automation.pages.PimEmployeeListPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/** Gherkin-to-Java bindings for pim_employee_list.feature — calls pages only, no locators. */
public class PimEmployeeListSteps {

    private PimEmployeeListPage pimEmployeeListPage;

    @Given("the admin is logged in and on the dashboard")
    public void adminLoggedInOnDashboard() {
        DashboardPage dashboardPage = new LoginPage().loginAs("Admin", "admin123");
        Assert.assertTrue(dashboardPage.isAt(), "Expected to land on the dashboard");
    }

    @When("the admin navigates to the PIM employee list")
    public void navigateToPim() {
        pimEmployeeListPage = new DashboardPage().goToPim();
    }

    @When("filters the list to {string}")
    public void filterList(String includeOption) {
        pimEmployeeListPage = pimEmployeeListPage.filterByInclude(includeOption);
    }

    @Then("the Include filter should show {string}")
    public void includeFilterShows(String expected) {
        Assert.assertEquals(pimEmployeeListPage.getIncludeFilterValue(), expected);
    }

    @Then("at least one employee row should be visible")
    public void atLeastOneRowVisible() {
        Assert.assertTrue(pimEmployeeListPage.getEmployeeRowCount() > 0);
    }

    @When("opens the delete confirmation for the first employee")
    public void opensDeleteConfirmation() {
        pimEmployeeListPage = pimEmployeeListPage.openDeleteConfirmationForFirstRow();
    }

    @Then("the delete confirmation dialog should be visible")
    public void deleteConfirmationDialogVisible() {
        Assert.assertTrue(pimEmployeeListPage.isDeleteConfirmationVisible());
    }

    @When("the admin cancels the delete confirmation")
    public void cancelsDeleteConfirmation() {
        pimEmployeeListPage = pimEmployeeListPage.cancelDeleteConfirmation();
    }
}
