package com.orangehrm.automation.base;

import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.driverfactory.BrowserFactory;
import com.orangehrm.automation.enums.Browser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/**
 * Framework-agnostic setup/teardown logic shared by every execution path.
 *
 * <p>This class deliberately has no {@code @BeforeMethod}/{@code @Before}
 * annotation on its methods and no dependency on TestNG or Cucumber types.
 * A TestNG test class (Phase 6) calls {@link #initializeDriver()} from its own
 * {@code @BeforeMethod}, and a Cucumber hook class (Phase 5) calls the same
 * method from its own {@code @Before} — one implementation, two annotated
 * entry points, zero duplicated setup logic.
 */
public class BaseTest {

    private static final Logger logger = LogManager.getLogger(BaseTest.class);

    /**
     * Resolves the browser from {@link ConfigManager}, creates a driver via
     * {@link BrowserFactory}, stores it in {@link DriverManager} for the
     * current thread, applies timeouts/window state, and navigates to the
     * configured application URL.
     */
    public void initializeDriver() {
        ConfigManager config = ConfigManager.getInstance();
        Browser browser = config.getBrowser();

        logger.info("Initializing WebDriver: browser=[{}] environment=[{}] headless=[{}] thread=[{}]",
                browser, config.getEnvironment(), config.isHeadless(), Thread.currentThread().getName());

        WebDriver driver = BrowserFactory.createDriver(browser);
        DriverManager.setDriver(driver);

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWaitSeconds()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeoutSeconds()));

        if (config.shouldMaximizeWindow()) {
            driver.manage().window().maximize();
        }

        String appUrl = config.getAppUrl();
        logger.info("Navigating to application URL: {}", appUrl);
        driver.get(appUrl);
    }

    /** @return the current thread's WebDriver, via {@link DriverManager}. */
    public WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    /**
     * Quits the current thread's driver and clears its ThreadLocal slot.
     * Safe to call even if no driver was initialized on this thread.
     */
    public void tearDownDriver() {
        if (DriverManager.isDriverInitialized()) {
            logger.info("Quitting WebDriver on thread [{}]", Thread.currentThread().getName());
            DriverManager.getDriver().quit();
        }
        DriverManager.unload();
    }
}
