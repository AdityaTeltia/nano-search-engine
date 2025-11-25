package com.nano.search.worker.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {
    
    @Bean
    public Queue storageQueue() {
        return new Queue("storage.queue", true);
    }
    
    @Bean
    public Queue ingestionQueue() {
        return new Queue("ingestion.queue", true);
    }
    
    @Bean
    public Queue cacheInvalidationQueue() {
        return new Queue("cache.invalidation.queue", true);
    }
}

