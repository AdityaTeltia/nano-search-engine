package com.nano.search.core.model;

import java.util.Map;

public class SearchResult {
    private Chunk chunk;
    private Double score;
    private Double vectorScore;
    private Double textScore;
    private Map<String, Object> metadata;

    public SearchResult() {}

    public SearchResult(Chunk chunk, Double score) {
        this.chunk = chunk;
        this.score = score;
    }

    public Chunk getChunk() {
        return chunk;
    }

    public void setChunk(Chunk chunk) {
        this.chunk = chunk;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Double getVectorScore() {
        return vectorScore;
    }

    public void setVectorScore(Double vectorScore) {
        this.vectorScore = vectorScore;
    }

    public Double getTextScore() {
        return textScore;
    }

    public void setTextScore(Double textScore) {
        this.textScore = textScore;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}

