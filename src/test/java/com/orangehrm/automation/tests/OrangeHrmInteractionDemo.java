package com.orangehrm.automation.tests;

import com.orangehrm.automation.base.BaseTest;
import com.orangehrm.automation.customwait.CustomWait;
import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.logger.Log;
import com.orangehrm.automation.screenshots.ScreenshotManager;
import com.orangehrm.automation.utilities.ActionUtils;
import com.orangehrm.automation.utilities.AlertUtils;
import com.orangehrm.automation.utilities.CustomDropdownUtils;
import com.orangehrm.automation.utilities.ElementUtils;
import com.orangehrm.automation.utilities.JavaScriptUtils;
import com.orangehrm.automation.utilities.WindowUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Temporary Phase-3 verification harness — drives the real OrangeHRM demo
 * site end to end, exercising every utility/customwait/screenshot class built
 * in this phase against real, DOM-verified locators (discovered via a
 * throwaway explorer harness, not guessed). Deleted once the utilities layer
 * is confirmed working, per the same convention as Phase 2's {@code SmokeCheck}.
 *
 * <p><b>Two utilities deliberately are NOT exercised organically</b> because the
 * real app doesn't use the native browser widgets they wrap:
 * <ul>
 *   <li>{@code DropdownUtils} (Selenium's {@code Select}, for native
 *       {@code <select>}) — OrangeHRM renders every dropdown as a custom
 *       {@code div.oxd-select-text} widget; {@code CustomDropdownUtils} is the
 *       one real page objects will use instead.</li>
 *   <li>{@code AlertUtils} (native {@code window.alert}/{@code confirm}) —
 *       OrangeHRM uses a custom modal ("Are you Sure?") for confirmations, not
 *       a real JS alert. It's demonstrated below via a JS-triggered alert
 *       purely to prove the utility works against a real one when it occurs.</li>
 * </ul>
 * {@code FrameUtils} is skipped entirely: none of the pages visited (login,
 * dashboard, PIM) render an iframe, so there is nothing real to switch into.
 */
public final class OrangeHrmInteractionDemo extends BaseTest {

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");

    private static final By USER_DROPDOWN_TAB = By.cssSelector(".oxd-userdropdown-tab");
    private static final By LOGOUT_LINK = By.cssSelector(".oxd-dropdown-menu a[href*='logout']");

    private static final By PIM_MENU_LINK = By.xpath("//a[.//span[text()='PIM']]");
    private static final By EMPLOYEE_GRID_ROWS = By.cssSelector(".oxd-table-body .oxd-table-row");
    private static final By INCLUDE_DROPDOWN = By.xpath(
            "//label[text()='Include']/ancestor::div[contains(@class,'oxd-input-group__label-wrapper')]"
                    + "/parent::div//div[contains(@class,'oxd-select-text')]");
    private static final By DIALOG_CONTAINER = By.cssSelector("div[class*='dialog-container']");
    private static final By DIALOG_BUTTONS = By.cssSelector("div[class*='dialog-container'] button");
    private static final By FOOTER_ORANGEHRM_LINK =
            By.xpath("//a[@target='_blank' and contains(text(),'OrangeHRM, Inc')]");

    public static void main(String[] args) throws InterruptedException {
        OrangeHrmInteractionDemo demo = new OrangeHrmInteractionDemo();
        demo.initializeDriver();
        try {
            demo.login();
            demo.exploreEmployeeListFilters();
            demo.openAndCancelDeleteConfirmation();
            demo.demonstrateNewTabHandling();
            demo.demonstrateNativeAlert();
            demo.logout();
            Log.info("=== PHASE3_DEMO_RESULT=PASS — every reachable utility exercised against the live app ===");
        } finally {
            demo.tearDownDriver();
        }
    }

    private void login() {
        Log.info("Step 1: Login — ElementUtils.type/click, JavaScriptUtils.highlightElement, CustomWait page/AJAX waits");
        ElementUtils.type(USERNAME, "Admin");
        ElementUtils.type(PASSWORD, "admin123");

        WebElement loginButton = CustomWait.waitForClickable(LOGIN_BUTTON);
        JavaScriptUtils.highlightElement(loginButton);
        ElementUtils.click(LOGIN_BUTTON);

        CustomWait.waitForPageLoadComplete();
        CustomWait.waitForAjaxComplete();
        Log.info("Logged in. Page title via JS: {}", JavaScriptUtils.getPageTitleUsingJs());

        ScreenshotManager.captureAndSave("01_dashboard_after_login");
    }

