package com.nano.search.search.service;

import com.nano.search.core.model.SearchQuery;
import com.nano.search.core.model.SearchResult;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class RerankingService {
    public List<SearchResult> rerank(List<SearchResult> results, SearchQuery query) {
        return results.stream()
            .sorted(Comparator.comparing(SearchResult::getScore).reversed())
            .toList();
    }
}

