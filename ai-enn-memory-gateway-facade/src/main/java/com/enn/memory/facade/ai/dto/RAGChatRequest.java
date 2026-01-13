package com.enn.memory.facade.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for RAG (Retrieval-Augmented Generation) question answering.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RAGChatRequest {

    /**
     * The user's question or query.
     */
    @NotBlank(message = "Question is required")
    private String question;

    /**
     * Number of top-k document chunks to retrieve for context (default: 5).
     */
    @NotNull(message = "topK is required")
    @Min(value = 1, message = "topK must be at least 1")
    @Max(value = 10, message = "topK must be at most 10")
    private Integer topK = 5;

    /**
     * Optional AI model to use for generating the answer.
     * If not provided, uses the default configured model.
     */
    private String model;

    /**
     * Optional temperature parameter for randomness in response generation (0.0 to 1.0).
     */
    private Double temperature;

    /**
     * Optional maximum number of tokens in the response.
     */
    private Integer maxTokens;
}
