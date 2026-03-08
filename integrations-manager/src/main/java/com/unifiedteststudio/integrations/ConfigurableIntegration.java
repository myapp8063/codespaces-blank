package com.unifiedteststudio.integrations;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.scene.Node;

/**
 * Defines the contract for a third-party integration that provides a UI
 * for configuration within the main settings dialog.
 */
public interface ConfigurableIntegration extends UnifiedTestStudioIntegration {

    /**
     * Gets the display name of the integration.
     *
     * @return The user-friendly name of the integration (e.g., "BrowserStack").
     */
    String getIntegrationName();

    /**
     * Gets a brief description of what the integration does.
     *
     * @return A short description for display in the UI.
     */
    String getIntegrationDescription();

    /**
     * Gets the type of the integration.
     *
     * @return The {@link IntegrationType} enum value.
     */
    IntegrationType getIntegrationType();

    /**
     * Creates and returns the JavaFX node that contains the UI controls for
     * configuring this integration.
     *
     * @return A {@link Node} to be embedded in the settings dialog.
     */
    Node getConfigurationNode();

    /**
     * Gets the reactive property representing the current status of the integration.
     * The UI will bind to this property to show a live status indicator.
     *
     * @return A read-only property wrapping the {@link IntegrationStatus}.
     */
    ReadOnlyObjectProperty<IntegrationStatus> getStatusProperty();
}