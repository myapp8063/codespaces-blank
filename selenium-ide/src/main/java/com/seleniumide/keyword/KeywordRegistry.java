package com.seleniumide.keyword;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KeywordRegistry {

    private static final Logger logger = LoggerFactory.getLogger(KeywordRegistry.class);
    private final Map<String, KeywordDescriptor> keywordDescriptorMap = new HashMap<>();
    private final Map<String, Class<? extends Keyword>> keywordClassMap = new HashMap<>();

    public void registerKeyword(KeywordDescriptor descriptor, Class<? extends Keyword> keywordClass) {
        keywordDescriptorMap.put(descriptor.getApiId(), descriptor);
        keywordClassMap.put(descriptor.getApiId(), keywordClass);
        logger.debug("Registered keyword: {} -> {}", descriptor.getApiId(), descriptor.getName());
    }

    public KeywordDescriptor getKeywordDescriptor(String apiId) {
        return keywordDescriptorMap.get(apiId);
    }

    public KeywordDescriptor getKeywordDescriptorByName(String name) {
        return keywordDescriptorMap.values().stream()
                .filter(d -> d.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public List<KeywordDescriptor> getAllKeywordDescriptors() {
        return new ArrayList<>(keywordDescriptorMap.values());
    }

    public List<KeywordDescriptor> getElementBasedKeywordDescriptors() {
        return keywordDescriptorMap.values().stream()
                .filter(KeywordDescriptor::isElementBased)
                .collect(java.util.stream.Collectors.toList());
    }

    public Keyword getKeyword(String apiId) {
        Class<? extends Keyword> keywordClass = keywordClassMap.get(apiId);
        if (keywordClass != null) {
            try {
                return keywordClass.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                logger.error("Failed to instantiate keyword for apiId: {}", apiId, e);
            }
        }
        return null;
    }
}