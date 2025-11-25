package com.nano.search.core.model;

import java.util.Set;

public class Entity {
    private String entityId;
    private String entityType;
    private Set<String> parentEntities;
    private Metadata metadata;

    public Entity() {}

    public Entity(String entityId, String entityType) {
        this.entityId = entityId;
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Set<String> getParentEntities() {
        return parentEntities;
    }

    public void setParentEntities(Set<String> parentEntities) {
        this.parentEntities = parentEntities;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public void setMetadata(Metadata metadata) {
        this.metadata = metadata;
    }
}

