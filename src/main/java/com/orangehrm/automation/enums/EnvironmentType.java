package com.orangehrm.automation.enums;

import com.orangehrm.automation.exceptions.ConfigurationException;

/**
 * The execution environments the framework is configured for, matching the
 * {@code dev} / {@code qa} / {@code uat} / {@code prod} Maven profiles and their
 * corresponding {@code config-<env>.properties} files.
 */
public enum EnvironmentType {

    DEV,
    QA,
    UAT,
    PRODUCTION;

    /**
     * Parses an environment name case-insensitively. Accepts both {@code prod}
     * and {@code production} as aliases for {@link #PRODUCTION} since Maven
     * profile ids conventionally use the short form.
     *
     * @param value the raw value from the {@code env} system property
     * @return the matching {@link EnvironmentType}
     * @throws ConfigurationException if {@code value} does not match a supported environment
     */
    public static EnvironmentType fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Environment value must not be null/blank.");
        }
        String normalized = value.trim();
        if (normalized.equalsIgnoreCase("prod")) {
            return PRODUCTION;
        }
        for (EnvironmentType environmentType : values()) {
            if (environmentType.name().equalsIgnoreCase(normalized)) {
                return environmentType;
            }
        }
        throw new ConfigurationException(
                "Unsupported environment '" + value + "'. Supported values: dev, qa, uat, prod.");
    }

    /**
     * Maps back to the short id used in {@code config-<id>.properties} file names
     * and Maven profile ids (e.g. {@link #PRODUCTION} → {@code "prod"}, not
     * {@code "production"}).
     */
    public String toProfileId() {
        return this == PRODUCTION ? "prod" : name().toLowerCase();
    }
}
