package com.enn.memory.facade.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Tool Calling Response
 *
 * Response DTO for AI chat with function calling results
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToolCallingResponse {

    /**
     * The final AI response after tool execution
     */
    private String answer;

    /**
     * List of tools that were invoked during the conversation
     */
    private List<ToolCallResult> toolCalls;

    /**
     * The model used for generation
     */
    private String model;

    /**
     * Total latency of the request (milliseconds)
     */
    private Long latencyMs;

    /**
     * Response timestamp
     */
    private String timestamp;
}
