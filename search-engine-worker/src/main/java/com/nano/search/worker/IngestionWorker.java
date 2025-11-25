package com.nano.search.worker;

import com.nano.search.core.model.Document;
import com.nano.search.processing.service.DocumentProcessingService;
import com.nano.search.processing.service.ObjectStorageService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class IngestionWorker {
    private final DocumentProcessingService documentProcessingService;
    private final ObjectStorageService objectStorageService;

    public IngestionWorker(
            DocumentProcessingService documentProcessingService,
            ObjectStorageService objectStorageService) {
        this.documentProcessingService = documentProcessingService;
        this.objectStorageService = objectStorageService;
    }

    @RabbitListener(queues = "ingestion.queue")
    public void handleIngestionEvent(String message) {
    }
}

