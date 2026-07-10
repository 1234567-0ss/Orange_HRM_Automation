/**
 * General-purpose object factories that are not tied to the WebDriver lifecycle:
 * {@code ExtentManagerFactory} (thread-safe ExtentReports instance), the Cucumber
 * PicoContainer object graph glue, and the REST Assured request-spec factory.
 *
 * <p>Kept separate from {@code driverfactory} deliberately: {@code driverfactory}
 * is strictly about producing {@code WebDriver} instances per the Strategy pattern,
 * while this package centralizes the "new X()" construction logic for every other
 * cross-cutting singleton/shared object in the framework, so that construction
 * logic never leaks into test/step-definition code.
 */
package com.orangehrm.automation.factory;
