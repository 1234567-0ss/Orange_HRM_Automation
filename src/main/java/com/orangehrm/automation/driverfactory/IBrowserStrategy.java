package com.orangehrm.automation.driverfactory;

import org.openqa.selenium.WebDriver;

/**
 * Strategy interface: one implementation per browser, each responsible for
 * building that browser's Options (headless, incognito, download directory,
 * SSL, window size) and returning a ready-to-use {@code WebDriver}.
 *
 * <p>Adding a new browser means adding one new class that implements this
 * interface and registering it in {@code BrowserFactory} — no existing
 * strategy class is touched (Open/Closed Principle).
 */
public interface IBrowserStrategy {

    WebDriver createDriver();
}
