package com.enn.memory.core.service.ai;

import com.enn.memory.facade.ai.dto.ToolCallResult;
import com.enn.memory.facade.ai.dto.ToolCallingRequest;
import com.enn.memory.facade.ai.dto.ToolCallingResponse;
import com.enn.memory.integration.ai.service.ToolCallingAIService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Tool Calling Core Service
 *
 * Core business logic for tool calling functionality.
 * Orchestrates tool calling requests and responses between Web layer and Integration layer.
 */
@Slf4j
@Service
public class ToolCallingCoreService {

    private final ToolCallingAIService toolCallingAIService;

    public ToolCallingCoreService(ToolCallingAIService toolCallingAIService) {
        this.toolCallingAIService = toolCallingAIService;
    }

    /**
     * Process a tool calling request
     *
     * @param request The tool calling request
     * @return Tool calling response with AI answer and tool execution details
     */
    public ToolCallingResponse toolChat(ToolCallingRequest request) {
        long startTime = System.currentTimeMillis();

        log.info("Processing tool calling request - question: {}, model: {}, temperature: {}, maxTokens: {}",
                request.getQuestion(),
                request.getModel(),
                request.getTemperature(),
                request.getMaxTokens());

        // Validate enabled tools filter if provided
        if (request.getEnabledTools() != null && !request.getEnabledTools().isEmpty()) {
            log.debug("Enabled tools filter: {}", request.getEnabledTools());
            // TODO: Implement enabled tools filtering in ToolCallingAIService
        }

        // Initialize tool call results list
        java.util.List<ToolCallResult> toolCallResults = new java.util.ArrayList<>();

        try {
            // Call the integration service for tool calling
            String answer = toolCallingAIService.toolChat(request.getQuestion(), toolCallResults);

            long endTime = System.currentTimeMillis();
            long latencyMs = endTime - startTime;

            log.info("Tool calling request completed - latency: {}ms, tools called: {}",
                    latencyMs, toolCallResults.size());

            // Build and return the response DTO
            return ToolCallingResponse.builder()
                    .answer(answer)
                    .toolCalls(toolCallResults)
                    .model(request.getModel() != null ? request.getModel() : "default")
                    .latencyMs(latencyMs)
                    .timestamp(java.time.Instant.now().toString())
                    .build();

        } catch (Exception e) {
            log.error("Error processing tool calling request", e);
            long endTime = System.currentTimeMillis();
            long latencyMs = endTime - startTime;

            // Return error response
            return ToolCallingResponse.builder()
                    .answer("Error: " + e.getMessage())
                    .toolCalls(toolCallResults)
                    .model(request.getModel() != null ? request.getModel() : "default")
                    .latencyMs(latencyMs)
                    .timestamp(java.time.Instant.now().toString())
                    .build();
        }
    }
}