    private void exploreEmployeeListFilters() {
        Log.info("Step 2: Navigate via sidebar (ElementUtils.click), CustomDropdownUtils on the real oxd-select widget");
        ElementUtils.click(PIM_MENU_LINK);
        CustomWait.waitForPageLoadComplete();
        CustomWait.waitForVisible(EMPLOYEE_GRID_ROWS);

        Log.info("Include filter before selection: {}", CustomDropdownUtils.getSelectedText(INCLUDE_DROPDOWN));
        CustomDropdownUtils.selectByVisibleText(INCLUDE_DROPDOWN, "Current and Past Employees");
        CustomWait.waitForAjaxComplete();
        Log.info("Include filter after selection: {}", CustomDropdownUtils.getSelectedText(INCLUDE_DROPDOWN));

        WebElement firstRow = CustomWait.waitForVisible(EMPLOYEE_GRID_ROWS);
        JavaScriptUtils.scrollIntoView(firstRow);
        ActionUtils.mouseHover(EMPLOYEE_GRID_ROWS);
        Log.info("Hovered over first grid row (ActionUtils.mouseHover)");
    }

    private void openAndCancelDeleteConfirmation() throws InterruptedException {
        Log.info("Step 3: Open the real delete-confirmation modal (custom dialog, not a native alert) and cancel it");
        List<WebElement> rows = DriverManager.getDriver().findElements(EMPLOYEE_GRID_ROWS);
        WebElement trashButton = rows.get(0).findElement(By.cssSelector("button:has(i.bi-trash)"));
        trashButton.click();

        CustomWait.waitForVisible(DIALOG_CONTAINER);
        ScreenshotManager.captureAndSave("02_delete_confirmation_modal");

        List<WebElement> dialogButtons = DriverManager.getDriver().findElements(DIALOG_BUTTONS);
        for (WebElement button : dialogButtons) {
            if (button.getText().toLowerCase().contains("cancel")) {
                button.click();
                break;
            }
        }
        Thread.sleep(400); // modal close transition
        Log.info("Cancelled delete — no data was modified on the shared public demo instance");
    }

    private void demonstrateNewTabHandling() {
        Log.info("Step 4: WindowUtils — open a real new tab via the footer link, switch, verify, close, switch back");
        String originalHandle = WindowUtils.getCurrentWindowHandle();

        JavaScriptUtils.scrollToBottom();
        ElementUtils.click(FOOTER_ORANGEHRM_LINK);

        WindowUtils.switchToNewWindow(originalHandle);
        Log.info("New tab title=[{}] url=[{}]", DriverManager.getDriver().getTitle(), DriverManager.getDriver().getCurrentUrl());

        WindowUtils.closeCurrentWindowAndSwitchTo(originalHandle);
        JavaScriptUtils.scrollToTop();
        Log.info("Closed new tab, back on original window: {}", DriverManager.getDriver().getCurrentUrl());
    }

    private void demonstrateNativeAlert() {
        Log.info("Step 5: AlertUtils — OrangeHRM never raises a native alert itself, "
                + "so one is triggered via JS purely to prove the utility works against a real one");
        JavaScriptUtils.executeScript("window.alert('Framework AlertUtils verification');");
        String alertText = AlertUtils.getAlertText();
        Log.info("Native alert text captured: [{}]", alertText);
        AlertUtils.acceptAlert();
    }

    private void logout() {
        Log.info("Step 6: Logout via the real user-dropdown menu (ElementUtils.click x2)");
        ElementUtils.click(USER_DROPDOWN_TAB);
        CustomWait.waitForVisible(LOGOUT_LINK);
        ElementUtils.click(LOGOUT_LINK);

        CustomWait.waitForVisible(USERNAME);
        Log.info("Back at login page — logout confirmed: {}", DriverManager.getDriver().getCurrentUrl());
        ScreenshotManager.captureAndSave("03_after_logout");
        ScreenshotManager.cleanupOldScreenshots();
    }
}
