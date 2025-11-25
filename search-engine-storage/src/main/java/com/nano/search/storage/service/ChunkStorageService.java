package com.nano.search.storage.service;

import com.nano.search.core.model.Chunk;
import com.nano.search.storage.entity.ChunkEntity;
import com.nano.search.storage.repository.ChunkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChunkStorageService {
    private final ChunkRepository chunkRepository;

    public ChunkStorageService(ChunkRepository chunkRepository) {
        this.chunkRepository = chunkRepository;
    }

    @Transactional
    public void upsertChunks(List<Chunk> chunks) {
        List<ChunkEntity> entities = chunks.stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
        chunkRepository.saveAll(entities);
    }

    @Transactional
    public void deleteOutdatedChunks(String documentId, List<String> validHashes) {
        chunkRepository.deleteOutdatedChunks(documentId, validHashes.stream().collect(java.util.stream.Collectors.toSet()));
    }

    @Transactional
    public void deleteByDocumentId(String documentId) {
        chunkRepository.deleteByDocumentId(documentId);
    }

    public List<Chunk> findByDocumentId(String documentId) {
        return chunkRepository.findByDocumentId(documentId).stream()
            .map(this::toModel)
            .collect(Collectors.toList());
    }

    private ChunkEntity toEntity(Chunk chunk) {
        ChunkEntity entity = new ChunkEntity();
        entity.setChunkId(chunk.getChunkId());
        entity.setDocumentId(chunk.getDocumentId());
        entity.setEntityId(chunk.getEntityId());
        entity.setContent(chunk.getContent());
        entity.setHash(chunk.getHash());
        entity.setPositionIndex(chunk.getPositionIndex());
        entity.setCategory(chunk.getCategory());
        entity.setMetadata(chunk.getMetadata());
        
        if (chunk.getEmbedding() != null) {
            entity.setEmbedding(vectorToString(chunk.getEmbedding()));
        }
        
        Instant now = Instant.now();
        if (chunk.getCreatedAt() != null) {
            entity.setCreatedAt(chunk.getCreatedAt());
        } else {
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        
        return entity;
    }

    private Chunk toModel(ChunkEntity entity) {
        Chunk chunk = new Chunk();
        chunk.setChunkId(entity.getChunkId());
        chunk.setDocumentId(entity.getDocumentId());
        chunk.setEntityId(entity.getEntityId());
        chunk.setContent(entity.getContent());
        chunk.setHash(entity.getHash());
        chunk.setPositionIndex(entity.getPositionIndex());
        chunk.setCategory(entity.getCategory());
        chunk.setMetadata(entity.getMetadata());
        chunk.setCreatedAt(entity.getCreatedAt());
        chunk.setUpdatedAt(entity.getUpdatedAt());
        
        if (entity.getEmbedding() != null) {
            chunk.setEmbedding(stringToVector(entity.getEmbedding()));
        }
        
        return chunk;
    }

    private String vectorToString(List<Float> vector) {
        return "[" + vector.stream()
            .map(f -> String.valueOf(f))
            .collect(Collectors.joining(",")) + "]";
    }

    private List<Float> stringToVector(String vectorStr) {
        String cleaned = vectorStr.replace("[", "").replace("]", "");
        String[] parts = cleaned.split(",");
        return java.util.Arrays.stream(parts)
            .map(String::trim)
            .map(Float::parseFloat)
            .collect(Collectors.toList());
    }
}

