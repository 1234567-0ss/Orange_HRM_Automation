/**
 * Thin, static wrapper ({@code LogManager}/{@code Log}) around Log4j2 so call
 * sites write {@code Log.info("...")} instead of repeating
 * {@code LogManager.getLogger(ThisClass.class)} boilerplate in every file, and so
 * the underlying logging library could be swapped later behind one seam
 * (Dependency Inversion).
 */
package com.orangehrm.automation.logger;
