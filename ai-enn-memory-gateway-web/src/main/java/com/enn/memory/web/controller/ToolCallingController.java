package com.enn.memory.web.controller;

import com.enn.memory.facade.ai.dto.ToolCallingRequest;
import com.enn.memory.facade.ai.dto.ToolCallingResponse;
import com.enn.memory.core.service.ai.ToolCallingCoreService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Tool Calling Controller
 *
 * REST API endpoint for AI chat with tool/function calling capabilities.
 */
@Slf4j
@RestController
@RequestMapping("/v1/chat")
public class ToolCallingController {

    private final ToolCallingCoreService toolCallingCoreService;

    public ToolCallingController(ToolCallingCoreService toolCallingCoreService) {
        this.toolCallingCoreService = toolCallingCoreService;
    }

    /**
     * POST /v1/chat/tool-calling - Chat with tool calling
     *
     * @param request Tool calling request with question and optional parameters
     * @return Tool calling response with AI answer and tool execution details
     */
    @PostMapping("/tool-calling")
    public ResponseEntity<ToolCallingResponse> toolCalling(@Valid @RequestBody ToolCallingRequest request) {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        long startTime = System.currentTimeMillis();

        log.info("POST /v1/chat/tool-calling - requestId: {}, question: {}, model: {}",
                requestId, request.getQuestion(), request.getModel());

        try {
            // Set timeout limit for tool calling (30 seconds)
            long timeoutMs = 30000; // 30 seconds
            long currentTime = System.currentTimeMillis();

            if (currentTime > startTime + timeoutMs) {
                long endTime = System.currentTimeMillis();
                ToolCallingResponse timeoutResponse = ToolCallingResponse.builder()
                        .answer("Error: Tool calling request timed out after " + timeoutMs + "ms")
                        .model(request.getModel() != null ? request.getModel() : "default")
                        .latencyMs(endTime - startTime)
                        .timestamp(java.time.Instant.now().toString())
                        .build();
                return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(timeoutResponse);
            }

            ToolCallingResponse response = toolCallingCoreService.toolChat(request);

            long endTime = System.currentTimeMillis();
            long totalLatency = endTime - startTime;

            log.info("POST /v1/chat/tool-calling completed - requestId: {}, status: 200, latency: {}ms, tools called: {}",
                    requestId, totalLatency, response.getToolCalls() != null ? response.getToolCalls().size() : 0);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error in POST /v1/chat/tool-calling - requestId: {}", requestId, e);
            long endTime = System.currentTimeMillis();
            long totalLatency = endTime - startTime;

            ToolCallingResponse errorResponse = ToolCallingResponse.builder()
                    .answer("Error: " + e.getMessage())
                    .model(request.getModel() != null ? request.getModel() : "default")
                    .latencyMs(totalLatency)
                    .timestamp(java.time.Instant.now().toString())
                    .build();

            // Handle tool execution errors specifically
            if (e.getMessage() != null && e.getMessage().contains("Tool")) {
                log.warn("Tool execution error - requestId: {}", requestId);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
            }

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Exception handler for IllegalArgumentException
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ToolCallingResponse> handleIllegalArgumentException(IllegalArgumentException e) {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        log.error("IllegalArgumentException in ToolCallingController - requestId: {}", requestId, e);

        ToolCallingResponse errorResponse = ToolCallingResponse.builder()
                .answer("Invalid request: " + e.getMessage())
                .model("default")
                .latencyMs(0L)
                .timestamp(java.time.Instant.now().toString())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Exception handler for generic exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ToolCallingResponse> handleGenericException(Exception e) {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        log.error("Exception in ToolCallingController - requestId: {}", requestId, e);

        ToolCallingResponse errorResponse = ToolCallingResponse.builder()
                .answer("Internal error: " + e.getMessage())
                .model("default")
                .latencyMs(0L)
                .timestamp(java.time.Instant.now().toString())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
