/**
 * Wait-strategy implementations beyond the basic explicit waits already used
 * throughout {@code utilities}: a {@code FluentWaitFactory} (polling interval +
 * ignored-exception configuration) and a {@code CustomWait} wrapper exposing
 * intention-revealing methods such as {@code waitForAjaxComplete()} and
 * {@code waitForElementStable()} for conditions {@code ExpectedConditions} does
 * not cover out of the box.
 */
package com.orangehrm.automation.customwait;
