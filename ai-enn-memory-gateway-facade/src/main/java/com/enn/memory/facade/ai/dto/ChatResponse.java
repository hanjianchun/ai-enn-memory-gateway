package com.enn.memory.facade.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Chat Response DTO for Q&A functionality
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatResponse {

    /**
     * AI's answer to the user's question
     */
    private String answer;

    /**
     * The model used to generate the response
     */
    private String model;

    /**
     * Response latency in milliseconds
     */
    private Long latencyMs;

    /**
     * Response timestamp in ISO format
     */
    private String timestamp;
}
