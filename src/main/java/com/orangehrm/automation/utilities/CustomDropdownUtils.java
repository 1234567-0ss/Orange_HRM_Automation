package com.orangehrm.automation.utilities;

import com.orangehrm.automation.customwait.CustomWait;
import com.orangehrm.automation.exceptions.FrameworkException;
import com.orangehrm.automation.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Handles OrangeHRM's div-based "oxd-select" widget — the app renders every
 * dropdown (filters, Nationality, Marital Status, Job Title, ...) as a custom
 * {@code <div class="oxd-select-text">} plus a floating {@code role="option"}
 * list, never a native {@code <select>}. {@link DropdownUtils} (built on
 * Selenium's {@link org.openqa.selenium.support.ui.Select}) throws
 * {@code UnexpectedTagNameException} against these — this class is the one
 * page objects actually use for OrangeHRM's own screens.
 */
public final class CustomDropdownUtils {

    private static final By OPEN_OPTION_LIST = By.cssSelector("div[role='listbox'] div[role='option'], div[role='option']");

    private CustomDropdownUtils() {
    }

    /** Opens the dropdown at {@code widgetLocator} and clicks the option whose visible text equals {@code optionText}. */
    public static void selectByVisibleText(By widgetLocator, String optionText) {
        ElementUtils.click(widgetLocator);
        List<WebElement> options = CustomWait.waitForVisible(OPEN_OPTION_LIST) != null
                ? DriverManager.getDriver().findElements(OPEN_OPTION_LIST)
                : List.of();
        for (WebElement option : options) {
            if (option.getText().trim().equalsIgnoreCase(optionText.trim())) {
                option.click();
                return;
            }
        }
        throw new FrameworkException("No option with text '" + optionText + "' found in dropdown: " + widgetLocator);
    }

    /** @return the currently displayed value of the widget (its collapsed "-- Select --"/selected text). */
    public static String getSelectedText(By widgetLocator) {
        return CustomWait.waitForVisible(widgetLocator).getText();
    }
}
