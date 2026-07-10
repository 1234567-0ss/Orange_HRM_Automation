package com.orangehrm.automation.utilities;

import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.exceptions.FrameworkException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/**
 * Raw pixel-capture only — {@code TakesScreenshot#getScreenshotAs} in its byte
 * and base64 forms. Deciding what happens to the capture afterwards (file
 * name, output directory, retention) is {@code screenshots.ScreenshotManager}'s
 * job, not this class's; keeping the split means storage policy can change
 * without touching the capture call, and vice versa.
 */
public final class ScreenshotUtils {

    private ScreenshotUtils() {
    }

    public static byte[] captureAsBytes() {
        return takesScreenshot().getScreenshotAs(OutputType.BYTES);
    }

    public static String captureAsBase64() {
        return takesScreenshot().getScreenshotAs(OutputType.BASE64);
    }

    private static TakesScreenshot takesScreenshot() {
        if (!(DriverManager.getDriver() instanceof TakesScreenshot takesScreenshot)) {
            throw new FrameworkException("Current WebDriver does not support TakesScreenshot.");
        }
        return takesScreenshot;
    }
}
