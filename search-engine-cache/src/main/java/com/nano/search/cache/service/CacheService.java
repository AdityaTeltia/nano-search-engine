package com.nano.search.cache.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nano.search.core.model.SearchQuery;
import com.nano.search.core.model.SearchResult;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CacheService {
    private static final String CACHE_PREFIX = "search:";
    private static final String CHUNK_LOOKUP_PREFIX = "chunk:lookup:";
    private static final Duration DEFAULT_TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SemanticCacheService semanticCacheService;

    public CacheService(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            SemanticCacheService semanticCacheService) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.semanticCacheService = semanticCacheService;
    }

    public void put(SearchQuery query, List<SearchResult> results) {
        String queryHash = computeQueryHash(query);
        String cacheKey = buildCacheKey(query.getEntityIds(), queryHash);

        try {
            String resultsJson = objectMapper.writeValueAsString(results);
            redisTemplate.opsForValue().set(cacheKey, resultsJson, DEFAULT_TTL);

            semanticCacheService.put(query, queryHash, results);

            List<String> chunkIds = results.stream()
                .map(r -> r.getChunk().getChunkId())
                .collect(Collectors.toList());

            for (String chunkId : chunkIds) {
                String lookupKey = CHUNK_LOOKUP_PREFIX + chunkId;
                redisTemplate.opsForSet().add(lookupKey, queryHash);
                redisTemplate.expire(lookupKey, DEFAULT_TTL);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to cache search results", e);
        }
    }

    public List<SearchResult> get(SearchQuery query) {
        String queryHash = computeQueryHash(query);
        String cacheKey = buildCacheKey(query.getEntityIds(), queryHash);

        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            try {
                return objectMapper.readValue(cached, new TypeReference<List<SearchResult>>() {});
            } catch (Exception e) {
                return null;
            }
        }

        return semanticCacheService.get(query, query.getEntityIds());
    }

    public void invalidateChunks(List<String> chunkIds) {
        for (String chunkId : chunkIds) {
            String lookupKey = CHUNK_LOOKUP_PREFIX + chunkId;
            Set<String> queryHashes = redisTemplate.opsForSet().members(lookupKey);

            if (queryHashes != null) {
                for (String queryHash : queryHashes) {
                    Set<String> entityKeys = redisTemplate.keys(CACHE_PREFIX + "*:" + queryHash);
                    if (entityKeys != null) {
                        redisTemplate.delete(entityKeys);
                    }
                }
            }

            redisTemplate.delete(lookupKey);
        }

        semanticCacheService.invalidateChunks(chunkIds);
    }

    private String computeQueryHash(SearchQuery query) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String queryString = query.getQueryText() + 
                query.getEntityIds().toString() +
                (query.getDocumentIds() != null ? query.getDocumentIds().toString() : "") +
                (query.getAlpha() != null ? query.getAlpha().toString() : "");
            byte[] hashBytes = digest.digest(queryString.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private String buildCacheKey(Set<String> entityIds, String queryHash) {
        String entityKey = entityIds.stream().sorted().collect(Collectors.joining(","));
        return CACHE_PREFIX + entityKey + ":" + queryHash;
    }
}

