/**
 * Reusable, stateless Selenium interaction utilities used across every page object:
 * JavaScript execution, dropdown/select handling, alert handling, iframe switching,
 * window/tab handling, mouse (Actions) and keyboard operations, scrolling, date
 * pickers, table/grid reading, Shadow DOM piercing, file upload, and download
 * verification.
 *
 * <p>These are the day-to-day "how do I click/read/wait on this element" helpers,
 * as distinct from {@code customwait} (wait *strategy* implementations) and
 * {@code screenshots}/{@code logger} (cross-cutting concerns with their own
 * packages because they are used by listeners/reports as well as page objects).
 */
package com.orangehrm.automation.utilities;
