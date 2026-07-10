/**
 * Framework and domain enumerations: {@code Browser}, {@code Environment},
 * {@code WaitStrategy}, {@code UserRole}, {@code LeaveStatus}, {@code ActionType}.
 * Using enums instead of raw Strings for these values gives compile-time safety
 * (a typo like {@code "Chorme"} fails to compile rather than failing at runtime)
 * and makes valid values self-documenting via IDE autocomplete.
 */
package com.orangehrm.automation.enums;
