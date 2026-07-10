/**
 * Reporting engines: {@code ExtentManager} (thread-safe Singleton ExtentReports
 * instance + ThreadLocal {@code ExtentTest}), Allure annotation/attachment helpers,
 * and a custom dark-themed HTML report builder (summary cards, expandable
 * per-test log rows, failure-screenshot modal) modeled after the project's
 * existing GRC report look-and-feel.
 *
 * <p>Three report types are kept because they serve different audiences: Extent
 * for a rich local/CI HTML report, Allure for trend/history dashboards in
 * Jenkins, and the custom report for a lightweight, dependency-free artifact that
 * matches the organization's established visual style.
 */
package com.orangehrm.automation.reports;
