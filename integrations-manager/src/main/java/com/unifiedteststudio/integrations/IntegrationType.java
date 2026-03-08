package com.unifiedteststudio.integrations;

/**
 * Defines the categories of third-party integrations supported by the Unified Test Studio.
 */
public enum IntegrationType {
    /**
     * For cloud-based testing grids like BrowserStack or LambdaTest.
     */
    CLOUD_GRID,

    /**
     * For Application Lifecycle Management (ALM) tools like Jira or TestRail.
     */
    ALM,

    /**
     * For AI-powered services like OpenAI for test data generation or locator suggestions.
     */
    AI_ASSISTANT
}
