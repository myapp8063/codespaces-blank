package com.seleniumide.keyword;

public class ParameterDescriptor {

    private final String name;
    private final ParameterType type;
    private final String description;

    public ParameterDescriptor(String name, ParameterType type, String description) {
        this.name = name;
        this.type = type;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public ParameterType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }
}