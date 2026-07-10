package com.orangehrm.automation.utilities;

import com.orangehrm.automation.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** iframe switching, each variant waiting for the frame to actually be available first. */
public final class FrameUtils {

    private FrameUtils() {
    }

    public static void switchToFrameByIndex(int index) {
        newWait().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
    }

    public static void switchToFrameByNameOrId(String nameOrId) {
        newWait().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(nameOrId));
    }

    public static void switchToFrameByLocator(By locator) {
        newWait().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
    }

    public static void switchToFrameByElement(WebElement element) {
        newWait().until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(element));
    }

    public static void switchToDefaultContent() {
        DriverManager.getDriver().switchTo().defaultContent();
    }

    public static void switchToParentFrame() {
        DriverManager.getDriver().switchTo().parentFrame();
    }

    private static WebDriverWait newWait() {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(15));
    }
}
