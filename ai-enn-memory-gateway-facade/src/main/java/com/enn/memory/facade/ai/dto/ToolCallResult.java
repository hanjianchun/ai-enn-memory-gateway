package com.enn.memory.facade.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tool Call Result
 *
 * Represents a single tool/function invocation result
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToolCallResult {

    /**
     * Name of the tool/function that was called
     */
    private String toolName;

    /**
     * JSON string of arguments passed to the tool
     */
    private String arguments;

    /**
     * Return value from the tool execution
     */
    private String result;

    /**
     * Time taken to execute the tool (milliseconds)
     */
    private Long executionTimeMs;
}
