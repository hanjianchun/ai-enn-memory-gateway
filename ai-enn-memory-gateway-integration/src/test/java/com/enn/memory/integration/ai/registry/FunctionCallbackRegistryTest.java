package com.enn.memory.integration.ai.registry;

import com.enn.memory.integration.ai.tool.CalculatorTool;
import com.enn.memory.integration.ai.tool.DateTimeTool;
import com.enn.memory.integration.ai.tool.ExternalServiceTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for FunctionCallbackRegistry
 *
 * Tests automatic tool discovery and FunctionCallback registration.
 */
@DisplayName("FunctionCallbackRegistry Tests")
class FunctionCallbackRegistryTest {

    private FunctionCallbackRegistry registry;
    private DateTimeTool dateTimeTool;
    private CalculatorTool calculatorTool;
    private ExternalServiceTool externalServiceTool;

    @BeforeEach
    void setUp() {
        // Create tool instances manually (no Spring context)
        dateTimeTool = new DateTimeTool();
        calculatorTool = new CalculatorTool();
        externalServiceTool = new ExternalServiceTool();

        // Create registry with tools
        registry = new FunctionCallbackRegistry(dateTimeTool, calculatorTool, externalServiceTool);
    }

    @Test
    @DisplayName("T336.1: Auto-discovery of tool beans - should register all tools on startup")
    void testAutoDiscoveryOfToolBeans() {
        // Register callbacks
        registry.registerCallbacks();

        // Verify tools were discovered
        List<FunctionCallbackRegistry.ToolMetadata> registeredTools = registry.getRegisteredTools();
        assertNotNull(registeredTools, "Registered tools list should not be null");
        assertTrue(registeredTools.size() > 0, "Should have at least one registered tool");
    }

    @Test
    @DisplayName("T336.2: Auto-discovery should find DateTimeTool")
    void testDateTimeToolDiscovery() {
        registry.registerCallbacks();

        // DateTimeTool.getName() returns "getCurrentDateTime"
        List<FunctionCallbackRegistry.ToolMetadata> dateTimeTools =
                registry.getToolsByName("getCurrentDateTime");

        assertFalse(dateTimeTools.isEmpty(), "DateTimeTool should be discovered");
        assertTrue(dateTimeTools.stream().anyMatch(t -> t.getMethodName().startsWith("getCurrentDateTime")),
                "Should find getCurrentDateTime method");
    }

    @Test
    @DisplayName("T336.3: Auto-discovery should find CalculatorTool")
    void testCalculatorToolDiscovery() {
        registry.registerCallbacks();

        // CalculatorTool.getName() returns "calculate"
        List<FunctionCallbackRegistry.ToolMetadata> calculatorTools =
                registry.getToolsByName("calculate");

        assertFalse(calculatorTools.isEmpty(), "CalculatorTool should be discovered");
        assertTrue(calculatorTools.stream().anyMatch(t -> t.getMethodName().equals("calculate")),
                "Should find calculate method");
    }

    @Test
    @DisplayName("T336.4: Auto-discovery should find ExternalServiceTool")
    void testExternalServiceToolDiscovery() {
        registry.registerCallbacks();

        // Check tool names - ExternalServiceTool.getName() returns "externalApi"
        List<String> toolNames = registry.getRegisteredTools().stream()
                .map(FunctionCallbackRegistry.ToolMetadata::getToolName)
                .toList();

        assertTrue(toolNames.contains("externalApi"), "ExternalServiceTool should be discovered by its tool name");
    }

    @Test
    @DisplayName("T337.1: FunctionCallback creation from tool methods - method should be accessible")
    void testFunctionCallbackCreationFromToolMethods() {
        registry.registerCallbacks();

        List<FunctionCallbackRegistry.ToolMetadata> tools = registry.getRegisteredTools();

        // Verify each tool has proper metadata
        for (FunctionCallbackRegistry.ToolMetadata tool : tools) {
            assertNotNull(tool.getToolName(), "Tool name should not be null");
            assertNotNull(tool.getMethodName(), "Method name should not be null");
            assertNotNull(tool.getDescription(), "Description should not be null");
            assertNotNull(tool.getMethod(), "Method should not be null");
            assertNotNull(tool.getToolBean(), "Tool bean should not be null");
        }
    }

    @Test
    @DisplayName("T337.2: Tool methods should have correct parameter types")
    void testToolMethodsHaveCorrectParameterTypes() {
        registry.registerCallbacks();

        // Check that CalculatorTool's calculate method is registered
        List<FunctionCallbackRegistry.ToolMetadata> tools = registry.getRegisteredTools();
        FunctionCallbackRegistry.ToolMetadata calculatorTool = tools.stream()
                .filter(t -> t.getMethodName().equals("calculate"))
                .findFirst()
                .orElse(null);

        assertNotNull(calculatorTool, "CalculatorTool calculate method should be registered");
        Class<?>[] paramTypes = calculatorTool.getMethod().getParameterTypes();
        assertEquals(3, paramTypes.length, "CalculatorTool.calculate should have 3 parameters");
        assertEquals(Double.class, paramTypes[0], "First parameter should be Double");
        assertEquals(Double.class, paramTypes[1], "Second parameter should be Double");
        assertEquals(String.class, paramTypes[2], "Third parameter should be String");
    }

