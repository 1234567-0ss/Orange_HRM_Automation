package com.orangehrm.automation.pages;

import com.orangehrm.automation.base.BasePage;
import com.orangehrm.automation.customwait.CustomWait;
import org.openqa.selenium.By;

/** Post-login landing screen. Only owns the sidebar navigation and its own header check. */
public class DashboardPage extends BasePage {

    private static final By HEADER_BREADCRUMB = By.cssSelector(".oxd-topbar-header-breadcrumb h6");
    private static final By USER_DROPDOWN_TAB = By.cssSelector(".oxd-userdropdown-tab");
    private static final By LOGOUT_LINK = By.cssSelector(".oxd-dropdown-menu a[href*='logout']");

    private static By sidebarMenuItem(String moduleName) {
        return By.xpath("//a[.//span[text()='" + moduleName + "']]");
    }

    public boolean isAt() {
        return isDisplayed(HEADER_BREADCRUMB) && "Dashboard".equals(getText(HEADER_BREADCRUMB));
    }

    public PimEmployeeListPage goToPim() {
        click(sidebarMenuItem("PIM"));
        CustomWait.waitForPageLoadComplete();
        return new PimEmployeeListPage();
    }

    public LoginPage logout() {
        click(USER_DROPDOWN_TAB);
        waitForVisible(LOGOUT_LINK);
        click(LOGOUT_LINK);
        return new LoginPage();
    }
}
