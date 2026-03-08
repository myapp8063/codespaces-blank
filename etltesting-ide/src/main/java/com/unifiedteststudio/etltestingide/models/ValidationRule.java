package com.unifiedteststudio.etltestingide.models;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = RowCountMatchRule.class, name = "rowCountMatch"),
    @JsonSubTypes.Type(value = ColumnDataMatchRule.class, name = "columnDataMatch"),
    @JsonSubTypes.Type(value = CustomTransformationRule.class, name = "customTransformation")
})
public abstract class ValidationRule {
    
    public abstract String getRuleType();
    
    public abstract String getDetails();

    @Override
    public String toString() {
        return getDetails();
    }
}
