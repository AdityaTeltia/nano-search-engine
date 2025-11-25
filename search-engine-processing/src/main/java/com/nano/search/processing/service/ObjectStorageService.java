package com.nano.search.processing.service;

import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.time.Duration;
import java.util.UUID;

@Service
public class ObjectStorageService {
    private static final String BUCKET_NAME = "documents";

    public String uploadDocument(String entityId, String documentId, InputStream content, String contentType) {
        String key = generateKey(entityId, documentId);
        return storeObject(key, content, contentType);
    }

    public String generatePresignedUploadUrl(String entityId, String documentId, Duration expiration) {
        String key = generateKey(entityId, documentId);
        return generatePresignedUrl(key, expiration, true);
    }

    public String getDocumentUrl(String entityId, String documentId) {
        String key = generateKey(entityId, documentId);
        return getObjectUrl(key);
    }

    public InputStream downloadDocument(String entityId, String documentId) {
        String key = generateKey(entityId, documentId);
        return getObject(key);
    }

    private String generateKey(String entityId, String documentId) {
        return String.format("%s/%s/%s", entityId, documentId, UUID.randomUUID().toString());
    }

    private String storeObject(String key, InputStream content, String contentType) {
        return "s3://" + BUCKET_NAME + "/" + key;
    }

    private String generatePresignedUrl(String key, Duration expiration, boolean upload) {
        return "https://storage.example.com/" + BUCKET_NAME + "/" + key + "?presigned=true";
    }

    private String getObjectUrl(String key) {
        return "https://storage.example.com/" + BUCKET_NAME + "/" + key;
    }

    private InputStream getObject(String key) {
        return new java.io.ByteArrayInputStream(new byte[0]);
    }
}

