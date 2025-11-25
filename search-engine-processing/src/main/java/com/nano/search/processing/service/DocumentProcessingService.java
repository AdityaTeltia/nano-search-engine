package com.nano.search.processing.service;

import com.nano.search.core.model.Chunk;
import com.nano.search.core.model.Document;
import com.nano.search.storage.service.ChunkStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentProcessingService {
    private final ChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final SummarizationService summarizationService;
    private final CategorizationService categorizationService;
    private final ChunkStorageService chunkStorageService;
    private final ObjectStorageService objectStorageService;

    public DocumentProcessingService(
            ChunkingService chunkingService,
            EmbeddingService embeddingService,
            SummarizationService summarizationService,
            CategorizationService categorizationService,
            ChunkStorageService chunkStorageService,
            ObjectStorageService objectStorageService) {
        this.chunkingService = chunkingService;
        this.embeddingService = embeddingService;
        this.summarizationService = summarizationService;
        this.chunkStorageService = chunkStorageService;
        this.categorizationService = categorizationService;
        this.objectStorageService = objectStorageService;
    }

    @Transactional
    public void processDocument(Document document, String content) {
        String documentId = document.getDocumentId();
        if (documentId == null) {
            documentId = UUID.randomUUID().toString();
            document.setDocumentId(documentId);
        }

        String summary = summarizationService.summarizeDocument(content);
        document.setSummary(summary);

        List<String> chunkTexts = chunkingService.recursiveChunk(content);
        List<Chunk> chunks = new ArrayList<>();

        for (int i = 0; i < chunkTexts.size(); i++) {
            Chunk chunk = new Chunk();
            chunk.setChunkId(UUID.randomUUID().toString());
            chunk.setDocumentId(documentId);
            chunk.setEntityId(document.getEntityId());
            chunk.setContent(chunkTexts.get(i));
            chunk.setPositionIndex(i);
            chunks.add(chunk);
        }

        CategorizationService.CategorizationResult categorization = 
            categorizationService.categorizeChunks(documentId, chunks);

        List<Chunk> toEmbed = categorization.getChunksToEmbed();
        if (!toEmbed.isEmpty()) {
            List<List<Float>> embeddings = embeddingService.generateEmbeddings(
                toEmbed.stream().map(Chunk::getContent).toList()
            );

            for (int i = 0; i < toEmbed.size(); i++) {
                toEmbed.get(i).setEmbedding(embeddings.get(i));
            }
        }

        chunkStorageService.upsertChunks(categorization.getChunksToUpsert());
        chunkStorageService.deleteOutdatedChunks(documentId, 
            new ArrayList<>(categorization.getValidHashes()));
    }

    public String extractContent(InputStream inputStream, String contentType) {
        try {
            return new String(inputStream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract content", e);
        }
    }
}

