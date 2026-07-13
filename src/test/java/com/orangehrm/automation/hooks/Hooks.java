package com.orangehrm.automation.hooks;

import com.orangehrm.automation.base.BaseTest;
import com.orangehrm.automation.logger.Log;
import com.orangehrm.automation.screenshots.ScreenshotManager;
import com.orangehrm.automation.utilities.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

/**
 * Cucumber's {@code @Before}/{@code @After} entry points, delegating to
 * {@link BaseTest} — the exact same setup/teardown logic the TestNG-only path
 * (Phase 6) uses, so there is one driver lifecycle implementation shared by
 * both execution styles.
 */
public class Hooks extends BaseTest {

    @Before
    public void setUp(Scenario scenario) {
        Log.info("=== Scenario starting: {} ===", scenario.getName());
        initializeDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        if (scenario.isFailed()) {
            Log.error("Scenario failed: {}", scenario.getName());
            scenario.attach(ScreenshotUtils.captureAsBytes(), "image/png", scenario.getName());
            ScreenshotManager.captureAndSave(scenario.getName());
        } else {
            Log.info("Scenario passed: {}", scenario.getName());
        }
        tearDownDriver();
    }
}
