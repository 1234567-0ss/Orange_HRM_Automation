/**
 * Framework-level base classes that are shared across both the TestNG and Cucumber
 * execution paths.
 *
 * <p>{@code base} holds the abstract {@code BasePage} (common Selenium element
 * operations every page object inherits) and {@code BaseTest} (common
 * setup/teardown logic — driver init, logging, reporting hooks). These classes are
 * intentionally framework-agnostic: they contain no {@code @Test} or
 * {@code @Given/@When/@Then} annotations, so the same setup/teardown logic can be
 * invoked from a plain TestNG {@code @BeforeMethod} <b>or</b> a Cucumber
 * {@code @Before} hook without duplicating code. The annotated entry points live in
 * {@code src/test/java} (testrunners/hooks); this package only holds the reusable
 * logic they delegate to.
 */
package com.orangehrm.automation.base;
