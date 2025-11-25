package com.nano.search.grpc.service;

import com.nano.search.cache.service.CacheService;
import com.nano.search.core.model.SearchQuery;
import com.nano.search.core.model.SearchResult;
import com.nano.search.grpc.Chunk;
import com.nano.search.grpc.SearchRequest;
import com.nano.search.grpc.SearchResponse;
import com.nano.search.grpc.SearchServiceGrpc;
import com.nano.search.search.service.SearchService;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@GrpcService
public class SearchServiceImpl extends SearchServiceGrpc.SearchServiceImplBase {
    private final SearchService searchService;
    private final CacheService cacheService;

    public SearchServiceImpl(SearchService searchService, CacheService cacheService) {
        this.searchService = searchService;
        this.cacheService = cacheService;
    }

    @Override
    public void search(SearchRequest request, StreamObserver<SearchResponse> responseObserver) {
        SearchQuery query = toSearchQuery(request);
        
        List<SearchResult> cached = cacheService.get(query);
        if (cached == null) {
            cached = searchService.search(query);
            cacheService.put(query, cached);
        }

        SearchResponse response = toSearchResponse(cached);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private SearchQuery toSearchQuery(SearchRequest request) {
        SearchQuery query = new SearchQuery();
        query.setQueryText(request.getQueryText());
        query.setEntityIds(Set.copyOf(request.getEntityIdsList()));
        if (!request.getDocumentIdsList().isEmpty()) {
            query.setDocumentIds(Set.copyOf(request.getDocumentIdsList()));
        }
        if (!request.getSourcesList().isEmpty()) {
            query.setSources(Set.copyOf(request.getSourcesList()));
        }
        if (!request.getTagsList().isEmpty()) {
            query.setTags(Set.copyOf(request.getTagsList()));
        }
        if (!request.getExcludeDocumentIdsList().isEmpty()) {
            query.setExcludeDocumentIds(Set.copyOf(request.getExcludeDocumentIdsList()));
        }
        if (request.getFromTimestamp() > 0) {
            query.setFromTimestamp(Instant.ofEpochSecond(request.getFromTimestamp()));
        }
        if (request.getToTimestamp() > 0) {
            query.setToTimestamp(Instant.ofEpochSecond(request.getToTimestamp()));
        }
        query.setTopK(request.getTopK() > 0 ? request.getTopK() : 10);
        query.setAlpha(request.getAlpha() > 0 ? request.getAlpha() : 0.5);
        query.setVectorThreshold(request.getVectorThreshold() > 0 ? request.getVectorThreshold() : null);
        query.setTextThreshold(request.getTextThreshold() > 0 ? request.getTextThreshold() : null);
        query.setEnableReranking(request.getEnableReranking());
        query.setEnableDeduplication(request.getEnableDeduplication());
        return query;
    }

    private SearchResponse toSearchResponse(List<SearchResult> results) {
        SearchResponse.Builder builder = SearchResponse.newBuilder();
        for (SearchResult result : results) {
            builder.addResults(toProtoSearchResult(result));
        }
        return builder.build();
    }

    private com.nano.search.grpc.SearchResult toProtoSearchResult(SearchResult result) {
        com.nano.search.core.model.Chunk chunk = result.getChunk();
        Chunk.Builder chunkBuilder = Chunk.newBuilder()
            .setChunkId(chunk.getChunkId())
            .setDocumentId(chunk.getDocumentId())
            .setEntityId(chunk.getEntityId())
            .setContent(chunk.getContent())
            .setHash(chunk.getHash());
        
        if (chunk.getPositionIndex() != null) {
            chunkBuilder.setPositionIndex(chunk.getPositionIndex());
        }
        if (chunk.getCategory() != null) {
            chunkBuilder.setCategory(chunk.getCategory());
        }
        if (chunk.getEmbedding() != null) {
            chunkBuilder.addAllEmbedding(chunk.getEmbedding());
        }

        com.nano.search.grpc.SearchResult.Builder resultBuilder = 
            com.nano.search.grpc.SearchResult.newBuilder()
                .setChunk(chunkBuilder.build())
                .setScore(result.getScore());
        
        if (result.getVectorScore() != null) {
            resultBuilder.setVectorScore(result.getVectorScore());
        }
        if (result.getTextScore() != null) {
            resultBuilder.setTextScore(result.getTextScore());
        }
        
        return resultBuilder.build();
    }
}

