package com.nano.search.processing.service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {
    private static final int EMBEDDING_DIMENSION = 1536;

    public List<Float> generateEmbedding(String text) {
        return callEmbeddingAPI(text);
    }

    public List<List<Float>> generateEmbeddings(List<String> texts) {
        return texts.stream()
            .map(this::generateEmbedding)
            .toList();
    }

    private List<Float> callEmbeddingAPI(String text) {
        return new java.util.ArrayList<>(java.util.Collections.nCopies(EMBEDDING_DIMENSION, 0.0f));
    }
}

