package com.enn.memory.facade.ai.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Tool Calling Request
 *
 * Request DTO for AI chat with function calling capabilities
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToolCallingRequest {

    /**
     * User's question or prompt
     */
    @NotBlank(message = "Question cannot be blank")
    private String question;

    /**
     * Optional model name override
     */
    private String model;

    /**
     * Optional temperature parameter (0-1)
     */
    @Min(value = 0, message = "Temperature must be at least 0")
    @Max(value = 2, message = "Temperature must be at most 2")
    private Double temperature;

    /**
     * Optional max tokens limit
     */
    @Min(value = 1, message = "Max tokens must be at least 1")
    private Integer maxTokens;

    /**
     * Optional list of enabled tools (others will be disabled)
     * If null or empty, all available tools are enabled
     */
    private List<String> enabledTools;
}
