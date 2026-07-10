package com.orangehrm.automation.utilities;

import com.orangehrm.automation.customwait.CustomWait;
import com.orangehrm.automation.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/** Mouse (hover/drag-drop/double-click/right-click) and keyboard operations via {@link Actions}. */
public final class ActionUtils {

    private ActionUtils() {
    }

    public static void mouseHover(By locator) {
        actions().moveToElement(CustomWait.waitForVisible(locator)).perform();
    }

    public static void doubleClick(By locator) {
        actions().doubleClick(CustomWait.waitForClickable(locator)).perform();
    }

    public static void rightClick(By locator) {
        actions().contextClick(CustomWait.waitForClickable(locator)).perform();
    }

    public static void dragAndDrop(By sourceLocator, By targetLocator) {
        WebElement source = CustomWait.waitForVisible(sourceLocator);
        WebElement target = CustomWait.waitForVisible(targetLocator);
        actions().dragAndDrop(source, target).perform();
    }

    public static void sendKeys(By locator, Keys... keys) {
        Actions actions = actions().moveToElement(CustomWait.waitForVisible(locator));
        for (Keys key : keys) {
            actions.sendKeys(key);
        }
        actions.perform();
    }

    private static Actions actions() {
        return new Actions(DriverManager.getDriver());
    }
}
