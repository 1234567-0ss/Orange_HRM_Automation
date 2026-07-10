package com.orangehrm.automation.exceptions;

/** Thrown when a {@code WebDriver} instance cannot be created or retrieved for the current thread. */
public class DriverInitializationException extends FrameworkException {

    public DriverInitializationException(String message) {
        super(message);
    }

    public DriverInitializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
