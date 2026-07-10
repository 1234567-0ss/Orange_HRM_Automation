/**
 * Plain TestNG {@code @Test} classes used for the non-Cucumber test types that
 * don't benefit from Gherkin (pure API tests, pure DB validation tests, and
 * data-driven Excel/CSV/JSON-backed UI tests using {@code @DataProvider}). BDD
 * scenarios live under {@code stepdefinitions} instead; this package is for
 * scenarios where a business-readable Gherkin layer adds no value.
 */
package com.orangehrm.automation.tests;
