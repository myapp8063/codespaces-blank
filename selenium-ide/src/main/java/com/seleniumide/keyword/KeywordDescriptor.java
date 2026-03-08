package com.seleniumide.keyword;

import java.util.List;

public class KeywordDescriptor {

    private final String apiId;
    private final String name;
    private final String description;
    private final List<ParameterDescriptor> parameters;
    private final boolean isElementBased;
    private final KeywordType type;

    public KeywordDescriptor(String apiId, String name, String description, List<ParameterDescriptor> parameters, boolean isElementBased, KeywordType type) {
        this.apiId = apiId;
        this.name = name;
        this.description = description;
        this.parameters = parameters;
        this.isElementBased = isElementBased;
        this.type = type;
    }

    public KeywordType getType() {
        return type;
    }

    public String getApiId() {
        return apiId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<ParameterDescriptor> getParameters() {
        return parameters;
    }

    public boolean isElementBased() {
        return isElementBased;
    }
}