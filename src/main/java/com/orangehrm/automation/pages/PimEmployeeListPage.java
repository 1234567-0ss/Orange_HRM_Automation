package com.orangehrm.automation.pages;

import com.orangehrm.automation.base.BasePage;
import com.orangehrm.automation.customwait.CustomWait;
import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.utilities.CustomDropdownUtils;
import org.openqa.selenium.By;

/**
 * PIM &gt; Employee List. OrangeHRM renders the "Include" filter as a custom
 * {@code div.oxd-select-text} widget, never a native {@code <select>} — see
 * {@link com.orangehrm.automation.utilities.CustomDropdownUtils}.
 */
public class PimEmployeeListPage extends BasePage {

    private static final By GRID_ROWS = By.cssSelector(".oxd-table-body .oxd-table-row");
    private static final By INCLUDE_DROPDOWN = By.xpath(
            "//label[text()='Include']/ancestor::div[contains(@class,'oxd-input-group__label-wrapper')]"
                    + "/parent::div//div[contains(@class,'oxd-select-text')]");
    private static final By FIRST_ROW_TRASH_BUTTON =
            By.cssSelector(".oxd-table-body .oxd-table-row:first-of-type button:has(i.bi-trash)");
    private static final By DELETE_DIALOG = By.cssSelector("div[class*='dialog-container']");
    private static final By DELETE_DIALOG_CANCEL_BUTTON =
            By.xpath("//div[contains(@class,'dialog-container')]//button[contains(.,'Cancel')]");

    public boolean isAt() {
        return isDisplayed(GRID_ROWS);
    }

    public PimEmployeeListPage filterByInclude(String optionText) {
        CustomDropdownUtils.selectByVisibleText(INCLUDE_DROPDOWN, optionText);
        CustomWait.waitForAjaxComplete();
        return this;
    }

    public String getIncludeFilterValue() {
        return CustomDropdownUtils.getSelectedText(INCLUDE_DROPDOWN);
    }

    public int getEmployeeRowCount() {
        waitForVisible(GRID_ROWS);
        return DriverManager.getDriver().findElements(GRID_ROWS).size();
    }

    /**
     * Opens the real "Are you Sure?" delete-confirmation dialog for the first
     * row — never completes the delete, since this app is a shared public
     * demo instance (see {@code OrangeHrmInteractionDemo} for the same rule).
     */
    public PimEmployeeListPage openDeleteConfirmationForFirstRow() {
        click(FIRST_ROW_TRASH_BUTTON);
        waitForVisible(DELETE_DIALOG);
        return this;
    }

    public boolean isDeleteConfirmationVisible() {
        return isDisplayed(DELETE_DIALOG);
    }

    public PimEmployeeListPage cancelDeleteConfirmation() {
        click(DELETE_DIALOG_CANCEL_BUTTON);
        return this;
    }
}
