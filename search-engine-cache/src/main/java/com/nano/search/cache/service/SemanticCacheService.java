package com.nano.search.cache.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nano.search.core.model.SearchQuery;
import com.nano.search.core.model.SearchResult;
import com.nano.search.processing.service.EmbeddingService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class SemanticCacheService {
    private static final String SEMANTIC_CACHE_PREFIX = "semantic:";
    private static final double SIMILARITY_THRESHOLD = 0.85;

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final EmbeddingService embeddingService;

    public SemanticCacheService(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            EmbeddingService embeddingService) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.embeddingService = embeddingService;
    }

    public void put(SearchQuery query, String queryHash, List<SearchResult> results) {
        try {
            String queryEmbeddingStr = embeddingToString(embeddingService.generateEmbedding(query.getQueryText()));
            String cacheKey = buildSemanticKey(query.getEntityIds(), queryHash);
            
            String value = objectMapper.writeValueAsString(new SemanticCacheEntry(queryEmbeddingStr, results));
            redisTemplate.opsForValue().set(cacheKey, value);
        } catch (Exception e) {
        }
    }

    public List<SearchResult> get(SearchQuery query, Set<String> entityIds) {
        try {
            List<Float> queryEmbedding = embeddingService.generateEmbedding(query.getQueryText());
            Set<String> keys = redisTemplate.keys(SEMANTIC_CACHE_PREFIX + "*");
            
            if (keys == null) {
                return null;
            }

            for (String key : keys) {
                String cached = redisTemplate.opsForValue().get(key);
                if (cached != null) {
                    SemanticCacheEntry entry = objectMapper.readValue(cached, SemanticCacheEntry.class);
                    
                    if (matchesEntityFilter(key, entityIds)) {
                        List<Float> cachedEmbedding = stringToEmbedding(entry.getQueryEmbedding());
                        double similarity = cosineSimilarity(queryEmbedding, cachedEmbedding);
                        
                        if (similarity >= SIMILARITY_THRESHOLD) {
                            return entry.getResults();
                        }
                    }
                }
            }
        } catch (Exception e) {
        }
        
        return null;
    }

    public void invalidateChunks(List<String> chunkIds) {
    }

    private String embeddingToString(List<Float> embedding) {
        return embedding.stream()
            .map(String::valueOf)
            .collect(java.util.stream.Collectors.joining(","));
    }

    private List<Float> stringToEmbedding(String embeddingStr) {
        String[] parts = embeddingStr.split(",");
        return java.util.Arrays.stream(parts)
            .map(Float::parseFloat)
            .toList();
    }

    private double cosineSimilarity(List<Float> a, List<Float> b) {
        if (a.size() != b.size()) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.size(); i++) {
            dotProduct += a.get(i) * b.get(i);
            normA += a.get(i) * a.get(i);
            normB += b.get(i) * b.get(i);
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private String buildSemanticKey(Set<String> entityIds, String queryHash) {
        String entityKey = entityIds.stream().sorted().collect(java.util.stream.Collectors.joining(","));
        return SEMANTIC_CACHE_PREFIX + entityKey + ":" + queryHash;
    }

    private boolean matchesEntityFilter(String key, Set<String> entityIds) {
        String entityKey = entityIds.stream().sorted().collect(java.util.stream.Collectors.joining(","));
        return key.contains(entityKey);
    }

    private static class SemanticCacheEntry {
        private String queryEmbedding;
        private List<SearchResult> results;

        public SemanticCacheEntry() {}

        public SemanticCacheEntry(String queryEmbedding, List<SearchResult> results) {
            this.queryEmbedding = queryEmbedding;
            this.results = results;
        }

        public String getQueryEmbedding() {
            return queryEmbedding;
        }

        public void setQueryEmbedding(String queryEmbedding) {
            this.queryEmbedding = queryEmbedding;
        }

        public List<SearchResult> getResults() {
            return results;
        }

        public void setResults(List<SearchResult> results) {
            this.results = results;
        }
    }
}

