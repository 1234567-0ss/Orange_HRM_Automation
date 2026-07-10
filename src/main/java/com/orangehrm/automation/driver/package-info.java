/**
 * Owns the WebDriver instance's lifecycle and thread-safe access to it.
 *
 * <p>{@code DriverManager} wraps a {@code ThreadLocal<WebDriver>} so that parallel
 * TestNG threads each get their own isolated driver instance with no risk of one
 * thread reaching into another thread's browser session. This package answers
 * "how do I get/set/remove the current thread's driver" — it does not know how to
 * *construct* a ChromeDriver vs a FirefoxDriver; that responsibility belongs to
 * {@code driverfactory}. Splitting "holds the instance" (driver) from "builds the
 * instance" (driverfactory) keeps each class single-responsibility and makes the
 * ThreadLocal contract easy to reason about and unit test in isolation.
 */
package com.orangehrm.automation.driver;
