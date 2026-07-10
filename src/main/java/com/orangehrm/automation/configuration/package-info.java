/**
 * Environment-aware configuration loading: {@code ConfigManager} (Singleton) reads
 * {@code config-<env>.properties} chosen via the {@code -Denv=} system property
 * (wired to Maven profiles: dev/qa/uat/prod) and exposes strongly-typed getters.
 *
 * <p>Test code never calls {@code System.getProperty} or reads a
 * {@code .properties} file directly — it always goes through
 * {@code ConfigManager.getInstance()}, which is the only class that knows the
 * environment-selection and property-precedence rules (system property overrides
 * file value overrides default).
 */
package com.orangehrm.automation.configuration;
