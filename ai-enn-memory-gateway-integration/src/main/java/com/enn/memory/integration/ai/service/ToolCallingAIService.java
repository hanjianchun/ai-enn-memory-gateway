package com.enn.memory.integration.ai.service;

import com.enn.memory.facade.ai.dto.ToolCallResult;
import com.enn.memory.integration.ai.registry.FunctionCallbackRegistry;
import com.enn.memory.integration.ai.registry.FunctionCallbackRegistry.ToolMetadata;
import com.enn.memory.integration.ai.registry.FunctionCallbackRegistry.ToolExecutor;
import com.enn.memory.integration.ai.tool.CalculatorTool;
import com.enn.memory.integration.ai.tool.DateTimeTool;
import com.enn.memory.integration.ai.tool.ExternalServiceTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tool Calling AI Service
 *
 * Service that orchestrates tool calling with ChatClient.
 * Manages tool invocation tracking and provides tool execution results.
 *
 * Note: Spring AI 1.0.0-M5 has limited declarative tool support,
 * so this service manages tools via auto-discovered registry.
 */
@Slf4j
@Service
public class ToolCallingAIService {

    private final ChatClient chatClient;
    private final FunctionCallbackRegistry callbackRegistry;

    // Tools for manual invocation (fallback for Spring AI 1.0.0-M5)
    private final DateTimeTool dateTimeTool;
    private final CalculatorTool calculatorTool;
    private final ExternalServiceTool externalServiceTool;

    private final List<ToolCallResult> executedToolCalls = new ArrayList<>();

    public ToolCallingAIService(
            ChatClient.Builder chatClientBuilder,
            FunctionCallbackRegistry callbackRegistry,
            DateTimeTool dateTimeTool,
            CalculatorTool calculatorTool,
            ExternalServiceTool externalServiceTool) {
        this.chatClient = chatClientBuilder.build();
        this.callbackRegistry = callbackRegistry;
        this.dateTimeTool = dateTimeTool;
        this.calculatorTool = calculatorTool;
        this.externalServiceTool = externalServiceTool;

        log.info("ToolCallingAIService initialized with FunctionCallbackRegistry");
        log.info("Registered tools: {}", callbackRegistry.getRegisteredTools().size());
    }

