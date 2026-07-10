/**
 * Factory + Strategy implementation for constructing browser-specific WebDriver
 * instances (Chrome, Firefox, Edge; local or remote/Grid).
 *
 * <p>{@code BrowserFactory} is the Factory: given a {@code Browser} enum it returns
 * a fully configured {@code WebDriver}. Each browser's option-building logic
 * (headless, incognito, download directory, SSL, window size) is isolated behind a
 * common {@code IBrowserStrategy} interface, one implementation per browser — the
 * Strategy pattern — so adding a new browser (e.g. Safari) means adding one new
 * class, not editing a growing if/else chain (Open/Closed Principle).
 */
package com.orangehrm.automation.driverfactory;
