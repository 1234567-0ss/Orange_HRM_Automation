package com.orangehrm.automation.listeners;

import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.constants.FrameworkConstants;
import com.orangehrm.automation.logger.Log;
import com.orangehrm.automation.reports.ExtentManager;
import com.orangehrm.automation.reports.GrcHtmlReportManager;
import com.orangehrm.automation.screenshots.ScreenshotManager;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/**
 * Suite-level start/finish hooks: logs an environment banner when a suite
 * begins, and — exactly once, when it ends — flushes the Extent report,
 * writes the GRC-style HTML report, and prunes expired screenshots. With
 * {@code parallel="tests"} (Phase 6, three browsers), TestNG fires
 * {@link #onFinish} once for the whole {@code <suite>}, after all three
 * {@code <test>} blocks complete — not once per browser — so this is the
 * correct place to aggregate all three browsers' results into one report.
 */
public class SuiteListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        ConfigManager config = ConfigManager.getInstance();
        GrcHtmlReportManager.reset();
        Log.info("=== Suite [{}] starting — environment=[{}] headless=[{}] ===",
                suite.getName(), config.getEnvironment(), config.isHeadless());
    }

    @Override
    public void onFinish(ISuite suite) {
        Log.info("=== Suite [{}] finished ===", suite.getName());
        ExtentManager.flush();
        GrcHtmlReportManager.generate(FrameworkConstants.REPORTS_DIR);
        ScreenshotManager.cleanupOldScreenshots();
    }
}
