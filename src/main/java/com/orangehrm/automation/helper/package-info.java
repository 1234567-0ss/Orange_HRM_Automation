/**
 * Non-Selenium helper utilities: {@code RandomDataGenerator} (via JavaFaker-style
 * generation), {@code ExcelHelper} (Apache POI wrapper), {@code JsonHelper}
 * (Jackson wrapper), {@code CsvHelper}, and {@code DateHelper}. Distinguished from
 * {@code utilities} in that nothing here touches a {@code WebDriver} — these are
 * pure data/IO helpers reusable by API tests and DB validation as well as UI
 * tests.
 */
package com.orangehrm.automation.helper;
