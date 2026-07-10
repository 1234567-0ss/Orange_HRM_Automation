package com.orangehrm.automation.driverfactory;

import com.orangehrm.automation.enums.Browser;
import com.orangehrm.automation.exceptions.DriverInitializationException;
import org.openqa.selenium.WebDriver;

import java.util.EnumMap;
import java.util.Map;

/**
 * Factory that hides {@code new ChromeDriver()}/{@code new FirefoxDriver()}/etc.
 * from every caller behind a single {@link #createDriver(Browser)} entry point.
 *
 * <p>Combines the Factory pattern (this class decides *which* concrete type to
 * build) with the Strategy pattern (each {@link IBrowserStrategy} owns *how* to
 * build its browser's Options) — callers only ever depend on the
 * {@code Browser} enum and the {@code WebDriver} interface, never on a
 * browser-specific class.
 *
 * <p><b>Extension point for Selenium Grid (Phase 10):</b> remote execution will
 * add a {@code RemoteBrowserFactory}/grid-URL branch here rather than changing
 * any strategy — a strategy only knows how to build Options; whether those
 * Options end up in a local {@code ChromeDriver} or a {@code RemoteWebDriver}
 * pointed at a Grid hub is an orthogonal concern.
 */
public final class BrowserFactory {

    private static final Map<Browser, IBrowserStrategy> STRATEGIES = new EnumMap<>(Browser.class);

    static {
        STRATEGIES.put(Browser.CHROME, new ChromeDriverStrategy());
        STRATEGIES.put(Browser.FIREFOX, new FirefoxDriverStrategy());
        STRATEGIES.put(Browser.EDGE, new EdgeDriverStrategy());
    }

    private BrowserFactory() {
    }

    public static WebDriver createDriver(Browser browser) {
        IBrowserStrategy strategy = STRATEGIES.get(browser);
        if (strategy == null) {
            throw new DriverInitializationException("No IBrowserStrategy registered for browser: " + browser);
        }
        return strategy.createDriver();
    }
}
