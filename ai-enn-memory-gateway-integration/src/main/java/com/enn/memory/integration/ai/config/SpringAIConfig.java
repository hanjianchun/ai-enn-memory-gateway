package com.enn.memory.integration.ai.config;

import org.springframework.context.annotation.Configuration;

/**
 * Spring AI Configuration
 *
 * This class configures the Spring AI integration for the application.
 * The actual ChatModel and other Spring AI components are auto-configured by
 * the spring-ai-openai-spring-boot-starter based on the properties in
 * application.properties.
 */
@Configuration
public class SpringAIConfig {
    // Spring AI components are auto-configured via spring-ai-openai-spring-boot-starter
    // Configuration properties are in application.properties:
    // - spring.ai.openai.api-key
    // - spring.ai.openai.chat.options.model
    // - spring.ai.openai.chat.options.temperature
    // - spring.ai.openai.base-url
}
