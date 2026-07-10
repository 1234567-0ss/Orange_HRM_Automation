package com.orangehrm.automation.reports;

import com.orangehrm.automation.utilities.ScreenshotUtils;
import io.qameta.allure.Allure;

import java.io.ByteArrayInputStream;

/**
 * Thin wrapper over {@link Allure}'s static attachment API. Allure's own
 * {@code allure-testng} listener (wired in {@code testng.xml}, Phase 6) already
 * captures test pass/fail/duration/steps automatically from TestNG results —
 * this class only covers the one thing that needs an explicit call: attaching
 * a screenshot at a specific moment (typically on failure).
 */
public final class AllureUtils {

    private AllureUtils() {
    }

    public static void attachScreenshot(String name) {
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(ScreenshotUtils.captureAsBytes()), ".png");
    }

    public static void attachText(String name, String content) {
        Allure.addAttachment(name, "text/plain", content);
    }
}
