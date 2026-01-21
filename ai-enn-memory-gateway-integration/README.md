# AI Integration Module

This module handles integration with external AI providers and provides tool calling functionality.

## Overview

The integration module provides:
- Spring AI ChatModel integration (OpenAI-compatible)
- VectorStore integration for RAG capabilities (PostgreSQL pgvector)
- Tool calling with automatic function registration and AI-implicit invocation
- Document parsing with Apache Tika

## AI-Implicit Tool Calling

The integration layer implements a FunctionCallback Registry system that automatically discovers tool beans and makes them available for AI-driven tool invocation.

### Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                     FunctionCallbackRegistry                     │
│  - Auto-discovers tool beans via Spring component scan           │
│  - Creates ToolMetadata for each public tool method             │
│  - Provides ToolExecutor for reflection-based invocation       │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ registry injected
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     ToolCallingAIService                         │
│  - Uses registry for tool detection and execution              │
│  - Tracks tool call results with timestamps                     │
│  - Provides buildFollowUpPrompt() for multi-turn workflows     │
└─────────────────────────────────────────────────────────────────┘
```

### Available Tools

| Tool Name | Purpose | Methods |
|-----------|---------|---------|
| `getCurrentDateTime` | Get current date/time | `getCurrentDateTime()` |
| `calculate` | Perform arithmetic | `calculate(Double, Double, String)` |
| `externalApi` | Mock external API calls | `getExternalApiData()`, `mockExternalApiCall(String, String)` |

### How Tool Discovery Works

1. **Component Scanning**: Tool beans with `@Component` annotation are automatically discovered
2. **Reflection-Based Scanning**: Public methods are scanned for tool registration
3. **Method Filtering**: Methods must:
   - Start with "get" or "calculate" (or match tool name conventions)
   - Return `String` or `Object`
   - Not be Object methods or metadata methods
4. **Executor Registration**: Each tool's preferred method (parameterless methods prioritized) is registered

### Creating New Tools

To add a new tool:

1. **Create a tool class with `@Component`**:

```java
package com.enn.memory.integration.ai.tool;

import org.springframework.stereotype.Component;

@Component
public class MyTool {
    private static final String DESCRIPTION = "My custom tool description";

    /**
     * Execute tool logic
     *
     * @param input Input parameter
     * @return Result as String
     */
    public String getMyData(String input) {
        // Tool implementation
        return "Result: " + input;
    }

    /**
     * Tool description
     */
    public String getDescription() {
        return DESCRIPTION;
    }

    /**
     * Tool name for registry lookup
     */
    public String getName() {
        return "myTool";
    }
}
```

2. **Tool Metadata Conventions**:
   - `getName()`: Returns the tool name used for registry lookups
   - `getDescription()`: Returns description for logging/debugging
   - Method name: Should start with "get" or "calculate" for auto-discovery
   - Parameterless methods are prioritized for executor registration

3. **The tool will be automatically discovered** on application startup by `FunctionCallbackRegistry`

### Multi-Turn Tool Workflows

The architecture supports multi-turn conversations where:
1. AI model decides which tools to call
2. Tools are executed and results are tracked
3. Results are fed back to AI model via `buildFollowUpPrompt()`
4. AI model provides final answer based on tool results

Example flow:
```
User Question → Tool Detection → Tool Execution → Result Tracking
     ↓                                                        ↓
Prompt Enhancement ←------ buildFollowUpPrompt() ←── Tool Call Results
     ↓
ChatModel Call → Final AI Response
```

## Spring AI Version Compatibility

| Spring AI Version | Status | Notes |
|------------------|--------|-------|
| 1.0.0-M5 | ✅ Current | Limited FunctionCallback API, uses registry pattern |
| 1.0.0-M6+ | 🔜 Future | Full @Tool annotation support, AI-driven function calling |

### Migration to @Tool Annotation (Future)

When upgrading to Spring AI 1.0.0-M6+, tools can be annotated with `@Tool`:

```java
@Component
public class DateTimeTool {
    @Tool(description = "Get current date and time")
    public String getCurrentDateTime() {
        return LocalDateTime.now().toString();
    }
}
```

The FunctionCallbackRegistry provides a migration path - tools work with current implementation and will support @Tool when available.

## Troubleshooting

### Tools Not Being Discovered

1. **Missing @Component**: Ensure tool class has `@org.springframework.stereotype.Component`
2. **Method Naming**: Tool methods should start with "get" or "calculate"
3. **Public Methods**: Tool methods must be public (not private/protected)
4. **Return Type**: Should return `String` or `Object`
5. **Check Logs**: Look for "FunctionCallbackRegistry: Tool discovery complete" log entry

### Parameter Mismatch Errors

If you see "wrong number of arguments" errors:
- Registry prefers parameterless methods for executor registration
- If multiple methods have same tool name (from `getName()`), the last one processed overwrites
- Ensure tool has a clear primary method (preferably parameterless)

### Tool Not Found

If `executeTool(toolName)` returns "Tool not found":
- Check `getName()` return value matches the tool name used
- Verify tool is in same Spring context
- Check that method name doesn't conflict with Object methods

## Performance Tuning

### Multi-Turn Workflows

- **Tool Call Tracking**: Internal `executedToolCalls` list is cleared at start of each `toolChat()` call
- **Executor Caching**: ToolExecutor instances are cached in registry for performance
- **Reflection Overhead**: Tool execution uses reflection (acceptable for infrequent calls)

### Recommendations

1. **Batch Operations**: For frequent tool calls, consider implementing batch support
2. **Timeout Configuration**: Tools should have reasonable timeout limits (default: 30s)
3. **Async Considerations**: Long-running tools should be handled asynchronously in production

## Additional Features

### RAG Capabilities

- VectorStore integration for semantic search
- Document parsing with Apache Tika
- Embedding generation for document chunks

### Document Management

- Document upload and storage
- Vectorization pipeline
- Document metadata tracking

## Configuration

### Properties

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-4
    vectorstore:
      pgvector:
        dimension: 1536
```

## Dependencies

Key dependencies:
- `spring-ai-openai-spring-boot-starter`: OpenAI integration
- `spring-ai-pgvector-store-spring-boot-starter`: Vector store
- `tika-core`, `tika-parsers-standard-package`: Document parsing
- `spring-boot-starter`: Dependency injection

---

For more information, see:
- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- Project Specification: `specs/002-spring-ai-chatmodel/`
