package com.enn.memory.facade.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for RAG (Retrieval-Augmented Generation) question answering.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RAGChatResponse {

    /**
     * The AI-generated answer based on retrieved document context.
     */
    private String answer;

    /**
     * List of document sources that were used to generate this answer.
     */
    private List<DocumentSource> sources;

    /**
     * The AI model that generated the answer.
     */
    private String model;

    /**
     * Total response time in milliseconds (including retrieval and generation).
     */
    private Long latency;

    /**
     * Vector retrieval time in milliseconds (time to find relevant document chunks).
     */
    private Long retrievalLatency;

    /**
     * Number of documents/chunks retrieved for context.
     */
    @Builder.Default
    private Integer retrievedCount = 0;
}
