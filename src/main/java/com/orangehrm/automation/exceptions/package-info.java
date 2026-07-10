/**
 * Custom unchecked exceptions ({@code FrameworkException},
 * {@code DriverInitializationException}, {@code ElementNotFoundException},
 * {@code ConfigurationException}, {@code DataProviderException}) that wrap and
 * add context to lower-level exceptions (Selenium, IO, SQL) so failures surface
 * with an actionable, framework-specific message instead of a raw stack trace
 * from a third-party library.
 */
package com.orangehrm.automation.exceptions;
