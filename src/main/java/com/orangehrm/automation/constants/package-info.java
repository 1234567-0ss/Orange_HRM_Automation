/**
 * Centralized, immutable constant classes: {@code FrameworkConstants} (file-system
 * paths — reports dir, screenshots dir, test-data dir, computed once from
 * {@code user.dir}) and {@code AppConstants} (application-level values — default
 * timeouts, OrangeHRM module names, date formats).
 *
 * <p>No class outside this package should hard-code a path or a magic timeout
 * value; centralizing them here means a single change point when a directory
 * layout or a timeout policy changes (DRY).
 */
package com.orangehrm.automation.constants;
