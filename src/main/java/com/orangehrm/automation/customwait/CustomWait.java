package com.orangehrm.automation.customwait;

import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.logger.Log;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;

import java.time.Duration;
import java.util.Objects;

/**
 * Wait conditions not covered by {@link ExpectedConditions} out of the box:
 * AJAX/page-load completion (via {@code document.readyState} / jQuery's active
 * counter) and "element stable" (its position stops changing between polls —
 * useful for elements mid-animation/transition where a plain visibility wait
 * would click too early). Basic explicit waits (visible/clickable/text-present)
 * are also exposed here so page objects have one wait entry point rather than
 * mixing raw {@code WebDriverWait} calls with these custom ones.
 *
 * <p>Every method reads the current thread's driver from {@link DriverManager}
 * so callers never pass a {@code WebDriver} around by hand.
 */
public final class CustomWait {

    private CustomWait() {
    }

    public static WebElement waitForVisible(By locator) {
        return newWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(By locator) {
        return newWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean waitForInvisible(By locator) {
        return newWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static boolean waitForTextPresent(By locator, String text) {
        return newWait().until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    /**
     * Blocks until the browser has finished loading the current document
     * ({@code document.readyState === "complete"}).
     */
    public static boolean waitForPageLoadComplete() {
        return newWait().until(driver -> "complete".equals(js().executeScript("return document.readyState")));
    }

    /**
     * Blocks until any active jQuery AJAX requests finish. Safe to call on pages
     * without jQuery: the script returns {@code true} (nothing to wait on) if
     * {@code window.jQuery} is undefined.
     */
    public static boolean waitForAjaxComplete() {
        return newWait().until(driver -> {
            Object result = js().executeScript(
                    "return (typeof jQuery === 'undefined') ? true : jQuery.active === 0;");
            return Boolean.TRUE.equals(result);
        });
    }

    /**
     * Blocks until {@code locator}'s bounding rectangle stops changing between
     * two consecutive polls, i.e. any CSS transition/animation on it has
     * settled. Prevents flaky clicks on elements that are visible but still
     * sliding/fading into place.
     */
    public static WebElement waitForElementStable(By locator) {
        return newWait().until(driver -> {
            WebElement element = driver.findElement(locator);
            String before = elementRect(element);
            try {
                Thread.sleep(Duration.ofMillis(300));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Log.warn("Interrupted while waiting for element to stabilize: {}", locator);
                return element;
            }
            String after = elementRect(driver.findElement(locator));
            return Objects.equals(before, after) ? element : null;
        });
    }

    private static String elementRect(WebElement element) {
        var rect = element.getRect();
        return rect.getX() + "," + rect.getY() + "," + rect.getWidth() + "," + rect.getHeight();
    }

    private static Wait<WebDriver> newWait() {
        return FluentWaitFactory.newFluentWait(DriverManager.getDriver());
    }

    private static JavascriptExecutor js() {
        return (JavascriptExecutor) DriverManager.getDriver();
    }
}