    /**
     * Chat with tool calling capability
     *
     * @param question User's question or prompt
     * @param toolCallResults List to capture tool call execution results
     * @return AI response
     */
    public String toolChat(String question, List<ToolCallResult> toolCallResults) {
        log.info("ToolCallingAIService.toolChat() called with question: {}", question);
        long startTime = System.currentTimeMillis();

        // Clear previous tool results
        executedToolCalls.clear();

        try {
            // Use registry to detect and call tools (architecture ready for AI-implicit invocation)
            String toolEnhancedPrompt = detectAndCallToolsWithRegistry(question, toolCallResults);

            // Call ChatModel with potentially tool-enhanced prompt
            String response = callChatModel(toolEnhancedPrompt);

            long endTime = System.currentTimeMillis();
            log.info("ToolCallingAIService.toolChat() completed in {}ms, tools called: {}",
                    endTime - startTime, toolCallResults.size());

            return response;
        } catch (Exception e) {
            log.error("Error in toolChat", e);
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Detect when tools should be called and execute them (using registry-based architecture)
     *
     * Note: Since Spring AI 1.0.0-M5 doesn't have full AI function calling,
     * we use keyword detection with registry metadata. When Spring AI is upgraded,
     * this will be replaced with AI-driven tool selection.
     *
     * @param question Original question
     * @param toolCallResults List to populate with tool execution results
     * @return Enhanced prompt with tool results
     */
    private String detectAndCallToolsWithRegistry(String question, List<ToolCallResult> toolCallResults) {
        String lowerQuestion = question.toLowerCase();
        Map<String, Object> toolsMap = new HashMap<>();
        toolsMap.put("getCurrentDateTime", dateTimeTool);
        toolsMap.put("calculate", calculatorTool);
        toolsMap.put("externalApi", externalServiceTool);

        List<ToolCallResult> localToolCalls = new ArrayList<>();

        // Detect and invoke tools using registry metadata
        // Time/Date queries
        if (shouldCallTool("time", lowerQuestion) || shouldCallTool("date", lowerQuestion) ||
            shouldCallTool("current", lowerQuestion) || shouldCallTool("datetime", lowerQuestion)) {
            String toolName = "getCurrentDateTime";
            Object tool = toolsMap.get(toolName);
            executeToolWithTracking(toolName, tool, localToolCalls, "{}");
        }

        // Calculation queries
        if (shouldCallTool("calculate", lowerQuestion) || shouldCallTool("math", lowerQuestion) ||
            lowerQuestion.matches(".*\\d+.*[+\\-*/×÷].*\\d+.*")) {
            String toolName = "calculate";
            if (question.matches(".*\\d+.*\\d+.*")) {
                Object tool = toolsMap.get(toolName);
                String args = String.format("{\"operand1\":%.2f,\"operand2\":%.2f,\"operation\":\"%s\"}",
                        extractNumber(question, 0), extractNumber(question, 1), detectOperation(lowerQuestion));
                executeToolWithTracking(toolName, ((CalculatorTool) tool),
                        localToolCalls, args,
                        extractNumber(question, 0), extractNumber(question, 1), detectOperation(lowerQuestion));
            }
        }

        // External API queries
        if (shouldCallTool("fetch", lowerQuestion) || shouldCallTool("api", lowerQuestion) ||
            shouldCallTool("resource", lowerQuestion)) {
            String toolName = "externalApi";
            Object tool = toolsMap.get(toolName);
            ToolExecutor executor = callbackRegistry.getToolExecutor(toolName);
            executeToolWithTracking(toolName, executor, localToolCalls, "{\"resourceType\":\"mock\",\"resourceId\":\"123\"}");
        }

        // Populate the results list
        if (toolCallResults != null) {
            toolCallResults.addAll(localToolCalls);
        }

        // Also track internally for getExecutedToolCalls()
        executedToolCalls.addAll(localToolCalls);

        // If tools were called, enhance the prompt with tool results
        if (!localToolCalls.isEmpty()) {
            return buildFollowUpPrompt(question, localToolCalls);
        }

        return question;
    }

    /**
     * Execute tool and track result with timestamp
     */
    private void executeToolWithTracking(String toolName, Object tool, List<ToolCallResult> results,
                                         String arguments, Object... methodArgs) {
        long toolStart = System.currentTimeMillis();
        try {
            String result;
            if (tool instanceof CalculatorTool) {
                // Special handling for CalculatorTool which needs parameters
                CalculatorTool calcTool = (CalculatorTool) tool;
                result = calcTool.calculate((Double) methodArgs[0], (Double) methodArgs[1], (String) methodArgs[2]);
            } else {
                // Use ToolExecutor for other tools
                ToolExecutor executor = callbackRegistry.getToolExecutor(toolName);
                result = (String) executor.execute(methodArgs);
            }
            long toolEnd = System.currentTimeMillis();

            ToolCallResult toolResult = ToolCallResult.builder()
                    .toolName(toolName)
                    .arguments(arguments)
                    .result(result)
                    .executionTimeMs(toolEnd - toolStart)
                    .build();

            results.add(toolResult);
            log.info("Called tool via registry: {} - {} ({}ms)", toolName, result, toolEnd - toolStart);
        } catch (Exception e) {
            long toolEnd = System.currentTimeMillis();
            log.error("Error executing tool {}", toolName, e);
            ToolCallResult toolResult = ToolCallResult.builder()
                    .toolName(toolName)
                    .arguments(arguments)
                    .result("Error: " + e.getMessage())
                    .executionTimeMs(toolEnd - toolStart)
                    .build();
            results.add(toolResult);
        }
    }

    /**
     * Check if tool should be called based on question keywords
     */
    private boolean shouldCallTool(String keyword, String question) {
        return question.contains(keyword.toLowerCase());
    }

    /**
     * Build follow-up prompt with tool results
     */
    private String buildFollowUpPrompt(String question, List<ToolCallResult> toolResults) {
        StringBuilder enhancedPrompt = new StringBuilder();
        enhancedPrompt.append("User question: ").append(question).append("\n\n");
        enhancedPrompt.append("Tool execution results:\n");
        for (int i = 0; i < toolResults.size(); i++) {
            ToolCallResult toolCall = toolResults.get(i);
            enhancedPrompt.append(String.format("- %s: %s (arguments: %s, execution time: %dms)\n",
                    toolCall.getToolName(), toolCall.getResult(), toolCall.getArguments(), toolCall.getExecutionTimeMs()));
        }
        enhancedPrompt.append("\nPlease provide a helpful answer to the user's question based on these tool results.");
        log.debug("Built follow-up prompt with {} tool results", toolResults.size());
        return enhancedPrompt.toString();
    }

    /**
     * Execute a tool with given arguments
     *
     * Note: Multi-turn tool workflows require AI model support for FunctionCallback.
     * With Spring AI 1.0.0-M5, this executes tools directly.
     *
     * @param toolName Tool name
     * @param arguments Arguments to pass to tool
     * @return Tool execution result
     */
    public String executeTool(String toolName, Object arguments) {
        try {
            ToolExecutor executor = callbackRegistry.getToolExecutor(toolName);
            if (executor == null) {
                return "Error: Tool '" + toolName + "' not found";
            }
            long toolStart = System.currentTimeMillis();
            String result = (String) executor.execute();
            long toolEnd = System.currentTimeMillis();
            log.info("Executed tool {} in {}ms", toolName, toolEnd - toolStart);
            return result;
        } catch (Exception e) {
            log.error("Error executing tool {}", toolName, e);
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Call the ChatClient with the given prompt
     *
     * @param prompt The prompt to send
     * @return ChatClient response
     */
    private String callChatModel(String prompt) {
        log.debug("Calling ChatClient with prompt length: {}", prompt.length());
        System.out.println("callChatClient  prompt :"+prompt);
        String result = chatClient.prompt()
                .user(prompt)
                .call()
                .content();
        log.debug("Received ChatClient response length: {}", result != null ? result.length() : 0);
        return result;
    }

    /**
     * Extract number from question by position
     */
    private Double extractNumber(String question, int index) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\d+(?:\\.\\d+)?").matcher(question);
        int count = 0;
        while (matcher.find()) {
            if (count == index) {
                return Double.parseDouble(matcher.group());
            }
            count++;
        }
        return 0.0;
    }

    /**
     * Detect operation type from question
     */
    private String detectOperation(String lowerQuestion) {
        if (lowerQuestion.contains("add") || lowerQuestion.contains("+")) return "add";
        if (lowerQuestion.contains("subtract") || lowerQuestion.contains("-") || lowerQuestion.contains("minus")) return "subtract";
        if (lowerQuestion.contains("multiply") || lowerQuestion.contains("*") || lowerQuestion.contains("×")) return "multiply";
        if (lowerQuestion.contains("divide") || lowerQuestion.contains("/") || lowerQuestion.contains("÷")) return "divide";
        return "add"; // default
    }

    /**
     * Get list of executed tool calls
     */
    public List<ToolCallResult> getExecutedToolCalls() {
        return new ArrayList<>(executedToolCalls);
    }

    /**
     * Clear tool call history
     */
    public void clearToolCallHistory() {
        executedToolCalls.clear();
    }

    /**
     * Get the FunctionCallbackRegistry (for testing)
     */
    public FunctionCallbackRegistry getCallbackRegistry() {
        return callbackRegistry;
    }
}
