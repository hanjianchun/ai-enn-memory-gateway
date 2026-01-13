package com.enn.memory.facade.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Chat Request DTO for Q&A functionality
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /**
     * User's question - required field
     */
    @NotBlank(message = "Question cannot be empty")
    private String question;

    /**
     * Optional model name override (e.g., "gpt-3.5-turbo", "gpt-4")
     * If not provided, uses the default configured model
     */
    private String model;

    /**
     * Optional temperature parameter (0-1) for controlling randomness
     * If not provided, uses the default configured temperature
     */
    private Double temperature;

    /**
     * Optional max tokens limit for the response
     * If not provided, uses the default configured max tokens
     */
    private Integer maxTokens;
}
