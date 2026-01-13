package com.enn.memory.core.service.ai.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Async Configuration for RAG document vectorization
 *
 * Enables @Async support for document processing and vectorization.
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig {

    @Value("${memory.async.thread-pool.core-size:4}")
    private int corePoolSize;

    @Value("${memory.async.thread-pool.max-size:10}")
    private int maxPoolSize;

    @Value("${memory.async.thread-pool.queue-capacity:100}")
    private int queueCapacity;

    /**
     * Thread pool task executor for async document vectorization
     */
    @Bean(name = "vectorizeExecutor")
    public Executor vectorizeExecutor() {
        log.info("Initializing vectorize executor with coreSize={}, maxSize={}, queueCapacity={}",
                corePoolSize, maxPoolSize, queueCapacity);

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("vectorize-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();

        return executor;
    }
}
