package com.enn.memory.core.service.ai;

import com.enn.memory.facade.ai.dto.ChatRequest;
import com.enn.memory.facade.ai.dto.ChatResponse;
import com.enn.memory.integration.ai.service.ChatAIService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * Chat Core Service - Core business logic for AI Q&A functionality
 *
 * This service handles the core business logic for the AI chat feature,
 * including latency measurement and preparation of the response DTO.
 */
@Slf4j
@Service
public class ChatCoreService {

    private final ChatAIService chatAIService;

    public ChatCoreService(ChatAIService chatAIService) {
        this.chatAIService = chatAIService;
    }

    /**
     * Ask a question and get AI response
     *
     * @param request ChatRequest containing the question and optional parameters
     * @return ChatResponse containing the AI answer, model used, and latency
     */
    public ChatResponse ask(ChatRequest request) {
        long startTime = System.currentTimeMillis();

        log.info("Processing chat request - question: {}, model: {}, temperature: {}, maxTokens: {}",
                request.getQuestion(), request.getModel(), request.getTemperature(), request.getMaxTokens());

        // Call the integration service to get AI response
        String answer = chatAIService.chatWithOptions(
                request.getQuestion(),
                request.getModel(),
                request.getTemperature(),
                request.getMaxTokens()
        );

        long endTime = System.currentTimeMillis();
        long latencyMs = endTime - startTime;

        log.info("Chat request completed - latency: {}ms", latencyMs);

        // Build the response DTO
        return ChatResponse.builder()
                .answer(answer)
                .model(request.getModel() != null ? request.getModel() : "default")
                .latencyMs(latencyMs)
                .timestamp(java.time.Instant.now().toString())
                .build();
    }
    public Flux<ChatResponse> streamChat(ChatRequest request) {
        long startTime = System.currentTimeMillis();

        log.info("Processing streaming chat request - question: {}, model: {}, temperature: {}, maxTokens: {}",
                request.getQuestion(), request.getModel(), request.getTemperature(), request.getMaxTokens());

        // Call the integration service to get streaming AI response
        // 将 Spring AI 的 ChatResponse 转换为自定义的 ChatResponse DTO
        return chatAIService.chatStreamWithOptions(
                request.getQuestion(),
                request.getModel(),
                request.getTemperature(),
                request.getMaxTokens()
        ).map(aiResponse -> {
            // 将 Spring AI 的 ChatResponse 转换为自定义 DTO
            // 安全地提取流式响应的文本内容
            String chunkText = "";

            if (aiResponse != null && aiResponse.getResults() != null && !aiResponse.getResults().isEmpty()) {
                // 从 getResults() 的第一个元素中提取文本
                chunkText = aiResponse.getResults().get(0).getOutput().getText();
            }

            return ChatResponse.builder()
                    .answer(chunkText)
                    .model(request.getModel() != null ? request.getModel() : "default")
                    .latencyMs(System.currentTimeMillis() - startTime)
                    .timestamp(java.time.Instant.now().toString())
                    .build();
        }).doOnComplete(() -> {
            long totalTime = System.currentTimeMillis() - startTime;
            log.info("Streaming chat request completed - total latency: {}ms", totalTime);
        }).doOnError(error -> {
            log.error("Streaming chat request failed: {}", error.getMessage(), error);
        });
    }
}
