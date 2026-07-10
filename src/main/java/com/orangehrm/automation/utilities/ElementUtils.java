package com.orangehrm.automation.utilities;

import com.orangehrm.automation.customwait.CustomWait;
import com.orangehrm.automation.logger.Log;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebElement;

/**
 * The single entry point page objects use for everyday element interaction
 * (click/type/read/query) — every method waits via {@link CustomWait} first,
 * so a page object never has to remember "wait, then act" as two separate
 * steps or risk a raw {@code findElement} racing the page.
 *
 * <p>{@link #click(By)} falls back to a JavaScript click on
 * {@link ElementClickInterceptedException} (a sticky header/overlay covering
 * the element momentarily) rather than failing the test outright — this is
 * the one exception the framework tolerates silently, everything else should
 * fail loudly.
 */
public final class ElementUtils {

    private ElementUtils() {
    }

    public static void click(By locator) {
        WebElement element = CustomWait.waitForClickable(locator);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            Log.warn("Native click intercepted for [{}], falling back to JS click", locator);
            JavaScriptUtils.clickUsingJs(element);
        }
    }

    public static void type(By locator, String text) {
        WebElement element = CustomWait.waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    public static String getText(By locator) {
        return CustomWait.waitForVisible(locator).getText();
    }

    public static String getAttribute(By locator, String attribute) {
        return CustomWait.waitForVisible(locator).getAttribute(attribute);
    }

    public static boolean isDisplayed(By locator) {
        try {
            return CustomWait.waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isEnabled(By locator) {
        return CustomWait.waitForVisible(locator).isEnabled();
    }

    public static boolean isSelected(By locator) {
        return CustomWait.waitForVisible(locator).isSelected();
    }
}
