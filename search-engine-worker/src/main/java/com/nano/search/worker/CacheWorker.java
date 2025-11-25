package com.nano.search.worker;

import com.nano.search.cache.service.CacheService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CacheWorker {
    private final CacheService cacheService;

    public CacheWorker(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @RabbitListener(queues = "cache.invalidation.queue")
    public void handleCacheInvalidation(List<String> chunkIds) {
        cacheService.invalidateChunks(chunkIds);
    }
}

