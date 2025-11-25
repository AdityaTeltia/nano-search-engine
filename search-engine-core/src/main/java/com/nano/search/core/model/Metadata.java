package com.nano.search.core.model;

import java.util.Map;

public class Metadata {
    private Map<String, Object> properties;

    public Metadata() {}

    public Metadata(Map<String, Object> properties) {
        this.properties = properties;
    }

    public Map<String, Object> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, Object> properties) {
        this.properties = properties;
    }
}

