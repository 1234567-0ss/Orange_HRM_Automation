package com.orangehrm.automation.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.logger.Log;
import com.orangehrm.automation.reports.AllureUtils;
import com.orangehrm.automation.reports.ExtentManager;
import com.orangehrm.automation.reports.GrcHtmlReportManager;
import com.orangehrm.automation.screenshots.ScreenshotManager;
import io.cucumber.testng.Pickle;
import io.cucumber.testng.PickleWrapper;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Path;
import java.util.List;

/**
 * Per-test lifecycle observer: logs and updates the Extent report on every
 * start/pass/fail/skip, captures + attaches a screenshot (to Extent and
 * Allure) at the moment of failure — before teardown quits the driver, since
 * a screenshot taken after {@code driver.quit()} is worthless — and feeds the
 * GRC-style HTML report (Phase 6) with one row per test, including exactly
 * the log lines emitted during it (via {@link Log#startCapture()}).
 *
 * <p>Deliberately contains no assertions or business logic; it only observes
 * results TestNG already produced and routes them to the reporting layer.
 */
public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        Log.startCapture();
        String label = extractLabel(result);
        ExtentTest test = ExtentManager.startTest(label, result.getMethod().getDescription());
        Log.info("Test started: {}", label);
        test.log(Status.INFO, "Test started: " + label);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        Log.info("Test passed: {}", extractLabel(result));
        ExtentManager.getTest().log(Status.PASS, "Test passed: " + extractLabel(result));
        ExtentManager.unload();
        record(result, "PASSED", null);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String label = extractLabel(result);
        Log.error("Test failed: {}", label);
        ExtentTest test = ExtentManager.getTest();
        test.log(Status.FAIL, result.getThrowable());
        String screenshotFileName = captureFailureScreenshot(label, test);
        ExtentManager.unload();
        record(result, "FAILED", screenshotFileName);
    }

    /**
     * With {@link com.orangehrm.automation.retry.RetryAnalyzer} in play, every
     * "skip" TestNG reports here is really a discarded retry attempt, not a
     * meaningful outcome — the retried scenario runs again immediately and its
     * own start/pass/fail will be recorded normally. Extent still gets a SKIP
     * entry for traceability, but the GRC-style report intentionally excludes
     * these (via {@link Log#stopCapture()} without a matching
     * {@code GrcHtmlReportManager.recordResult}), so its Total/Pass-rate
     * reflect actual scenario outcomes, not retry noise.
     */
    @Override
    public void onTestSkipped(ITestResult result) {
        Log.warn("Test skipped (discarded retry attempt): {}", extractLabel(result));
        ExtentManager.getTest().log(Status.SKIP, result.getThrowable() != null
                ? result.getThrowable().getMessage() : "Test skipped: " + extractLabel(result));
        ExtentManager.unload();
        Log.stopCapture();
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

    private void record(ITestResult result, String status, String screenshotFileName) {
        List<String> logs = Log.stopCapture();
        double durationSeconds = (result.getEndMillis() - result.getStartMillis()) / 1000.0;
        GrcHtmlReportManager.recordResult(
                extractLabel(result), extractModule(result), extractBrowser(result),
                status, durationSeconds, screenshotFileName, logs);
    }

    /** Cucumber scenarios run through a data-provider method — the real scenario name lives in the parameters, not the method name. */
    private String extractLabel(ITestResult result) {
        Pickle pickle = extractPickle(result);
        return pickle != null ? pickle.getName() : result.getMethod().getMethodName();
    }

    /** The feature file name (Cucumber's equivalent of the GRC project's "module"). */
    private String extractModule(ITestResult result) {
        Pickle pickle = extractPickle(result);
        if (pickle == null) {
            return result.getTestClass().getName();
        }
        String uri = pickle.getUri().toString();
        String fileName = uri.substring(uri.lastIndexOf('/') + 1);
        return fileName.replace(".feature", "");
    }

    private Pickle extractPickle(ITestResult result) {
        Object[] params = result.getParameters();
        if (params.length > 0 && params[0] instanceof PickleWrapper pickleWrapper) {
            return pickleWrapper.getPickle();
        }
        return null;
    }

    /** Which <test> block (Chrome/Firefox/Edge) this result belongs to — see testng.xml's browser parameter. */
    private String extractBrowser(ITestResult result) {
        String browser = result.getTestContext().getCurrentXmlTest().getParameter("browser");
        return browser != null ? browser : "n/a";
    }

    private String captureFailureScreenshot(String testName, ExtentTest test) {
        if (!DriverManager.isDriverInitialized()) {
            Log.warn("No active WebDriver on this thread; skipping failure screenshot for [{}]", testName);
            return null;
        }
        try {
            Path screenshotPath = ScreenshotManager.captureAndSave(testName);
            test.addScreenCaptureFromBase64String(ScreenshotManager.captureAsBase64(), "Failure screenshot");
            AllureUtils.attachScreenshot(testName + "_failure");
            return screenshotPath.getFileName().toString();
        } catch (Exception e) {
            Log.warn("Could not capture failure screenshot for [{}]: {}", testName, e.getMessage());
            return null;
        }
    }
}
