package com.orangehrm.automation.enums;

import com.orangehrm.automation.exceptions.ConfigurationException;

/**
 * Supported browsers. Using an enum instead of a raw String means an invalid
 * value (e.g. a typo in {@code config.properties}) fails fast with a clear
 * message at driver-creation time instead of silently falling through an
 * {@code if/else} chain.
 */
public enum Browser {

    CHROME,
    FIREFOX,
    EDGE;

    /**
     * Parses a browser name case-insensitively.
     *
     * @param value the raw value from configuration or a {@code -Dbrowser} override
     * @return the matching {@link Browser}
     * @throws ConfigurationException if {@code value} does not match a supported browser
     */
    public static Browser fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Browser value must not be null/blank.");
        }
        for (Browser browser : values()) {
            if (browser.name().equalsIgnoreCase(value.trim())) {
                return browser;
            }
        }
        throw new ConfigurationException(
                "Unsupported browser '" + value + "'. Supported values: chrome, firefox, edge.");
    }
}
