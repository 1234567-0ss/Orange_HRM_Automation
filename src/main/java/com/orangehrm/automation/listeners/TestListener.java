package com.orangehrm.automation.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.logger.Log;
import com.orangehrm.automation.reports.AllureUtils;
import com.orangehrm.automation.reports.ExtentManager;
import com.orangehrm.automation.screenshots.ScreenshotManager;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Per-test lifecycle observer: logs and updates the Extent report on every
 * start/pass/fail/skip, and captures + attaches a screenshot (to both Extent
 * and Allure) at the moment of failure — before teardown quits the driver,
 * since a screenshot taken after {@code driver.quit()} is worthless.
 *
 * <p>Deliberately contains no assertions or business logic; it only observes
 * results TestNG already produced and routes them to the reporting layer.
 */
public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = ExtentManager.startTest(result.getMethod().getMethodName(), result.getMethod().getDescription());
        Log.info("Test started: {}", result.getName());
        test.log(Status.INFO, "Test started: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        Log.info("Test passed: {}", result.getName());
        ExtentManager.getTest().log(Status.PASS, "Test passed: " + result.getName());
        ExtentManager.unload();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Log.error("Test failed: {}", result.getName());
        ExtentTest test = ExtentManager.getTest();
        test.log(Status.FAIL, result.getThrowable());
        captureFailureScreenshot(result.getName(), test);
        ExtentManager.unload();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Log.warn("Test skipped: {}", result.getName());
        ExtentManager.getTest().log(Status.SKIP, result.getThrowable() != null
                ? result.getThrowable().getMessage() : "Test skipped: " + result.getName());
        ExtentManager.unload();
    }

    @Override
    public void onStart(ITestContext context) {
        Log.info("Test suite/class starting: {}", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        Log.info("Test suite/class finished: {} — passed={}, failed={}, skipped={}",
                context.getName(), context.getPassedTests().size(),
                context.getFailedTests().size(), context.getSkippedTests().size());
    }

    private void captureFailureScreenshot(String testName, ExtentTest test) {
        if (!DriverManager.isDriverInitialized()) {
            Log.warn("No active WebDriver on this thread; skipping failure screenshot for [{}]", testName);
            return;
        }
        try {
            ScreenshotManager.captureAndSave(testName);
            test.addScreenCaptureFromBase64String(ScreenshotManager.captureAsBase64(), "Failure screenshot");
            AllureUtils.attachScreenshot(testName + "_failure");
        } catch (Exception e) {
            Log.warn("Could not capture failure screenshot for [{}]: {}", testName, e.getMessage());
        }
    }
}
