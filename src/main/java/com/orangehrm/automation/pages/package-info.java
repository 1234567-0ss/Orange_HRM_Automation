/**
 * Concrete Page Object classes — one per OrangeHRM screen (LoginPage, DashboardPage,
 * AdminPage, PimPage, LeavePage, etc.).
 *
 * <p>Each class extends {@code base.BasePage} and exposes business-flow methods
 * (e.g. {@code loginAsAdmin(user, pass)}) rather than raw element getters. Pages
 * compose reusable widgets from {@code pageobjects} (header, side menu, data grid)
 * instead of re-declaring the same locators on every page — this is what keeps
 * {@code pages} and {@code pageobjects} from overlapping: a "page" models a URL/
 * screen and its workflow, a "page object" (component) models a reusable UI widget
 * that appears on many pages.
 */
package com.orangehrm.automation.pages;
