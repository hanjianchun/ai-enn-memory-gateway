package com.enn.memory.facade.ai.dto.tool;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Calculator Request
 *
 * Request DTO for Calculator tool
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculatorRequest {

    /**
     * First operand
     */
    @NotNull(message = "Operand1 is required")
    private Double operand1;

    /**
     * Second operand
     */
    @NotNull(message = "Operand2 is required")
    private Double operand2;

    /**
     * Operation to perform: "add", "subtract", "multiply", "divide"
     */
    @NotNull(message = "Operation is required")
    private String operation;
}
