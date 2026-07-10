/**
 * Cucumber-TestNG runner classes annotated with {@code @CucumberOptions}. Each
 * runner wires a feature-file glob, tag expression, and glue package to a report
 * plugin set (Extent/Allure/JSON). Separate runners exist per suite type
 * (smoke/regression/module) so CI jobs can target one runner class instead of
 * filtering tags at the command line every time.
 */
package com.orangehrm.automation.testrunners;
