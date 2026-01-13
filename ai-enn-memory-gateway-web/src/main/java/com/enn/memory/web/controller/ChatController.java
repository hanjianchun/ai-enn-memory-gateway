package com.enn.memory.web.controller;

import com.enn.memory.common.result.Result;
import com.enn.memory.core.service.ai.ChatCoreService;
import com.enn.memory.facade.ai.dto.ChatRequest;
import com.enn.memory.facade.ai.dto.ChatResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

/**
 * Chat Controller - Q&A API endpoint
 *
 * Provides REST API endpoint for AI-powered question answering.
 */
@Slf4j
@RestController
@RequestMapping("/v1/chat")
@Tag(name = "Chat AI", description = "AI-powered question answering API")
public class ChatController {

    @Autowired
    private ChatCoreService chatCoreService;

    /**
     * Ask a question and get AI response
     *
     * @param request ChatRequest containing the question and optional parameters
     * @return ChatResponse containing the AI answer, model used, and latency
     */
    @PostMapping("/ask")
    @Operation(
        summary = "Ask AI a question",
        description = "Submit a question to the AI provider and receive a response"
    )
    public Result<ChatResponse> ask(@Valid @RequestBody ChatRequest request) {
        log.info("Received chat request - question: {}, model: {}", request.getQuestion(), request.getModel());
        ChatResponse response = chatCoreService.ask(request);
        log.info("Chat request completed - latency: {}ms", response.getLatencyMs());
        return Result.success(response);
    }

    @PostMapping(value = "/stream/ask",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAsk(@Valid @RequestBody ChatRequest request) {
        log.info("Received streaming chat request - question: {}, model: {}", request.getQuestion(), request.getModel());

        // 创建 SSE Emitter，设置超时时间（30分钟）
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);

        // 异步处理流式响应
        Flux<ChatResponse> responseFlux = chatCoreService.streamChat(request);

        responseFlux.subscribe(
                // onNext: 收到每个数据块时发送
                chatResponse -> {
                    try {
                        emitter.send(SseEmitter.event().data(chatResponse));
                        log.debug("Sent chunk: {}", chatResponse.getAnswer());
                    } catch (Exception e) {
                        log.error("Error sending SSE event: {}", e.getMessage(), e);
                        emitter.completeWithError(e);
                    }
                },
                // onError: 发生错误时
                error -> {
                    log.error("Streaming error: {}", error.getMessage(), error);
                    emitter.completeWithError(error);
                },
                // onComplete: 流完成时
                () -> {
                    log.info("Streaming completed successfully");
                    emitter.complete();
                }
        );

        return emitter;
    }

    /**
     * Exception handler for validation errors
     *
     * @param ex the validation exception
     * @return error response with validation failure details
     */
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public Result<Void> handleValidationException(jakarta.validation.ConstraintViolationException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        return Result.fail(400, "Validation failed: " + ex.getMessage());
    }

    /**
     * Exception handler for AI provider errors (caught by exception class name check)
     *
     * @param ex the exception from AI provider
     * @return error response with AI provider error details
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        // Check if this is an AI client exception by class name
        if (ex.getClass().getName().contains("AiClientException")) {
            log.error("AI client error: {}", ex.getMessage(), ex);
            return Result.fail(500, "AI provider error: " + ex.getMessage());
        }
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return Result.fail(500, "Internal server error: " + ex.getMessage());
    }
}
