/**
 * Cucumber lifecycle hooks: {@code @Before}/{@code @After} (browser launch/quit,
 * report initialization) and {@code @BeforeStep}/{@code @AfterStep} (per-step
 * logging, screenshot-on-failure attached to the Cucumber scenario). Hooks
 * delegate to {@code base.BaseTest} for the actual setup/teardown logic rather
 * than duplicating it — this package only supplies the Cucumber annotations that
 * invoke it at the right lifecycle point.
 */
package com.orangehrm.automation.hooks;
