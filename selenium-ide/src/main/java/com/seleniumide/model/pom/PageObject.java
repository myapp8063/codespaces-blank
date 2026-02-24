package com.seleniumide.model.pom;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "pageObject")
@XmlAccessorType(XmlAccessType.FIELD)
public class PageObject {

    @XmlElement(name = "elementLocator")
    private List<ElementLocator> locators = new ArrayList<>();

    private String name;
    private String url;

    public List<ElementLocator> getLocators() {
        return locators;
    }

    public void setLocators(List<ElementLocator> locators) {
        this.locators = locators;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}