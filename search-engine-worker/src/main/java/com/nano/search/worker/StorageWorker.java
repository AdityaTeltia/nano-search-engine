package com.nano.search.worker;

import com.nano.search.processing.service.ObjectStorageService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class StorageWorker {
    private final ObjectStorageService objectStorageService;

    public StorageWorker(ObjectStorageService objectStorageService) {
        this.objectStorageService = objectStorageService;
    }

    @RabbitListener(queues = "storage.queue")
    public void handleStorageEvent(String message) {
    }
}

