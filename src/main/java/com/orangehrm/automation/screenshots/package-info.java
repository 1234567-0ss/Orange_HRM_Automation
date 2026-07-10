/**
 * Screenshot storage/retrieval policy: {@code ScreenshotManager} decides the file
 * naming convention, output directory, and retention/cleanup for captured images,
 * and hands back a path/base64 string for the reporting layer to embed. The
 * actual pixel-capture call ({@code TakesScreenshot#getScreenshotAs}) lives in
 * {@code utilities.ScreenshotUtils}; this package owns *what happens to the file
 * after it's captured*, keeping capture logic and storage policy independently
 * testable and replaceable (e.g. swapping local disk for S3 later touches only
 * this package).
 */
package com.orangehrm.automation.screenshots;
