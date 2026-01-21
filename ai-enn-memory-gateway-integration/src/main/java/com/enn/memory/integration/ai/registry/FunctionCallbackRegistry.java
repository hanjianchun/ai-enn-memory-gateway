package com.enn.memory.integration.ai.registry;

import com.enn.memory.integration.ai.tool.CalculatorTool;
import com.enn.memory.integration.ai.tool.DateTimeTool;
import com.enn.memory.integration.ai.tool.ExternalServiceTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Function Callback Registry
 *
 * Auto-discovers tool beans and creates tool metadata/function callbacks for AI-implicit tool invocation.
 * This registry uses Spring's component scanning to find all tool beans and registers their methods.
 *
 * Note: Spring AI 1.0.0-M5 has limited FunctionCallback API, so this registry
 * stores tool metadata and uses reflection for tool execution.
 */
@Slf4j
@Component
public class FunctionCallbackRegistry {

    private final List<Object> toolBeans;
    private final List<ToolMetadata> registeredTools = new ArrayList<>();
    private final Map<String, ToolExecutor> toolExecutors = new HashMap<>();

    /**
     * Constructor with auto-injection of tool beans
     *
     * @param dateTimeTool     The DateTime tool bean
     * @param calculatorTool   The Calculator tool bean
     * @param externalServiceTool The External Service tool bean
     */
    public FunctionCallbackRegistry(
            DateTimeTool dateTimeTool,
            CalculatorTool calculatorTool,
            ExternalServiceTool externalServiceTool) {
        this.toolBeans = List.of(dateTimeTool, calculatorTool, externalServiceTool);
    }

    /**
     * Register tools on startup
     */
    @PostConstruct
    public void registerCallbacks() {
        log.info("FunctionCallbackRegistry: Starting tool discovery...");
        int toolCount = 0;

        for (Object toolBean : toolBeans) {
            log.debug("Scanning tool bean: {}", toolBean.getClass().getSimpleName());

            // Get tool name using getName() method if available
            String toolName = getToolName(toolBean);
            String description = getToolDescription(toolBean);

            // Track which methods are registered for executor map
            Method executorMethod = null;

            // Find all public methods (potential tool methods)
            for (Method method : toolBean.getClass().getDeclaredMethods()) {
                // Skip Object methods and getName/getDescription metadata methods
                if (isToolMethod(method)) {
                    ToolMetadata metadata = ToolMetadata.builder()
                            .toolName(toolName)
                            .methodName(method.getName())
                            .description(description)
                            .method(method)
                            .toolBean(toolBean)
                            .build();

                    registeredTools.add(metadata);
                    toolCount++;
                    log.debug("Registered tool method: {}.{}", toolName, method.getName());

                    // For executor, prefer methods with no parameters
                    if (method.getParameterCount() == 0) {
                        executorMethod = method;
                    }
                    // If executor method not set and this is the first matching method, use it
                    else if (executorMethod == null) {
                        executorMethod = method;
                    }
                }
            }

            // Register executor for the preferred method
            if (executorMethod != null) {
                toolExecutors.put(toolName, new ToolExecutor(toolBean, executorMethod));
                log.debug("Registered executor for tool: {} with method: {}",
                        toolName, executorMethod.getName());
            }
        }

        log.info("FunctionCallbackRegistry: Tool discovery complete. Registered {} tool methods across {} tools.",
                toolCount, toolBeans.size());
        log.debug("Registered tools: {}", registeredTools.stream().map(ToolMetadata::getInfoString).toList());
    }

    /**
     * Check if method is a tool method
     */
    private boolean isToolMethod(Method method) {
        // Skip Object methods, getClass(), and metadata methods
        String methodName = method.getName();
        if (methodName.equals("getName") || methodName.equals("getDescription") ||
                methodName.equals("getClass") || methodName.equals("hashCode") ||
                methodName.equals("toString") || methodName.equals("equals") ||
                methodName.equals("notify") || methodName.equals("notifyAll")) {
            return false;
        }

        // Must be public and return String or Object
        return java.lang.reflect.Modifier.isPublic(method.getModifiers()) &&
               method.getName().startsWith("get") || method.getName().startsWith("calculate");
    }

    /**
     * Get tool name from bean
     */
    private String getToolName(Object toolBean) {
        try {
            Method getNameMethod = toolBean.getClass().getMethod("getName");
            return (String) getNameMethod.invoke(toolBean);
        } catch (Exception e) {
            log.warn("Could not get getName() from tool bean {}, using class name",
                    toolBean.getClass().getSimpleName());
            return toolBean.getClass().getSimpleName();
        }
    }

    /**
     * Get tool description from bean
     */
    private String getToolDescription(Object toolBean) {
        try {
            Method getDescMethod = toolBean.getClass().getMethod("getDescription");
            return (String) getDescMethod.invoke(toolBean);
        } catch (Exception e) {
            log.warn("Could not getDescription() from tool bean {}, using default",
                    toolBean.getClass().getSimpleName());
            return "Tool: " + toolBean.getClass().getSimpleName();
        }
    }

    /**
     * Get all registered tools
     */
    public List<ToolMetadata> getRegisteredTools() {
        return new ArrayList<>(registeredTools);
    }

    /**
     * Get tool executor by name
     */
    public ToolExecutor getToolExecutor(String toolName) {
        return toolExecutors.get(toolName);
    }

    /**
     * Get tool metadata by name
     */
    public List<ToolMetadata> getToolsByName(String toolName) {
        return registeredTools.stream()
                .filter(t -> t.getToolName().equals(toolName))
                .toList();
    }

    /**
     * Convert tools to format suitable for ChatModel (when FunctionCallback is available)
     * For now, returns descriptive string format
     */
    public String getToolsDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("Available tools:\n");

        for (ToolMetadata tool : registeredTools) {
            sb.append("- ").append(tool.getToolName())
              .append(": ").append(tool.getDescription())
              .append("\n");
        }

        return sb.toString();
    }

    /**
     * Tool metadata holder
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ToolMetadata {
        private String toolName;
        private String methodName;
        private String description;
        private Method method;
        private Object toolBean;

        public String getInfoString() {
            return toolName + "." + methodName;
        }
    }

    /**
     * Tool executor wrapper
     */
    @lombok.RequiredArgsConstructor
    @lombok.extern.slf4j.Slf4j
    public static class ToolExecutor {
        private final Object toolBean;
        private final Method method;

        /**
         * Execute tool with given arguments
         */
        public Object execute(Object... args) {
            try {
                log.debug("Executing tool method: {}.{}", toolBean.getClass().getSimpleName(), method.getName());
                method.setAccessible(true);
                return method.invoke(toolBean, args);
            } catch (Exception e) {
                log.error("Error executing tool", e);
                return "Error: " + e.getMessage();
            }
        }

        /**
         * Get parameter types for the method
         */
        public Class<?>[] getParameterTypes() {
            return method.getParameterTypes();
        }
    }
}
