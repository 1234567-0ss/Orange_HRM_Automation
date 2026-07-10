package com.orangehrm.automation.exceptions;

/** Thrown when configuration (a property, an environment, a browser value) is missing or invalid. */
public class ConfigurationException extends FrameworkException {

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
