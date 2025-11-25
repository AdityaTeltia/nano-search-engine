package com.nano.search.core.model;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

public class SearchQuery {
    private String queryText;
    private Set<String> entityIds;
    private Set<String> documentIds;
    private Set<String> sources;
    private Set<String> tags;
    private Map<String, Object> metadataFilters;
    private Set<String> excludeDocumentIds;
    private Instant fromTimestamp;
    private Instant toTimestamp;
    private Integer topK;
    private Double alpha;
    private Double vectorThreshold;
    private Double textThreshold;
    private Boolean enableReranking;
    private Boolean enableDeduplication;
    private Map<String, Object> agentParameters;

    public SearchQuery() {
        this.topK = 10;
        this.alpha = 0.5;
        this.enableReranking = false;
        this.enableDeduplication = false;
    }

    public String getQueryText() {
        return queryText;
    }

    public void setQueryText(String queryText) {
        this.queryText = queryText;
    }

    public Set<String> getEntityIds() {
        return entityIds;
    }

    public void setEntityIds(Set<String> entityIds) {
        this.entityIds = entityIds;
    }

    public Set<String> getDocumentIds() {
        return documentIds;
    }

    public void setDocumentIds(Set<String> documentIds) {
        this.documentIds = documentIds;
    }

    public Set<String> getSources() {
        return sources;
    }

    public void setSources(Set<String> sources) {
        this.sources = sources;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public Map<String, Object> getMetadataFilters() {
        return metadataFilters;
    }

    public void setMetadataFilters(Map<String, Object> metadataFilters) {
        this.metadataFilters = metadataFilters;
    }

    public Set<String> getExcludeDocumentIds() {
        return excludeDocumentIds;
    }

    public void setExcludeDocumentIds(Set<String> excludeDocumentIds) {
        this.excludeDocumentIds = excludeDocumentIds;
    }

    public Instant getFromTimestamp() {
        return fromTimestamp;
    }

    public void setFromTimestamp(Instant fromTimestamp) {
        this.fromTimestamp = fromTimestamp;
    }

    public Instant getToTimestamp() {
        return toTimestamp;
    }

    public void setToTimestamp(Instant toTimestamp) {
        this.toTimestamp = toTimestamp;
    }

    public Integer getTopK() {
        return topK;
    }

    public void setTopK(Integer topK) {
        this.topK = topK;
    }

    public Double getAlpha() {
        return alpha;
    }

    public void setAlpha(Double alpha) {
        this.alpha = alpha;
    }

    public Double getVectorThreshold() {
        return vectorThreshold;
    }

    public void setVectorThreshold(Double vectorThreshold) {
        this.vectorThreshold = vectorThreshold;
    }

    public Double getTextThreshold() {
        return textThreshold;
    }

    public void setTextThreshold(Double textThreshold) {
        this.textThreshold = textThreshold;
    }

    public Boolean getEnableReranking() {
        return enableReranking;
    }

    public void setEnableReranking(Boolean enableReranking) {
        this.enableReranking = enableReranking;
    }

    public Boolean getEnableDeduplication() {
        return enableDeduplication;
    }

    public void setEnableDeduplication(Boolean enableDeduplication) {
        this.enableDeduplication = enableDeduplication;
    }

    public Map<String, Object> getAgentParameters() {
        return agentParameters;
    }

    public void setAgentParameters(Map<String, Object> agentParameters) {
        this.agentParameters = agentParameters;
    }
}

