/**
 * REST Assured API layer used for both pure API tests and UI/API hybrid flows
 * (e.g. create an employee via API, verify in the UI, delete via API, verify
 * removal). Holds the base request-specification builder and one client class per
 * OrangeHRM API resource (auth, employees).
 */
package com.orangehrm.automation.api;
