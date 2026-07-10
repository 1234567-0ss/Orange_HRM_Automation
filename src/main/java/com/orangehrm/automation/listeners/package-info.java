/**
 * TestNG lifecycle listeners: {@code TestListener} ({@code ITestListener} — logs
 * and captures a screenshot on failure, updates Extent/Allure per test),
 * {@code SuiteListener} ({@code ISuiteListener} — suite-level start/finish, e.g.
 * environment banner, report initialization), and {@code ExecutionListener}
 * ({@code IExecutionListener} — JVM-wide execution start/finish, used for global
 * setup that must run exactly once regardless of suite count).
 *
 * <p>Listeners observe test execution from the outside; they never contain
 * assertions or business logic, keeping cross-cutting reporting/logging concerns
 * out of step definitions and test classes entirely.
 */
package com.orangehrm.automation.listeners;
