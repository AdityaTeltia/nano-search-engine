package com.nano.search.api.controller;

import com.nano.search.core.model.Document;
import com.nano.search.processing.service.DocumentProcessingService;
import com.nano.search.processing.service.ObjectStorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {
    private final DocumentProcessingService documentProcessingService;
    private final ObjectStorageService objectStorageService;

    public DocumentController(
            DocumentProcessingService documentProcessingService,
            ObjectStorageService objectStorageService) {
        this.documentProcessingService = documentProcessingService;
        this.objectStorageService = objectStorageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Document> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("entityId") String entityId,
            @RequestParam(value = "documentId", required = false) String documentId,
            @RequestParam(value = "source", required = false) String source) throws IOException {
        
        Document document = new Document();
        document.setDocumentId(documentId);
        document.setEntityId(entityId);
        document.setSource(source != null ? source : "upload");
        document.setContentType(file.getContentType());

        String storageUrl = objectStorageService.uploadDocument(
            entityId, 
            document.getDocumentId(), 
            file.getInputStream(), 
            file.getContentType()
        );
        document.setStorageUrl(storageUrl);

        String content = documentProcessingService.extractContent(file.getInputStream(), file.getContentType());
        documentProcessingService.processDocument(document, content);

        return ResponseEntity.ok(document);
    }

    @GetMapping("/presigned-url")
    public ResponseEntity<String> getPresignedUploadUrl(
            @RequestParam("entityId") String entityId,
            @RequestParam("documentId") String documentId) {
        
        String url = objectStorageService.generatePresignedUploadUrl(
            entityId, 
            documentId, 
            Duration.ofHours(1)
        );
        
        return ResponseEntity.ok(url);
    }
}

