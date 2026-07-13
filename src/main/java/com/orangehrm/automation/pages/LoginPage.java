package com.orangehrm.automation.pages;

import com.orangehrm.automation.base.BasePage;
import com.orangehrm.automation.customwait.CustomWait;
import org.openqa.selenium.By;

/**
 * OrangeHRM's login screen. On success, {@link #loginAs} returns
 * {@link DashboardPage} (Fluent Interface — the caller chains straight into
 * the next screen); on a deliberately invalid attempt, the caller stays on
 * {@code LoginPage} and reads {@link #getErrorMessage()}.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By ERROR_MESSAGE = By.cssSelector(".oxd-alert-content-text");

    public DashboardPage loginAs(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
        CustomWait.waitForPageLoadComplete();
        CustomWait.waitForAjaxComplete();
        return new DashboardPage();
    }

    public LoginPage submitInvalidLogin(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
        waitForVisible(ERROR_MESSAGE);
        return this;
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    public boolean isAt() {
        return isDisplayed(USERNAME);
    }
}
