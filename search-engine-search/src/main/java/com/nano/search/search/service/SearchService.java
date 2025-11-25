package com.nano.search.search.service;

import com.nano.search.core.model.SearchQuery;
import com.nano.search.core.model.SearchResult;
import com.nano.search.processing.service.EmbeddingService;
import com.nano.search.storage.service.HybridSearchService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SearchService {
    private final HybridSearchService hybridSearchService;
    private final EmbeddingService embeddingService;
    private final RerankingService rerankingService;

    public SearchService(
            HybridSearchService hybridSearchService,
            EmbeddingService embeddingService,
            RerankingService rerankingService) {
        this.hybridSearchService = hybridSearchService;
        this.embeddingService = embeddingService;
        this.rerankingService = rerankingService;
    }

    public List<SearchResult> search(SearchQuery query) {
        validateQuery(query);

        List<Float> queryEmbedding = embeddingService.generateEmbedding(query.getQueryText());
        List<SearchResult> results = hybridSearchService.search(query, queryEmbedding);

        if (Boolean.TRUE.equals(query.getEnableDeduplication())) {
            results = deduplicateByDocument(results);
        }

        if (Boolean.TRUE.equals(query.getEnableReranking())) {
            results = rerankingService.rerank(results, query);
        }

        return results;
    }

    private void validateQuery(SearchQuery query) {
        if (query.getQueryText() == null || query.getQueryText().trim().isEmpty()) {
            throw new IllegalArgumentException("Query text cannot be empty");
        }

        if (query.getEntityIds() == null || query.getEntityIds().isEmpty()) {
            throw new IllegalArgumentException("At least one entity ID must be specified");
        }

        if (query.getTopK() == null || query.getTopK() <= 0) {
            query.setTopK(10);
        }

        if (query.getAlpha() == null) {
            query.setAlpha(0.5);
        } else if (query.getAlpha() < 0 || query.getAlpha() > 1) {
            throw new IllegalArgumentException("Alpha must be between 0 and 1");
        }
    }

    private List<SearchResult> deduplicateByDocument(List<SearchResult> results) {
        Set<String> seenDocuments = new java.util.HashSet<>();
        return results.stream()
            .filter(result -> {
                String docId = result.getChunk().getDocumentId();
                if (seenDocuments.contains(docId)) {
                    return false;
                }
                seenDocuments.add(docId);
                return true;
            })
            .collect(Collectors.toList());
    }
}

