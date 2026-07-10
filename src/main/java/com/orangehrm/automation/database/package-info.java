/**
 * JDBC/MySQL data-validation layer: {@code DBConnectionManager} (Singleton
 * connection provider) and {@code DBUtils} (parameterized query execution,
 * result-set-to-POJO mapping) used to cross-check UI state (e.g. an employee
 * created via the UI) directly against the underlying database, independent of
 * what the application's own API/UI report back.
 */
package com.orangehrm.automation.database;
