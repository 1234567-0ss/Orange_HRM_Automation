package com.orangehrm.automation.customwait;

import com.orangehrm.automation.configuration.ConfigManager;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import java.time.Duration;

/**
 * Builds a {@link FluentWait} pre-configured with the framework's timeout/polling
 * defaults ({@code fluent.wait.timeout} / {@code fluent.wait.polling} in
 * {@code config.properties}) and a standard set of ignored exceptions, so every
 * caller in {@link CustomWait} gets identical polling behavior instead of each
 * hand-rolling its own {@code new FluentWait<>(...)}.
 */
public final class FluentWaitFactory {

    private FluentWaitFactory() {
    }

    public static Wait<WebDriver> newFluentWait(WebDriver driver) {
        ConfigManager config = ConfigManager.getInstance();
        return newFluentWait(driver, config.getFluentWaitTimeoutSeconds(), config.getFluentWaitPollingSeconds());
    }

    public static Wait<WebDriver> newFluentWait(WebDriver driver, int timeoutSeconds, int pollingSeconds) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSeconds))
                .pollingEvery(Duration.ofSeconds(pollingSeconds))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
    }
}
