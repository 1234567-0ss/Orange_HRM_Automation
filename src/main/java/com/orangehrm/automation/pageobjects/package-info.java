/**
 * Reusable UI component objects shared by multiple pages: the top navigation bar,
 * the collapsible side menu, the generic data table/grid (used by PIM, Admin,
 * Leave list views alike), the modal dialog wrapper, and the toast/notification
 * banner.
 *
 * <p>Without this package, identical locators (e.g. the side-menu links or the
 * generic grid's pagination controls) would be duplicated across every page class
 * that shows them. Each component is instantiated once per page via composition
 * ({@code pages} hold a reference to the component, they do not extend it) —
 * favoring composition over inheritance, consistent with SOLID's
 * Interface Segregation and Single Responsibility principles.
 */
package com.orangehrm.automation.pageobjects;
