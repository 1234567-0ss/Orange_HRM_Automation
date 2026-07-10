package com.orangehrm.automation.utilities;

import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.exceptions.FrameworkException;
import org.openqa.selenium.WebDriver;

import java.util.Set;

/** Window/tab handle switching. */
public final class WindowUtils {

    private WindowUtils() {
    }

    public static String getCurrentWindowHandle() {
        return DriverManager.getDriver().getWindowHandle();
    }

    public static Set<String> getAllWindowHandles() {
        return DriverManager.getDriver().getWindowHandles();
    }

    /** Switches to the first window handle that is not {@code currentHandle} — typically a just-opened new tab/window. */
    public static void switchToNewWindow(String currentHandle) {
        WebDriver driver = DriverManager.getDriver();
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(currentHandle)) {
                driver.switchTo().window(handle);
                return;
            }
        }
        throw new FrameworkException("No new window handle found besides the current one: " + currentHandle);
    }

    public static void switchToWindowByTitle(String title) {
        WebDriver driver = DriverManager.getDriver();
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
            if (driver.getTitle().equals(title)) {
                return;
            }
        }
        throw new FrameworkException("No open window found with title: " + title);
    }

    public static void closeCurrentWindowAndSwitchTo(String targetHandle) {
        WebDriver driver = DriverManager.getDriver();
        driver.close();
        driver.switchTo().window(targetHandle);
    }
}
