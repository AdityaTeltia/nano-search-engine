package com.nano.search.storage.service;

import com.nano.search.core.model.SearchQuery;
import com.nano.search.core.model.SearchResult;
import com.nano.search.storage.entity.ChunkEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HybridSearchService {
    @PersistenceContext
    private EntityManager entityManager;

    public List<SearchResult> search(SearchQuery query, List<Float> queryEmbedding) {
        String embeddingStr = vectorToString(queryEmbedding);
        Double alpha = query.getAlpha() != null ? query.getAlpha() : 0.5;
        
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT c.*, ");
        sql.append("  (1 - (c.embedding <=> CAST(:queryVector AS vector))) as vector_score, ");
        sql.append("  ts_rank(c.full_text_vector, plainto_tsquery('english', :queryText)) as text_score ");
        sql.append("FROM chunks c ");
        sql.append("WHERE 1=1 ");
        
        if (query.getEntityIds() != null && !query.getEntityIds().isEmpty()) {
            sql.append("AND c.entity_id = ANY(:entityIds) ");
        }
        
        if (query.getDocumentIds() != null && !query.getDocumentIds().isEmpty()) {
            sql.append("AND c.document_id = ANY(:documentIds) ");
        }
        
        if (query.getExcludeDocumentIds() != null && !query.getExcludeDocumentIds().isEmpty()) {
            sql.append("AND c.document_id != ALL(:excludeDocumentIds) ");
        }
        
        if (query.getFromTimestamp() != null) {
            sql.append("AND c.created_at >= :fromTimestamp ");
        }
        
        if (query.getToTimestamp() != null) {
            sql.append("AND c.created_at <= :toTimestamp ");
        }
        
        if (query.getVectorThreshold() != null) {
            sql.append("AND (1 - (c.embedding <=> CAST(:queryVector AS vector))) >= :vectorThreshold ");
        }
        
        if (query.getTextThreshold() != null) {
            sql.append("AND ts_rank(c.full_text_vector, plainto_tsquery('english', :queryText)) >= :textThreshold ");
        }
        
        sql.append("ORDER BY ");
        sql.append("  (:alpha * (1 - (c.embedding <=> CAST(:queryVector AS vector))) + ");
        sql.append("   (1 - :alpha) * ts_rank(c.full_text_vector, plainto_tsquery('english', :queryText))) DESC ");
        sql.append("LIMIT :topK");
        
        Query jpaQuery = entityManager.createNativeQuery(sql.toString(), ChunkEntity.class);
        jpaQuery.setParameter("queryVector", embeddingStr);
        jpaQuery.setParameter("queryText", query.getQueryText());
        jpaQuery.setParameter("alpha", alpha);
        jpaQuery.setParameter("topK", query.getTopK());
        
        if (query.getEntityIds() != null && !query.getEntityIds().isEmpty()) {
            jpaQuery.setParameter("entityIds", query.getEntityIds().toArray(new String[0]));
        }
        
        if (query.getDocumentIds() != null && !query.getDocumentIds().isEmpty()) {
            jpaQuery.setParameter("documentIds", query.getDocumentIds().toArray(new String[0]));
        }
        
        if (query.getExcludeDocumentIds() != null && !query.getExcludeDocumentIds().isEmpty()) {
            jpaQuery.setParameter("excludeDocumentIds", query.getExcludeDocumentIds().toArray(new String[0]));
        }
        
        if (query.getFromTimestamp() != null) {
            jpaQuery.setParameter("fromTimestamp", query.getFromTimestamp());
        }
        
        if (query.getToTimestamp() != null) {
            jpaQuery.setParameter("toTimestamp", query.getToTimestamp());
        }
        
        if (query.getVectorThreshold() != null) {
            jpaQuery.setParameter("vectorThreshold", query.getVectorThreshold());
        }
        
        if (query.getTextThreshold() != null) {
            jpaQuery.setParameter("textThreshold", query.getTextThreshold());
        }
        
        @SuppressWarnings("unchecked")
        List<ChunkEntity> entities = jpaQuery.getResultList();
        
        return entities.stream()
            .map(entity -> {
                Double vectorScore = (Double) entityManager.createNativeQuery(
                    "SELECT 1 - (embedding <=> CAST(:queryVector AS vector)) FROM chunks WHERE chunk_id = :chunkId")
                    .setParameter("queryVector", embeddingStr)
                    .setParameter("chunkId", entity.getChunkId())
                    .getSingleResult();
                
                Double textScore = (Double) entityManager.createNativeQuery(
                    "SELECT ts_rank(full_text_vector, plainto_tsquery('english', :queryText)) FROM chunks WHERE chunk_id = :chunkId")
                    .setParameter("queryText", query.getQueryText())
                    .setParameter("chunkId", entity.getChunkId())
                    .getSingleResult();
                
                SearchResult result = new SearchResult();
                result.setChunk(toChunk(entity));
                result.setVectorScore(normalizeScore(vectorScore));
                result.setTextScore(normalizeScore(textScore));
                result.setScore(alpha * result.getVectorScore() + (1 - alpha) * result.getTextScore());
                
                return result;
            })
            .collect(Collectors.toList());
    }

    private String vectorToString(List<Float> vector) {
        return "[" + vector.stream()
            .map(String::valueOf)
            .collect(Collectors.joining(",")) + "]";
    }

    private Double normalizeScore(Double score) {
        if (score == null) return 0.0;
        return Math.max(0.0, Math.min(1.0, score));
    }

    private com.nano.search.core.model.Chunk toChunk(ChunkEntity entity) {
        com.nano.search.core.model.Chunk chunk = new com.nano.search.core.model.Chunk();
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
        return chunk;
    }
}

