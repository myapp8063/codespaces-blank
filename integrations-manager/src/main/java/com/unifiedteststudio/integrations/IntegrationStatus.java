package com.unifiedteststudio.integrations;

/**
 * Represents the operational status of a third-party integration.
 */
public enum IntegrationStatus {
    /**
     * The integration is configured correctly and is ready for use.
     */
    ACTIVE,

    /**
     * The integration is not configured or is disabled.
     */
    INACTIVE,

    /**
     * The integration is configured, but there is an error (e.g., invalid credentials, network issue).
     */
    ERROR
}