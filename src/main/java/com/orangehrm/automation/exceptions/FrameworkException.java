package com.orangehrm.automation.exceptions;

/**
 * Root of the framework's custom exception hierarchy. Unchecked (extends
 * {@link RuntimeException}) because a framework-level failure — a driver that
 * won't start, a config key that's missing — is not something calling test code
 * is expected to recover from; it should fail the test loudly with an
 * actionable message rather than force every caller to declare/catch a checked
 * exception it can't do anything about.
 */
public class FrameworkException extends RuntimeException {

    public FrameworkException(String message) {
        super(message);
    }

    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
