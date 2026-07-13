package com.orangehrm.automation.configuration;

import com.orangehrm.automation.enums.Browser;

/**
 * Per-thread browser override for TestNG's {@code parallel="tests"} cross-browser
 * execution — 3 {@code <test>} blocks (Chrome/Firefox/Edge) run concurrently in
 * the same JVM, each on its own thread.
 *
 * <p><b>Why not just {@code System.setProperty("browser", ...)}:</b> system
 * properties are JVM-global, not thread-local — three parallel threads calling
 * {@code System.setProperty("browser", "firefox")} etc. at the same time would
 * race and stomp on each other's value, so a request meant for the Firefox
 * thread could easily launch Chrome instead. Each cross-browser test runner
 * (Phase 6) calls {@link #set(String)} once, from a {@code @Parameters}-driven
 * {@code @BeforeClass} that TestNG guarantees runs on that {@code <test>}'s own
 * thread before any scenario/hook on it — {@link BaseTest#initializeDriver()}
 * (Phase 2) then resolves through here first, falling back to
 * {@link ConfigManager#getBrowser()} for anything invoked outside that flow
 * (e.g. {@code OrangeHrmInteractionDemo}'s direct {@code main()}).
 */
public final class BrowserContext {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private BrowserContext() {
    }

    public static void set(String browser) {
        CURRENT.set(browser);
    }

    public static Browser resolve() {
        String override = CURRENT.get();
        return override != null ? Browser.fromString(override) : ConfigManager.getInstance().getBrowser();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
