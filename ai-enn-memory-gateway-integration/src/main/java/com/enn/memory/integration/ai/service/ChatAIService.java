package com.enn.memory.integration.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * Chat AI Service - Wraps Spring AI ChatClient for AI provider integration
 *
 * This service provides a clean abstraction over Spring AI's ChatClient,
 * handling communication with AI providers (OpenAI or compatible).
 */
@Slf4j
@Service
public class ChatAIService {

    private final ChatClient chatClient;

    /**
     * Constructor with ChatClient injection (auto-created by Spring AI)
     *
     * @param chatClient The Spring AI ChatClient bean
     */
    public ChatAIService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * Simple chat method for testing - accepts a prompt and returns the AI response
     *
     * @param prompt The user's question or prompt
     * @return The AI's response text
     */
    public String chat(String prompt) {
        log.info("Sending chat request to AI provider with prompt: {}", prompt);
        String result = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        log.info("Received response from AI provider: {}", result);
        return result;
    }

    /**
     * Chat with optional model parameters
     *
     * @param prompt The user's question or prompt
     * @param model Optional model name override
     * @param temperature Optional temperature parameter (0-1)
     * @param maxTokens Optional max tokens limit
     * @return The AI's response text
     */
    public String chatWithOptions(String prompt, String model, Double temperature, Integer maxTokens) {
        log.info("Sending chat request with options - prompt: {}, model: {}, temperature: {}, maxTokens: {}",
                prompt, model, temperature, maxTokens);

        var promptSpec = chatClient.prompt().user(prompt);

        // Build options if provided
        if (model != null || temperature != null || maxTokens != null) {
            OpenAiChatOptions.Builder optionsBuilder = OpenAiChatOptions.builder();
            if (model != null) {
                optionsBuilder.model(model);
            }
            if (temperature != null) {
                optionsBuilder.temperature(temperature);
            }
            if (maxTokens != null) {
                optionsBuilder.maxTokens(maxTokens);
            }
            promptSpec.options(optionsBuilder.build());
        }

        String result = promptSpec.call().content();

        log.info("Received response from AI provider: {}", result);
        return result;
    }

    public Flux<String> chatStreamWithOptions(String prompt, String model, Double temperature, Integer maxTokens){
        log.info("Sending chat request with options - prompt: {}, model: {}, temperature: {}, maxTokens: {}",
                prompt, model, temperature, maxTokens);

        var promptSpec = chatClient.prompt().user(prompt);

        // Build options if provided
        if (model != null || temperature != null || maxTokens != null) {
            OpenAiChatOptions.Builder optionsBuilder = OpenAiChatOptions.builder();
            if (model != null) {
                optionsBuilder.model(model);
            }
            if (temperature != null) {
                optionsBuilder.temperature(temperature);
            }
            if (maxTokens != null) {
                optionsBuilder.maxTokens(maxTokens);
            }
            promptSpec.options(optionsBuilder.build());
        }

        return promptSpec.stream().content();
    }

}
