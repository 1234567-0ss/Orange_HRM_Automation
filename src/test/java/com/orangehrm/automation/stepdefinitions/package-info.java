/**
 * Cucumber step definition classes, one per feature area (Login, Admin, PIM,
 * Leave). Steps translate Gherkin into calls on {@code pages} objects only — they
 * contain no locators and no low-level Selenium calls, keeping the Gherkin-to-Java
 * binding layer thin and the page objects the single source of truth for how a
 * screen is interacted with.
 */
package com.orangehrm.automation.stepdefinitions;
