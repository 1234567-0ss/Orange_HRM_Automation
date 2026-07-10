package com.orangehrm.automation.constants;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Centralized, computed-once file-system paths. No other class in the
 * framework should build a path with string concatenation — a directory-layout
 * change (e.g. moving reports under {@code target/}) becomes a one-line edit
 * here instead of a search across every utility/listener that writes a file.
 */
public final class FrameworkConstants {

    private FrameworkConstants() {
    }

    private static final String PROJECT_ROOT = System.getProperty("user.dir");

    public static final String CONFIG_CLASSPATH_DIR = "config/";
    public static final String DEFAULT_CONFIG_FILE = CONFIG_CLASSPATH_DIR + "config.properties";

    public static final String REPORTS_DIR = Paths.get(PROJECT_ROOT, "reports").toString();
    public static final String EXTENT_REPORT_DIR = Paths.get(REPORTS_DIR, "extent").toString();
    public static final String SCREENSHOTS_DIR = Paths.get(PROJECT_ROOT, "screenshots").toString();
    public static final String LOGS_DIR = Paths.get(PROJECT_ROOT, "logs").toString();
    public static final String DOWNLOAD_DIR = Paths.get(PROJECT_ROOT, "target", "downloads").toString();

    public static final String TEST_DATA_DIR = Paths.get(PROJECT_ROOT, "src", "test", "resources", "testdata").toString();
    public static final String EXCEL_DATA_DIR = Paths.get(PROJECT_ROOT, "src", "test", "resources", "excel").toString();
    public static final String CSV_DATA_DIR = Paths.get(PROJECT_ROOT, "src", "test", "resources", "csv").toString();
    public static final String JSON_DATA_DIR = Paths.get(PROJECT_ROOT, "src", "test", "resources", "json").toString();

    /** Fallback defaults, used only if a key is absent from every properties layer. */
    public static final int DEFAULT_IMPLICIT_WAIT_SECONDS = 10;
    public static final int DEFAULT_EXPLICIT_WAIT_SECONDS = 20;
    public static final int DEFAULT_PAGE_LOAD_TIMEOUT_SECONDS = 30;
    public static final int DEFAULT_RETRY_COUNT = 1;

    public static Path resolveDownloadDir() {
        return Paths.get(DOWNLOAD_DIR);
    }
}
