package com.enn.memory.facade.ai.dto.tool;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Calculator Response
 *
 * Response DTO for Calculator tool
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculatorResponse {

    /**
     * Calculation result
     */
    private Double result;

    /**
     * Operation performed
     */
    private String operation;
}
