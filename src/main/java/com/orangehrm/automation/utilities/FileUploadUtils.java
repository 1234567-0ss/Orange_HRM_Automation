package com.orangehrm.automation.utilities;

import com.orangehrm.automation.customwait.CustomWait;
import org.openqa.selenium.By;

import java.nio.file.Path;

/**
 * File upload via {@code sendKeys} on a native {@code <input type="file">} —
 * no OS-level file dialog automation (AutoIt/Robot) needed since these inputs
 * accept a path directly through the WebDriver protocol.
 */
public final class FileUploadUtils {

    private FileUploadUtils() {
    }

    public static void uploadFile(By fileInputLocator, Path filePath) {
        CustomWait.waitForVisible(fileInputLocator).sendKeys(filePath.toAbsolutePath().toString());
    }
}
