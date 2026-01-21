package com.enn.memory.integration.ai.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Calculator Tool
 *
 * Bean providing basic arithmetic operations for tool calling.
 * Methods are registered as FunctionCallbacks by ToolCallingAIService.
 */
@Slf4j
@Component
public class CalculatorTool {

    private static final String DESCRIPTION = "Perform basic arithmetic calculations. Operations: add, subtract, multiply, divide";

    /**
     * Perform basic arithmetic calculation
     *
     * @param operand1 First number
     * @param operand2 Second number
     * @param operation Operation to perform: "add", "subtract", "multiply", "divide"
     * @return Calculation result
     */
    public String calculate(Double operand1, Double operand2, String operation) {
        log.debug("CalculatorTool.calculate(operand1={}, operand2={}, operation={}) called", operand1, operand2, operation);

        if (operand1 == null || operand2 == null || operation == null) {
            return "Error: All parameters (operand1, operand2, operation) are required";
        }

        double result;
        String operationSymbol;

        switch (operation.toLowerCase().trim()) {
            case "add":
            case "+":
                result = operand1 + operand2;
                operationSymbol = "+";
                break;
            case "subtract":
            case "-":
                result = operand1 - operand2;
                operationSymbol = "-";
                break;
            case "multiply":
            case "*":
            case "×":
                result = operand1 * operand2;
                operationSymbol = "×";
                break;
            case "divide":
            case "/":
            case "÷":
                if (operand2 == 0) {
                    return "Error: Division by zero is not allowed";
                }
                result = operand1 / operand2;
                operationSymbol = "÷";
                break;
            default:
                return "Error: Unsupported operation '" + operation + "'. Supported operations: add, subtract, multiply, divide";
        }

        // Format the result
        double roundedResult = Math.round(result * 10000.0) / 10000.0;
        String resultString = String.format("%.4f", roundedResult).replaceAll("\\.?0+$", "");

        log.debug("CalculatorTool result: {} {} {} = {}", operand1, operationSymbol, operand2, resultString);
        return operand1 + " " + operationSymbol + " " + operand2 + " = " + resultString;
    }

    /**
     * Add two numbers
     *
     * @param a First number
     * @param b Second number
     * @return Sum
     */
    public String add(Double a, Double b) {
        if (a == null || b == null) {
            return "Error: Both numbers are required";
        }
        return calculate(a, b, "add");
    }

    /**
     * Tool description for FunctionCallback registration
     */
    public String getDescription() {
        return DESCRIPTION;
    }

    /**
     * Tool name for FunctionCallback registration
     */
    public String getName() {
        return "calculate";
    }
}
