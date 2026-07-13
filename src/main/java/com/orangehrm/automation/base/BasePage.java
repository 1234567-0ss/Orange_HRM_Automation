package com.orangehrm.automation.base;

import com.orangehrm.automation.customwait.CustomWait;
import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.utilities.ElementUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Common Selenium element operations every page object inherits — a thin
 * delegation layer over {@link ElementUtils}/{@link CustomWait} so page
 * classes read as business flows ({@code click(LOGIN_BUTTON)}) rather than
 * repeating the {@code ElementUtils.} prefix on every line.
 *
 * <p>Contains no locators of its own and no OrangeHRM-specific knowledge —
 * see {@code pages.*} for that.
 */
public abstract class BasePage {

    protected void click(By locator) {
        ElementUtils.click(locator);
    }

    protected void type(By locator, String text) {
        ElementUtils.type(locator, text);
    }

    protected String getText(By locator) {
        return ElementUtils.getText(locator);
    }

    protected boolean isDisplayed(By locator) {
        return ElementUtils.isDisplayed(locator);
    }

    protected void waitForVisible(By locator) {
        CustomWait.waitForVisible(locator);
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }
}
