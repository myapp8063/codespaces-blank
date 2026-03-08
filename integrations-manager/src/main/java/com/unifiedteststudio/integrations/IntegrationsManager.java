package com.unifiedteststudio.integrations;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import java.util.stream.Collectors;

/**
 * Manages the lifecycle and access to all available integrations.
 * <p>
 * This class uses Java's {@link ServiceLoader} to discover all implementations
 * of the {@link ConfigurableIntegration} interface available on the classpath.
 */
public class IntegrationsManager {

    private final List<ConfigurableIntegration> availableIntegrations;

    /**
     * Initializes the manager and discovers all available integrations.
     */
    public IntegrationsManager() {
        this.availableIntegrations = new ArrayList<>();
        ServiceLoader<ConfigurableIntegration> loader = ServiceLoader.load(ConfigurableIntegration.class);
        loader.forEach(availableIntegrations::add);
    }

    /**
     * Gets all discovered integrations.
     *
     * @return A list of all available {@link ConfigurableIntegration} instances.
     */
    public List<ConfigurableIntegration> getAvailableIntegrations() {
        return availableIntegrations;
    }

    /**
     * Gets all integrations of a specific type.
     *
     * @param type The {@link IntegrationType} to filter by.
     * @return A list of integrations matching the specified type.
     */
    public List<ConfigurableIntegration> getIntegrationsByType(IntegrationType type) {
        return availableIntegrations.stream()
                .filter(integration -> integration.getIntegrationType() == type)
                .collect(Collectors.toList());
    }
}