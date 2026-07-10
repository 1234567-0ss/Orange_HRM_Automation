package com.orangehrm.automation.screenshots;

import com.orangehrm.automation.configuration.ConfigManager;
import com.orangehrm.automation.constants.FrameworkConstants;
import com.orangehrm.automation.exceptions.FrameworkException;
import com.orangehrm.automation.logger.Log;
import com.orangehrm.automation.utilities.ScreenshotUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;
import java.util.stream.Stream;

/**
 * Owns screenshot file naming, output directory, and retention — the actual
 * pixel capture is delegated to {@link ScreenshotUtils}. Centralizing this
 * here means swapping local disk for, e.g., S3 later touches only this class.
 */
public final class ScreenshotManager {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmssSSS").withZone(ZoneId.systemDefault());

    private ScreenshotManager() {
    }

    /**
     * Captures the current page and writes it to
     * {@code screenshots/<testName>_<timestamp>.png}.
     *
     * @return the absolute path of the written file
     */
    public static Path captureAndSave(String testName) {
        Path targetDir = Paths.get(FrameworkConstants.SCREENSHOTS_DIR);
        try {
            Files.createDirectories(targetDir);
            String fileName = sanitize(testName) + "_" + TIMESTAMP_FORMAT.format(Instant.now()) + ".png";
            Path targetFile = targetDir.resolve(fileName);
            Files.write(targetFile, ScreenshotUtils.captureAsBytes());
            Log.info("Screenshot saved: {}", targetFile);
            return targetFile;
        } catch (IOException e) {
            throw new FrameworkException("Failed to save screenshot for test: " + testName, e);
        }
    }

    /** For embedding directly into an HTML report (e.g. Extent's {@code addScreenCaptureFromBase64String}). */
    public static String captureAsBase64() {
        return ScreenshotUtils.captureAsBase64();
    }

    /** Deletes screenshot files older than {@code retention.screenshot.days} (default 7) from the screenshots directory. */
    public static void cleanupOldScreenshots() {
        int retentionDays = ConfigManager.getInstance().getInt("retention.screenshot.days", 7);
        Path targetDir = Paths.get(FrameworkConstants.SCREENSHOTS_DIR);
        if (!Files.isDirectory(targetDir)) {
            return;
        }
        Instant cutoff = Instant.now().minus(Duration.ofDays(retentionDays));
        try (Stream<Path> files = Files.list(targetDir)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> isOlderThan(path, cutoff))
                    .forEach(ScreenshotManager::deleteQuietly);
        } catch (IOException e) {
            Log.warn("Could not scan screenshots directory for cleanup: {}", e.getMessage());
        }
    }

    private static boolean isOlderThan(Path path, Instant cutoff) {
        try {
            return Files.getLastModifiedTime(path).toInstant().isBefore(cutoff);
        } catch (IOException e) {
            return false;
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.delete(path);
            Log.debug("Deleted expired screenshot: {}", path);
        } catch (IOException e) {
            Log.warn("Could not delete expired screenshot [{}]: {}", path, e.getMessage());
        }
    }

    private static String sanitize(String testName) {
        return testName.replaceAll("[^a-zA-Z0-9-_]", "_");
    }
}
