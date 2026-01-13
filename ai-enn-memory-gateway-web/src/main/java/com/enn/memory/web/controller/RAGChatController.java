package com.enn.memory.web.controller;

import com.enn.memory.core.service.ai.RAGChatCoreService;
import com.enn.memory.facade.ai.dto.RAGChatRequest;
import com.enn.memory.facade.ai.dto.RAGChatResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * RAG Chat Controller - API endpoint for RAG (Retrieval-Augmented Generation) chat
 *
 * Provides the /v1/rag/chat endpoint for asking questions about uploaded documents.
 */
@Slf4j
@RestController
@RequestMapping("/v1/rag")
@RequiredArgsConstructor
public class RAGChatController {

    private final RAGChatCoreService ragChatCoreService;

    /**
     * RAG chat endpoint for asking questions about uploaded documents.
     *
     * @param request RAGChatRequest containing the question and options
     * @return RAGChatResponse containing the answer and sources
     */
    @PostMapping("/chat")
    public ResponseEntity<RAGChatResponse> ragChat(@Valid @RequestBody RAGChatRequest request) {
        long startTime = System.currentTimeMillis();

        log.info("RAG chat request - question: {}, topK: {}, model: {}",
                request.getQuestion(), request.getTopK(), request.getModel());

        try {
            RAGChatResponse response = ragChatCoreService.ragChat(request);

            long latency = System.currentTimeMillis() - startTime;
            log.info("RAG chat response - latency: {}ms, retrievalLatency: {}ms, sources: {}",
                    latency, response.getRetrievalLatency(), response.getSources().size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing RAG chat request", e);
            throw e; // Let global exception handler handle it
        }
    }

    /**
     * Exception handler for general errors in RAG chat
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RAGChatResponse> handleException(Exception e) {
        log.error("RAG chat error", e);

        RAGChatResponse errorResponse = RAGChatResponse.builder()
                .answer("An error occurred while processing your request: " + e.getMessage())
                .sources(null)
                .model("error")
                .latency(0L)
                .retrievalLatency(0L)
                .build();

        return ResponseEntity.internalServerError().body(errorResponse);
    }
}
