package com.orangehrm.automation.driver;

import com.orangehrm.automation.exceptions.DriverInitializationException;
import org.openqa.selenium.WebDriver;

/**
 * Thread-safe holder for the {@code WebDriver} belonging to the currently
 * executing thread.
 *
 * <p><b>Why ThreadLocal:</b> TestNG runs test methods/classes in a shared pool
 * of worker threads when {@code parallel="methods"/"classes"/"tests"} is
 * configured. A single static {@code WebDriver driver} field would be silently
 * overwritten by whichever thread runs next, causing one thread's test to
 * click around in another thread's browser session. Wrapping the field in
 * {@code ThreadLocal<WebDriver>} gives every thread its own isolated slot —
 * {@code get()} on thread A can never return the driver thread B set — which
 * is what makes {@code parallel="classes"} across browsers actually safe.
 *
 * <p>This class deliberately does not know how to *construct* a driver — see
 * {@code driverfactory.BrowserFactory} for that — it only manages the
 * thread-to-instance mapping and its lifecycle (set/get/remove).
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverManager() {
    }

    /**
     * @return the current thread's {@code WebDriver}
     * @throws DriverInitializationException if no driver has been set for this thread
     *         (i.e. {@link #setDriver(WebDriver)} was never called, or {@link #unload()}
     *         already ran) — surfacing this immediately is preferable to a confusing
     *         {@code NullPointerException} deep inside a page object.
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new DriverInitializationException(
                    "No WebDriver has been initialized for thread [" + Thread.currentThread().getName()
                            + "]. Ensure BaseTest.initializeDriver() ran before this call.");
        }
        return driver;
    }

    public static void setDriver(WebDriver driver) {
        DRIVER_THREAD_LOCAL.set(driver);
    }

    public static boolean isDriverInitialized() {
        return DRIVER_THREAD_LOCAL.get() != null;
    }

    /**
     * Clears this thread's slot. Must be called after {@code driver.quit()} in
     * teardown — otherwise, on frameworks that reuse pooled threads across test
     * classes (as TestNG's parallel executor does), a later test on the same
     * thread would retrieve a reference to an already-quit driver instance.
     */
    public static void unload() {
        DRIVER_THREAD_LOCAL.remove();
    }
}
