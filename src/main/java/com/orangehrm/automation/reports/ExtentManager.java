package com.orangehrm.automation.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.constants.FrameworkConstants;
import com.orangehrm.automation.exceptions.FrameworkException;
import com.orangehrm.automation.logger.Log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Singleton {@link ExtentReports} instance (one HTML report file per JVM/suite
 * run) paired with a {@code ThreadLocal<ExtentTest>} so parallel TestNG threads
 * each log to their own node in the report tree without needing to pass an
 * {@code ExtentTest} reference through every method call.
 *
 * <p><b>Why the holder idiom, same as {@link ConfigManager}:</b> the report
 * sink must be created exactly once per run regardless of how many threads or
 * listener callbacks reference it; lazy, thread-safe initialization without a
 * {@code synchronized} block on every access.
 */
public final class ExtentManager {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").withZone(ZoneId.systemDefault());

    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    private static final class Holder {
        private static final ExtentReports INSTANCE = createExtentReports();
    }

    public static ExtentReports getInstance() {
        return Holder.INSTANCE;
    }

    public static ExtentTest startTest(String testName, String description) {
        ExtentTest test = getInstance().createTest(testName, description);
        CURRENT_TEST.set(test);
        return test;
    }

    /**
     * @return the current thread's in-progress {@link ExtentTest}
     * @throws FrameworkException if {@link #startTest(String, String)} was never called on this thread
     */
    public static ExtentTest getTest() {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            throw new FrameworkException(
                    "No ExtentTest started on thread [" + Thread.currentThread().getName()
                            + "]. Ensure ExtentManager.startTest() ran before logging to it.");
        }
        return test;
    }

    public static void unload() {
        CURRENT_TEST.remove();
    }

    /** Writes the accumulated report to disk. Call once, at suite end (see {@code listeners.SuiteListener}). */
    public static void flush() {
        getInstance().flush();
    }

    private static ExtentReports createExtentReports() {
        ConfigManager config = ConfigManager.getInstance();
        Path reportDir = Paths.get(FrameworkConstants.EXTENT_REPORT_DIR);
        try {
            Files.createDirectories(reportDir);
        } catch (IOException e) {
            throw new FrameworkException("Could not create Extent report directory: " + reportDir, e);
        }

        String reportName = config.get("report.name", "execution-report") + "_" + TIMESTAMP_FORMAT.format(Instant.now()) + ".html";
        Path reportFile = reportDir.resolve(reportName);

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFile.toString());
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle(config.get("report.title", "Automation Report"));
        sparkReporter.config().setReportName(config.get("report.title", "Automation Report"));

        ExtentReports extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Environment", config.getEnvironment().toString());
        extentReports.setSystemInfo("Browser", config.getBrowser().toString());
        extentReports.setSystemInfo("OS", System.getProperty("os.name"));

        Log.info("Extent report initialized: {}", reportFile);
        return extentReports;
    }
}
