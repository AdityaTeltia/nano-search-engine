package com.nano.search.storage.repository;

import com.nano.search.storage.entity.ChunkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ChunkRepository extends JpaRepository<ChunkEntity, String> {
    List<ChunkEntity> findByDocumentId(String documentId);
    
    List<ChunkEntity> findByEntityId(String entityId);
    
    List<ChunkEntity> findByHash(String hash);
    
    @Modifying
    @Query("DELETE FROM ChunkEntity c WHERE c.documentId = :documentId AND c.hash NOT IN :validHashes")
    void deleteOutdatedChunks(@Param("documentId") String documentId, @Param("validHashes") Set<String> validHashes);
    
    @Modifying
    @Query("DELETE FROM ChunkEntity c WHERE c.documentId = :documentId")
    void deleteByDocumentId(@Param("documentId") String documentId);
}

