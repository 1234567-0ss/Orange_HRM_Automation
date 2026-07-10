package com.orangehrm.automation.utilities;

import com.orangehrm.automation.driver.DriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

/**
 * JavaScript-executor-backed interactions used as a fallback when a native
 * Selenium action is intercepted by an overlay/sticky header (common on
 * OrangeHRM's admin grids) or when reading a value doesn't warrant a full
 * Selenium round-trip.
 */
public final class JavaScriptUtils {

    private JavaScriptUtils() {
    }

    public static Object executeScript(String script, Object... args) {
        return js().executeScript(script, args);
    }

    public static void clickUsingJs(WebElement element) {
        executeScript("arguments[0].click();", element);
    }

    public static void setValueUsingJs(WebElement element, String value) {
        executeScript("arguments[0].value = arguments[1];", element, value);
    }

    public static void scrollIntoView(WebElement element) {
        executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    public static void scrollToTop() {
        executeScript("window.scrollTo(0, 0);");
    }

    public static void scrollToBottom() {
        executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public static void highlightElement(WebElement element) {
        executeScript("arguments[0].style.border='3px solid red';", element);
    }

    public static String getPageTitleUsingJs() {
        return String.valueOf(executeScript("return document.title;"));
    }

    private static JavascriptExecutor js() {
        return (JavascriptExecutor) DriverManager.getDriver();
    }
}
