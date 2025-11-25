package com.nano.search.api.controller;

import com.nano.search.cache.service.CacheService;
import com.nano.search.core.model.SearchQuery;
import com.nano.search.core.model.SearchResult;
import com.nano.search.search.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {
    private final SearchService searchService;
    private final CacheService cacheService;

    public SearchController(SearchService searchService, CacheService cacheService) {
        this.searchService = searchService;
        this.cacheService = cacheService;
    }

    @PostMapping
    public ResponseEntity<List<SearchResult>> search(@RequestBody SearchQuery query) {
        List<SearchResult> cached = cacheService.get(query);
        if (cached != null) {
            return ResponseEntity.ok(cached);
        }

        List<SearchResult> results = searchService.search(query);
        cacheService.put(query, results);
        
        return ResponseEntity.ok(results);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}

