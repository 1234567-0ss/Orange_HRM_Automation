package com.orangehrm.automation.utilities;

import com.orangehrm.automation.customwait.CustomWait;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

/** Wraps Selenium's {@link Select} for native {@code <select>} dropdowns. */
public final class DropdownUtils {

    private DropdownUtils() {
    }

    public static void selectByVisibleText(By locator, String visibleText) {
        select(locator).selectByVisibleText(visibleText);
    }

    public static void selectByValue(By locator, String value) {
        select(locator).selectByValue(value);
    }

    public static void selectByIndex(By locator, int index) {
        select(locator).selectByIndex(index);
    }

    public static String getSelectedOption(By locator) {
        return select(locator).getFirstSelectedOption().getText();
    }

    public static List<String> getAllOptions(By locator) {
        return select(locator).getOptions().stream()
                .map(option -> option.getText())
                .collect(Collectors.toList());
    }

    public static boolean isMultiple(By locator) {
        return select(locator).isMultiple();
    }

    private static Select select(By locator) {
        return new Select(CustomWait.waitForVisible(locator));
    }
}
