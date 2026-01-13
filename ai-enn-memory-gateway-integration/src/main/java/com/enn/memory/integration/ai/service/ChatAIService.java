package com.enn.memory.integration.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * Chat AI Service - Wraps Spring AI ChatModel for AI provider integration
 *
 * This service provides a clean abstraction over Spring AI's ChatModel,
 * handling communication with AI providers (OpenAI or compatible).
 */
@Slf4j
@Service
public class ChatAIService {

    private final ChatModel chatModel;

    /**
     * Constructor with ChatModel injection (auto-created by Spring AI)
     *
     * @param chatModel The Spring AI ChatModel bean
     */
    public ChatAIService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * Simple chat method for testing - accepts a prompt and returns the AI response
     *
     * @param prompt The user's question or prompt
     * @return The AI's response text
     */
    public String chat(String prompt) {
        log.info("Sending chat request to AI provider with prompt: {}", prompt);
        ChatResponse response = chatModel.call(new Prompt(prompt));
        String result = response.getResult().getOutput().getText();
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

        Prompt promptObj = new Prompt(prompt,optionsBuilder.build());

        // Note: In Spring AI 1.0.0-M5, options can be set via ChatOptions
        // For per-request options, we would need to construct the prompt with options
        ChatResponse response = chatModel.call(promptObj);
        String result = response.getResult().getOutput().getText();

        log.info("Received response from AI provider: {}", result);
        return result;
    }

    public Flux<ChatResponse> chatStreamWithOptions(String prompt, String model, Double temperature, Integer maxTokens){
        log.info("Sending chat request with options - prompt: {}, model: {}, temperature: {}, maxTokens: {}",
                prompt, model, temperature, maxTokens);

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

        Prompt promptObj = new Prompt(prompt,optionsBuilder.build());

        return chatModel.stream(promptObj).doOnNext(chatResponse -> {}).doOnComplete(() -> log.info(""));
    }

}
