package com.orangehrm.automation.listeners;

import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.logger.Log;
import com.orangehrm.automation.reports.ExtentManager;
import com.orangehrm.automation.screenshots.ScreenshotManager;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/**
 * Suite-level start/finish hooks: logs an environment banner when a suite
 * begins, and flushes the Extent report + prunes expired screenshots exactly
 * once when it ends — the report file is only fully written on
 * {@link com.aventstack.extentreports.ExtentReports#flush()}, so this must run
 * after every test in the suite has reported, not per-test.
 */
public class SuiteListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        ConfigManager config = ConfigManager.getInstance();
        Log.info("=== Suite [{}] starting — environment=[{}] browser=[{}] headless=[{}] ===",
                suite.getName(), config.getEnvironment(), config.getBrowser(), config.isHeadless());
    }

    @Override
    public void onFinish(ISuite suite) {
        Log.info("=== Suite [{}] finished ===", suite.getName());
        ExtentManager.flush();
        ScreenshotManager.cleanupOldScreenshots();
    }
}
