package com.enn.memory.integration.ai.config;

import org.springframework.context.annotation.Configuration;

/**
 * VectorStore Configuration for RAG functionality
 *
 * This class marks the package for Spring AI auto-configuration.
 * The actual PgVectorStore bean is auto-configured by spring-ai-pgvector-store-spring-boot-starter
 * based on the properties in application.properties:
 * - spring.ai.vectorstore.pgvector.index
 * - spring.ai.vectorstore.pgvector.dimension
 * - spring.ai.vectorstore.pgvector.distance-type
 */
@Configuration
public class VectorStoreConfig {
    // VectorStore bean is auto-configured by spring-ai-pgvector-store-spring-boot-starter
    // Configuration properties are in application.properties
}
