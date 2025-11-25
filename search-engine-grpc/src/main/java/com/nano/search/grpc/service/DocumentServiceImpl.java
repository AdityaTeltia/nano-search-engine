package com.nano.search.grpc.service;

import com.nano.search.core.model.Document;
import com.nano.search.grpc.DocumentServiceGrpc;
import com.nano.search.grpc.GetPresignedUrlRequest;
import com.nano.search.grpc.GetPresignedUrlResponse;
import com.nano.search.grpc.UploadDocumentRequest;
import com.nano.search.grpc.UploadDocumentResponse;
import com.nano.search.processing.service.DocumentProcessingService;
import com.nano.search.processing.service.ObjectStorageService;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.io.ByteArrayInputStream;
import java.time.Duration;

@GrpcService
public class DocumentServiceImpl extends DocumentServiceGrpc.DocumentServiceImplBase {
    private final DocumentProcessingService documentProcessingService;
    private final ObjectStorageService objectStorageService;

    public DocumentServiceImpl(
            DocumentProcessingService documentProcessingService,
            ObjectStorageService objectStorageService) {
        this.documentProcessingService = documentProcessingService;
        this.objectStorageService = objectStorageService;
    }

    @Override
    public void uploadDocument(UploadDocumentRequest request, StreamObserver<UploadDocumentResponse> responseObserver) {
        Document document = new Document();
        document.setDocumentId(request.getDocumentId());
        document.setEntityId(request.getEntityId());
        document.setSource(request.getSource());
        document.setContentType(request.getContentType());

        String storageUrl = objectStorageService.uploadDocument(
            request.getEntityId(),
            request.getDocumentId(),
            new ByteArrayInputStream(request.getContent().toByteArray()),
            request.getContentType()
        );
        document.setStorageUrl(storageUrl);

        String content = documentProcessingService.extractContent(
            new ByteArrayInputStream(request.getContent().toByteArray()),
            request.getContentType()
        );
        documentProcessingService.processDocument(document, content);

        UploadDocumentResponse response = UploadDocumentResponse.newBuilder()
            .setDocumentId(document.getDocumentId())
            .setStorageUrl(document.getStorageUrl())
            .setSummary(document.getSummary() != null ? document.getSummary() : "")
            .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getPresignedUrl(GetPresignedUrlRequest request, StreamObserver<GetPresignedUrlResponse> responseObserver) {
        String url = objectStorageService.generatePresignedUploadUrl(
            request.getEntityId(),
            request.getDocumentId(),
            Duration.ofHours(1)
        );

        GetPresignedUrlResponse response = GetPresignedUrlResponse.newBuilder()
            .setUrl(url)
            .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}

