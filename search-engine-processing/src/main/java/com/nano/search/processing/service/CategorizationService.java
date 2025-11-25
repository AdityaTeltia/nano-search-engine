package com.nano.search.processing.service;

import com.nano.search.core.model.Chunk;
import com.nano.search.storage.service.ChunkStorageService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CategorizationService {
    private final ChunkStorageService chunkStorageService;

    public CategorizationService(ChunkStorageService chunkStorageService) {
        this.chunkStorageService = chunkStorageService;
    }

    public CategorizationResult categorizeChunks(String documentId, List<Chunk> newChunks) {
        List<Chunk> existingChunks = chunkStorageService.findByDocumentId(documentId);
        Map<String, Chunk> existingByHash = existingChunks.stream()
            .collect(Collectors.toMap(Chunk::getHash, chunk -> chunk));

        List<Chunk> toEmbed = new java.util.ArrayList<>();
        List<Chunk> toUpsert = new java.util.ArrayList<>();
        Set<String> validHashes = new java.util.HashSet<>();

        for (Chunk chunk : newChunks) {
            String hash = computeHash(chunk.getContent());
            chunk.setHash(hash);
            validHashes.add(hash);

            Chunk existing = existingByHash.get(hash);
            if (existing == null) {
                toEmbed.add(chunk);
                toUpsert.add(chunk);
            } else {
                chunk.setChunkId(existing.getChunkId());
                chunk.setEmbedding(existing.getEmbedding());
                toUpsert.add(chunk);
            }
        }

        return new CategorizationResult(toEmbed, toUpsert, validHashes);
    }

    private String computeHash(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(content.getBytes(StandardCharsets.UTF_8));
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

    public static class CategorizationResult {
        private final List<Chunk> chunksToEmbed;
        private final List<Chunk> chunksToUpsert;
        private final Set<String> validHashes;

        public CategorizationResult(List<Chunk> chunksToEmbed, List<Chunk> chunksToUpsert, Set<String> validHashes) {
            this.chunksToEmbed = chunksToEmbed;
            this.chunksToUpsert = chunksToUpsert;
            this.validHashes = validHashes;
        }

        public List<Chunk> getChunksToEmbed() {
            return chunksToEmbed;
        }

        public List<Chunk> getChunksToUpsert() {
            return chunksToUpsert;
        }

        public Set<String> getValidHashes() {
            return validHashes;
        }
    }
}

