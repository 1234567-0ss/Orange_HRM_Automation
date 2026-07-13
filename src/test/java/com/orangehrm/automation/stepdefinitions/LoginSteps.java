package com.orangehrm.automation.stepdefinitions;

import com.orangehrm.automation.pages.DashboardPage;
import com.orangehrm.automation.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/** Gherkin-to-Java bindings for login.feature — calls pages only, no locators. */
public class LoginSteps {

    private LoginPage loginPage = new LoginPage();

    @Given("the user is on the OrangeHRM login page")
    public void theUserIsOnTheLoginPage() {
        Assert.assertTrue(loginPage.isAt(), "Expected to be on the login page");
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsIn(String username, String password) {
        loginPage.loginAs(username, password);
    }

    @Then("the user should land on the dashboard")
    public void theUserLandsOnDashboard() {
        Assert.assertTrue(new DashboardPage().isAt(), "Expected to land on the dashboard");
    }

    @When("the user attempts to log in with username {string} and password {string}")
    public void theUserAttemptsInvalidLogin(String username, String password) {
        loginPage = loginPage.submitInvalidLogin(username, password);
    }

    @Then("an error message {string} should be displayed")
    public void anErrorMessageShouldBeDisplayed(String expectedMessage) {
        Assert.assertEquals(loginPage.getErrorMessage(), expectedMessage);
    }

    @When("the user logs out")
    public void theUserLogsOut() {
        loginPage = new DashboardPage().logout();
    }
}
