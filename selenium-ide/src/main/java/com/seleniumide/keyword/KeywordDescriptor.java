package com.seleniumide.keyword;

import java.util.List;

public class KeywordDescriptor {

    private final String apiId;
    private final String name;
    private final String description;
    private final List<ParameterDescriptor> parameters;

    public KeywordDescriptor(String apiId, String name, String description, List<ParameterDescriptor> parameters) {
        this.apiId = apiId;
        this.name = name;
        this.description = description;
        this.parameters = parameters;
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
}