    @Test
    @DisplayName("T337.3: DateTimeTool getCurrentDateTime should have no parameters")
    void testDateTimeToolGetCurrentDateTimeNoParams() {
        registry.registerCallbacks();

        List<FunctionCallbackRegistry.ToolMetadata> tools = registry.getRegisteredTools();
        FunctionCallbackRegistry.ToolMetadata dateTimeTool = tools.stream()
                .filter(t -> t.getMethodName().equals("getCurrentDateTime"))
                .findFirst()
                .orElse(null);

        assertNotNull(dateTimeTool, "DateTimeTool getCurrentDateTime should be registered");
        Class<?>[] paramTypes = dateTimeTool.getMethod().getParameterTypes();
        assertEquals(0, paramTypes.length, "getCurrentDateTime should have no parameters");
    }

    @Test
    @DisplayName("T338.1: Callbacks list should be properly populated")
    void testCallbacksListProperlyPopulated() {
        registry.registerCallbacks();

        List<FunctionCallbackRegistry.ToolMetadata> tools = registry.getRegisteredTools();

        // Check all tools' names are present in the registry
        List<String> toolNames = tools.stream().map(FunctionCallbackRegistry.ToolMetadata::getToolName).toList();
        assertTrue(toolNames.contains("getCurrentDateTime"), "DateTimeTool should be in list");
        assertTrue(toolNames.contains("calculate"), "CalculatorTool should be in list");
    }

    @Test
    @DisplayName("T338.2: Multiple methods per tool should be registered")
    void testMultipleMethodsPerToolRegistered() {
        registry.registerCallbacks();

        // Get all tools starting with "getCurrent"
        List<FunctionCallbackRegistry.ToolMetadata> dateTimeTools = registry.getRegisteredTools().stream()
                .filter(t -> t.getToolName().equals("getCurrentDateTime"))
                .toList();

        assertTrue(dateTimeTools.size() >= 1, "DateTimeTool should have at least one method registered");
    }

    @Test
    @DisplayName("T338.3: Tool executors should be accessible by tool name")
    void testToolExecutorsAccessibleByToolName() {
        registry.registerCallbacks();

        FunctionCallbackRegistry.ToolExecutor dateTimeExecutor =
                registry.getToolExecutor("getCurrentDateTime");

        assertNotNull(dateTimeExecutor, "DateTimeTool executor should be accessible");

        FunctionCallbackRegistry.ToolExecutor calculatorExecutor =
                registry.getToolExecutor("calculate");

        assertNotNull(calculatorExecutor, "CalculatorTool executor should be accessible");
    }

    @Test
    @DisplayName("T339: Verify toolsDescription returns formatted string")
    void testGetToolsDescription() {
        registry.registerCallbacks();

        String description = registry.getToolsDescription();

        assertNotNull(description, "Tools description should not be null");
        assertTrue(description.contains("Available tools:"), "Should contain header");
        // Check tool descriptions are present (not by name, but by description content)
        assertTrue(description.contains("date") || description.contains("time"), "Should contain date/time tool description");
        assertTrue(description.contains("calculate") || description.contains("arithmetic"), "Should contain calculator tool description");
    }

    @Test
    @DisplayName("T339.2: GetToolExecutor returns null for non-existent tool")
    void testGetToolExecutorReturnsNullForNonExistent() {
        registry.registerCallbacks();

        FunctionCallbackRegistry.ToolExecutor executor = registry.getToolExecutor("NonExistentTool");

        assertNull(executor, "Should return null for non-existent tool");
    }

    @Test
    @DisplayName("Test ToolExecutor execute with valid arguments")
    void testToolExecutorExecuteWithValidArguments() {
        registry.registerCallbacks();

        FunctionCallbackRegistry.ToolExecutor executor = registry.getToolExecutor("calculate");
        Object result = executor.execute(5.0, 3.0, "add");

        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof String, "Result should be String");
        assertTrue(((String) result).contains("5") && ((String) result).contains("3"), "Result should contain input numbers");
    }

    @Test
    @DisplayName("Test ToolExecutor execute with invalid arguments")
    void testToolExecutorExecuteWithInvalidArguments() {
        registry.registerCallbacks();

        FunctionCallbackRegistry.ToolExecutor executor = registry.getToolExecutor("calculate");

        // Pass wrong number of arguments
        Object result = executor.execute(5.0);

        assertNotNull(result, "Result should not be null");
        assertTrue(((String) result).contains("Error"), "Should return error for invalid arguments");
    }

    @Test
    @DisplayName("Test ToolMetadata getInfoString format")
    void testToolMetadataGetInfoString() {
        FunctionCallbackRegistry.ToolMetadata metadata = FunctionCallbackRegistry.ToolMetadata.builder()
                .toolName("TestTool")
                .methodName("testMethod")
                .description("Test description")
                .method(null)
                .toolBean(null)
                .build();

        String infoString = metadata.getInfoString();

        assertEquals("TestTool.testMethod", infoString, "Info string should be formatted correctly");
    }
}
