package com.orangehrm.automation.utilities;

import com.orangehrm.automation.driver.DriverManager;
import org.openqa.selenium.Alert;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** JS {@code alert}/{@code confirm}/{@code prompt} handling. */
public final class AlertUtils {

    private AlertUtils() {
    }

    public static void acceptAlert() {
        waitForAlert().accept();
    }

    public static void dismissAlert() {
        waitForAlert().dismiss();
    }

    public static String getAlertText() {
        return waitForAlert().getText();
    }

    public static void sendKeysToAlert(String text) {
        Alert alert = waitForAlert();
        alert.sendKeys(text);
        alert.accept();
    }

    public static boolean isAlertPresent() {
        try {
            waitForAlert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static Alert waitForAlert() {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.alertIsPresent());
    }
}
